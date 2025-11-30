package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.PointLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PointLogRepository extends JpaRepository<PointLog, Long> {

    // Repository 回傳 Page<Entity>；Service 接受 Pageable 並回傳 Page<DTO>（或自定義分頁回應物件）
    Page<PointLog> findByPointAccountIdOrderByCreatedTimeDesc(Long pointAccountId, Pageable pageable);
    // 用於不分頁的情況
    List<PointLog> findByPointAccountIdOrderByCreatedTimeDesc(Long pointAccountId);

    /**
     * 查詢會員的點數異動記錄（透過 PointAccount）
     */
    Page<PointLog> findByPointAccountMemberIdOrderByCreatedTimeDesc(Long memberId, Pageable pageable);
}
