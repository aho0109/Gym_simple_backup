package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.dto_vo.response.PointLogResponse;
import com.matsuzaka.gs_backend.model.entity.PointLog;
import com.matsuzaka.gs_backend.service.PointLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/point-logs")
public class PointLogController {

    private final PointLogService pointLogService;

    public PointLogController(PointLogService pointLogService) {
        this.pointLogService = pointLogService;
    }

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
            PointLog pointLog = pointLogOptional.get();
            // Update fields as needed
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
     * 查詢點數異動紀錄
     */
    @GetMapping("/logs")
    @Transactional(readOnly = true)
    public ResponseEntity<List<PointLogResponse>> getMyPointLogs() {


        return null;
    }
}
