package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.PointAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PointAccountRepository extends JpaRepository<PointAccount, Long> {

    // 一般查詢
    Optional<PointAccount> findByMemberId(Long memberId);

    // 🔒 悲觀鎖查詢 (Pessimistic Lock)
    // 用於扣點時，鎖住該行，直到 Transaction 結束
    // 防止多個請求同時讀取餘額並扣款
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PointAccount p WHERE p.member.id = :memberId")
    Optional<PointAccount> findByMemberIdForUpdate(@Param("memberId") Long memberId);



}
