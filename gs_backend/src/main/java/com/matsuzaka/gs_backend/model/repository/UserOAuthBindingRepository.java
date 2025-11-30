package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.UserOAuthBinding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserOAuthBindingRepository extends JpaRepository<UserOAuthBinding, Long> {

    /**
     * 根據 provider 和 providerId 查詢綁定記錄
     */
    Optional<UserOAuthBinding> findByProviderAndPlatformUserId(String provider, String providerId);

    /**
     * 根據會員和 provider 查詢綁定記錄
     */
    Optional<UserOAuthBinding> findByMemberAndProvider(Member member, String provider);
}

