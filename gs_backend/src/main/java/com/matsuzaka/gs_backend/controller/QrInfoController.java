package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.model.entity.QrInfo;
import com.matsuzaka.gs_backend.service.QrInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/qr-infos")
public class QrInfoController {

    @Autowired
    private QrInfoService qrInfoService;

    @GetMapping
    public List<QrInfo> getAllQrInfos() {
        return qrInfoService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<QrInfo> getQrInfoById(@PathVariable Long id) {
        Optional<QrInfo> qrInfo = qrInfoService.findById(id);
        return qrInfo.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public QrInfo createQrInfo(@RequestBody QrInfo qrInfo) {
        return qrInfoService.save(qrInfo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<QrInfo> updateQrInfo(@PathVariable Long id, @RequestBody QrInfo qrInfoDetails) {
        Optional<QrInfo> qrInfoOptional = qrInfoService.findById(id);
        if (qrInfoOptional.isPresent()) {
            QrInfo qrInfo = qrInfoOptional.get();
            // Update fields as needed
            return ResponseEntity.ok(qrInfoService.save(qrInfo));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQrInfo(@PathVariable Long id) {
        if (qrInfoService.findById(id).isPresent()) {
            qrInfoService.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
