package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.Member;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // Spring Security 會用這個方法來找人
    Optional<Member> findByEmail(String email);

    // 註冊時檢查用
    Boolean existsByEmail(String email);
    Boolean existsByPhone(String phone);


    // 一般查詢 (給 getCurrentMember 用)
    // Optional<Member> findById(Long id); // JpaRepository 內建就有，不用寫

    // 為場景 3 準備的鎖定查詢
    @Lock(LockModeType.PESSIMISTIC_WRITE) // 生成 SELECT ... FOR UPDATE
    @Query("SELECT m FROM Member m WHERE m.id = :id")
    Optional<Member> findByIdForUpdate(@Param("id") Long id);

}