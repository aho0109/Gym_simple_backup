package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.response.PointLogResponse;
import com.matsuzaka.gs_backend.model.entity.PointLog;
import com.matsuzaka.gs_backend.service.PointLogService;
import com.matsuzaka.gs_backend.util.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/point-logs")
public class PointLogController {

    private final PointLogService pointLogService;

    public PointLogController(PointLogService pointLogService) {
        this.pointLogService = pointLogService;
    }

    /**
     * 查詢我的點數異動記錄（分頁）
     */
    @GetMapping("/my-logs")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Page<PointLogResponse>>> getMyPointLogs(
            @PageableDefault(size = 20, sort = "createdTime", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<PointLogResponse> page = pointLogService.getMyPointLogs(pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    // 以下為管理者端點
    @GetMapping
    public List<PointLog> getAllPointLogs() {
        return pointLogService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PointLog> getPointLogById(@PathVariable Long id) {
        Optional<PointLog> pointLog = pointLogService.findById(id);
        return pointLog.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public PointLog createPointLog(@RequestBody PointLog pointLog) {
        return pointLogService.save(pointLog);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PointLog> updatePointLog(@PathVariable Long id, @RequestBody PointLog pointLogDetails) {
        Optional<PointLog> pointLogOptional = pointLogService.findById(id);
        if (pointLogOptional.isPresent()) {
            // Update fields as needed
            PointLog pointLog = pointLogOptional.get();
            return ResponseEntity.ok(pointLogService.save(pointLog));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePointLog(@PathVariable Long id) {
        if (pointLogService.findById(id).isPresent()) {
            pointLogService.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 查詢目前會員的點數異動紀錄（分頁模式）。
     * 例如：GET /api/points/logs?page=0&size=20&sort=createdTime,desc
     */
    @GetMapping("/logs00")
    @Transactional(readOnly = true)
    public ResponseEntity<Page<PointLogResponse>> getMyPointLogs00(
            @PageableDefault(size = 20, sort = "createdTime", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<PointLogResponse> page = pointLogService.getMyPointLogs(pageable);
        return ResponseEntity.ok(page);
    }

    /**
     * 查詢目前會員的點數異動紀錄（全部，給簡單歷史查詢用）。
     */
    @GetMapping("/logs/all00")
    @Transactional(readOnly = true)
    public ResponseEntity<List<PointLogResponse>> getMyPointLogList00() {
        List<PointLogResponse> list = pointLogService.getMyPointLogs();
        return ResponseEntity.ok(list);
    }

}
