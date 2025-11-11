package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.EntryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EntryLogRepository extends JpaRepository<EntryLog, Long> {
}
