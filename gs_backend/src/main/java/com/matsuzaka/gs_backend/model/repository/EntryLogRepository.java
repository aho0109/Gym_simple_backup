package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.EntryLog;
import com.matsuzaka.gs_backend.model.entity.Facility;
import com.matsuzaka.gs_backend.model.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EntryLogRepository extends JpaRepository<EntryLog, Long> {

    /**
     * 查詢會員的進場記錄（分頁）
     */
    Page<EntryLog> findByMemberIdOrderByEntryTimeDesc(Long memberId, Pageable pageable);

    /**
     * 查詢會員在特定場域的進場記錄
     */
    List<EntryLog> findByMemberIdAndFacilityOrderByEntryTimeDesc(Long memberId, Facility facility);

//    /**
//     * 查詢會員是否有未完成的進場記錄（還沒離場）
//     * 用於防止同一場域重複進場
//     */
//    @Query("SELECT e FROM EntryLog e WHERE e.member.id = :memberId AND e.facility = :facility AND e.exitTime IS NULL ORDER BY e.entryTime DESC")
//    Optional<EntryLog> findUncompletedEntry(@Param("memberId") Long memberId, @Param("facility") Facility facility);

    /**
     * 查詢會員是否有未完成的進場記錄（還沒離場）
     * 用於防止同一場域重複進場
     * 返回最新的一筆未完成記錄
     */
    Optional<EntryLog> findFirstByMemberIdAndFacilityAndExitTimeIsNullOrderByEntryTimeDesc(Long memberId, Facility facility);

    /**
     * 查詢會員最新的進場記錄（無論是否離場）
     */
    Optional<EntryLog> findTopByMemberAndFacilityOrderByEntryTimeDesc(Member member, Facility facility);
}
