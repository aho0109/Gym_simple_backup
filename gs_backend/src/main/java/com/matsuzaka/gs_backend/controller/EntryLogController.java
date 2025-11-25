//package com.matsuzaka.gs_backend.controller;
//
//import com.matsuzaka.gs_backend.model.entity.EntryLog;
//import com.matsuzaka.gs_backend.service.EntryLogService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.Optional;
//
//@RestController
//@RequestMapping("/api/entry-logs")
//public class EntryLogController {
//
//    @Autowired
//    private EntryLogService entryLogService;
//
//    @GetMapping
//    public List<EntryLog> getAllEntryLogs() {
//        return entryLogService.findAll();
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<EntryLog> getEntryLogById(@PathVariable Long id) {
//        Optional<EntryLog> entryLog = entryLogService.findById(id);
//        return entryLog.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
//    }
//
//    @PostMapping
//    public EntryLog createEntryLog(@RequestBody EntryLog entryLog) {
//        return entryLogService.save(entryLog);
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<EntryLog> updateEntryLog(@PathVariable Long id, @RequestBody EntryLog entryLogDetails) {
//        Optional<EntryLog> entryLogOptional = entryLogService.findById(id);
//        if (entryLogOptional.isPresent()) {
//            EntryLog entryLog = entryLogOptional.get();
//            // Update fields as needed
//            return ResponseEntity.ok(entryLogService.save(entryLog));
//        } else {
//            return ResponseEntity.notFound().build();
//        }
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteEntryLog(@PathVariable Long id) {
//        if (entryLogService.findById(id).isPresent()) {
//            entryLogService.deleteById(id);
//            return ResponseEntity.noContent().build();
//        } else {
//            return ResponseEntity.notFound().build();
//        }
//    }
//}
