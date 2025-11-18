//package com.matsuzaka.gs_backend.controller;
//
//import com.matsuzaka.gs_backend.model.entity.Scanner;
//import com.matsuzaka.gs_backend.service.ScannerService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.Optional;
//
//@RestController
//@RequestMapping("/api/scanners")
//public class ScannerController {
//
//    @Autowired
//    private ScannerService scannerService;
//
//    @GetMapping
//    public List<Scanner> getAllScanners() {
//        return scannerService.findAll();
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<Scanner> getScannerById(@PathVariable Long id) {
//        Optional<Scanner> scanner = scannerService.findById(id);
//        return scanner.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
//    }
//
//    @PostMapping
//    public Scanner createScanner(@RequestBody Scanner scanner) {
//        return scannerService.save(scanner);
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<Scanner> updateScanner(@PathVariable Long id, @RequestBody Scanner scannerDetails) {
//        Optional<Scanner> scannerOptional = scannerService.findById(id);
//        if (scannerOptional.isPresent()) {
//            Scanner scanner = scannerOptional.get();
//            // Update fields as needed
//            return ResponseEntity.ok(scannerService.save(scanner));
//        } else {
//            return ResponseEntity.notFound().build();
//        }
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteScanner(@PathVariable Long id) {
//        if (scannerService.findById(id).isPresent()) {
//            scannerService.deleteById(id);
//            return ResponseEntity.noContent().build();
//        } else {
//            return ResponseEntity.notFound().build();
//        }
//    }
//}
