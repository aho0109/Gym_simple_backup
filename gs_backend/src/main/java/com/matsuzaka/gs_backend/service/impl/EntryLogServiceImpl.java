package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.EntryLog;
import com.matsuzaka.gs_backend.model.repository.EntryLogRepository;
import com.matsuzaka.gs_backend.service.EntryLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EntryLogServiceImpl implements EntryLogService {

    @Autowired
    private EntryLogRepository entryLogRepository;

    @Override
    public List<EntryLog> findAll() {
        return entryLogRepository.findAll();
    }

    @Override
    public Optional<EntryLog> findById(Long id) {
        return entryLogRepository.findById(id);
    }

    @Override
    public EntryLog save(EntryLog entryLog) {
        return entryLogRepository.save(entryLog);
    }

    @Override
    public void deleteById(Long id) {
        entryLogRepository.deleteById(id);
    }
}
