package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.model.entity.EntryLog;
import java.util.List;
import java.util.Optional;

public interface EntryLogService {
    List<EntryLog> findAll();
    Optional<EntryLog> findById(Long id);
    EntryLog save(EntryLog entryLog);
    void deleteById(Long id);
}
