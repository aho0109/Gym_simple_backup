package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // Spring Security 會用這個方法來找人
    Optional<Member> findByEmail(String email);

    // 註冊時檢查用
    Boolean existsByEmail(String email);
    Boolean existsByPhone(String phone);

}