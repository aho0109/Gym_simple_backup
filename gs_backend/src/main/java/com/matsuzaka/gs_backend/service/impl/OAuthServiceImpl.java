package com.matsuzaka.gs_backend.service.impl;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.matsuzaka.gs_backend.dto_vo.AuthResult;
import com.matsuzaka.gs_backend.dto_vo.response.CentralPointUserInfo;
import com.matsuzaka.gs_backend.exception.BusinessException;
import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.PointAccount;
import com.matsuzaka.gs_backend.model.entity.UserOAuthBinding;
import com.matsuzaka.gs_backend.model.repository.MemberRepository;
import com.matsuzaka.gs_backend.model.repository.PointAccountRepository;
import com.matsuzaka.gs_backend.model.repository.UserOAuthBindingRepository;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.CentralPointService;
import com.matsuzaka.gs_backend.service.OAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuthServiceImpl implements OAuthService {

    private final MemberRepository memberRepository;
    private final UserOAuthBindingRepository oauthBindingRepository;
    private final PointAccountRepository pointAccountRepository;
    private final AuthService authService;
    private final CentralPointService centralPointService;

    @Value("${oauth.google.client-id}")
    private String googleClientId;

    @Override
    @Transactional
    public AuthResult handleGoogleLogin(String idToken) {
        // 1. 驗證 Google ID Token
        GoogleIdToken.Payload payload = verifyGoogleToken(idToken);
        if (payload == null) {
            throw new BusinessException("Google Token 驗證失敗");
        }

        String googleUserId = payload.getSubject();
        String email = payload.getEmail();
        String name = (String) payload.get("name");

        // 2. 查詢是否已有綁定記錄
        UserOAuthBinding binding = oauthBindingRepository
                .findByProviderAndPlatformUserId("GOOGLE", googleUserId)
                .orElse(null);

        Member member;

        if (binding != null) {
            // 3a. 已綁定，直接登入
            member = binding.getMember();

            // 檢查會員是否被停用
            if (!member.isEnabled()) {
                throw new BusinessException("此帳號已被停用");
            }

            log.info("Google OAuth 登入成功：會員 ID={}, Email={}", member.getId(), email);
        } else {
            // 3b. 未綁定，自動註冊新會員

            // 檢查 Email 是否已被使用
            if (memberRepository.existsByEmail(email)) {
                throw new BusinessException("此 Email 已被註冊，請使用帳號綁定功能");
            }

            // 建立新會員
            member = new Member();
            member.setName(name != null ? name : "Google 使用者");
            member.setEmail(email);
            member.setPhone(""); // OAuth 登入沒有電話
            member.setPassword(null); // OAuth 登入不需要密碼
            member.setRole(Member.Role.ROLE_USER);
            member.setEnabled(true);

            member = memberRepository.save(member);

            // 建立點數帳戶
            PointAccount pointAccount = new PointAccount();
            pointAccount.setMember(member);
            pointAccount.setBalance(BigDecimal.ZERO);
            pointAccountRepository.save(pointAccount);

            // 建立 OAuth 綁定記錄
            UserOAuthBinding newBinding = new UserOAuthBinding();
            newBinding.setMember(member);
            newBinding.setProvider("GOOGLE");
            newBinding.setPlatformUserId(googleUserId);
            newBinding.setPlatformEmail(email);
            oauthBindingRepository.save(newBinding);

            log.info("Google OAuth 自動註冊新會員：ID={}, Email={}", member.getId(), email);
        }

        // 4. 產生 JWT Token
        return authService.generateTokensForMember(member);
    }

    @Override
    @Transactional
    public void bindGoogleAccount(Long memberId, String idToken) {
        // 1. 驗證 Google ID Token
        GoogleIdToken.Payload payload = verifyGoogleToken(idToken);
        if (payload == null) {
            throw new BusinessException("Google Token 驗證失敗");
        }

        String googleUserId = payload.getSubject();
        String email = payload.getEmail();

        // 2. 查詢會員
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("會員不存在"));

        // 3. 檢查此 Google 帳號是否已被其他會員綁定
        oauthBindingRepository.findByProviderAndPlatformUserId("GOOGLE", googleUserId)
                .ifPresent(existing -> {
                    throw new BusinessException("此 Google 帳號已被其他會員綁定");
                });

        // 4. 檢查此會員是否已綁定 Google 帳號
        oauthBindingRepository.findByMemberAndProvider(member, "GOOGLE")
                .ifPresent(existing -> {
                    throw new BusinessException("此會員已綁定 Google 帳號，請先解綁");
                });

        // 5. 建立綁定記錄
        UserOAuthBinding binding = new UserOAuthBinding();
        binding.setMember(member);
        binding.setProvider("GOOGLE");
        binding.setPlatformUserId(googleUserId);
        binding.setPlatformEmail(email);
        oauthBindingRepository.save(binding);

        log.info("會員 {} 綁定 Google 帳號成功：{}", memberId, email);
    }

    @Override
    @Transactional
    public void unbindGoogleAccount(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("會員不存在"));

        UserOAuthBinding binding = oauthBindingRepository
                .findByMemberAndProvider(member, "GOOGLE")
                .orElseThrow(() -> new BusinessException("尚未綁定 Google 帳號"));

        // 檢查是否有設定密碼（如果沒有密碼且解綁，會無法登入）
        if (member.getPassword() == null || member.getPassword().isEmpty()) {
            throw new BusinessException("請先設定密碼後再解綁 Google 帳號");
        }

        oauthBindingRepository.delete(binding);
        log.info("會員 {} 解綁 Google 帳號成功", memberId);
    }

    // ==================== 中央點數平台 OAuth ====================

    @Override
    @Transactional
    public AuthResult handleCentralPointLogin(String accessToken) {
        // 1. 呼叫中央點數平台 API 驗證 Token 並取得使用者資訊
        CentralPointUserInfo userInfo = centralPointService.verifyTokenAndGetUserInfo(accessToken);
        if (userInfo == null) {
            throw new BusinessException("中央點數平台 Token 驗證失敗");
        }

        String centralUserId = userInfo.getUserId();
        String email = userInfo.getEmail();
        String name = userInfo.getName();

        // 2. 查詢是否已有綁定記錄
        UserOAuthBinding binding = oauthBindingRepository
                .findByProviderAndPlatformUserId("CENTRAL_POINT_SYSTEM", centralUserId)
                .orElse(null);

        Member member;

        if (binding != null) {
            // 3a. 已綁定，直接登入
            member = binding.getMember();

            // 檢查會員是否被停用
            if (!member.isEnabled()) {
                throw new BusinessException("此帳號已被停用");
            }

            log.info("中央點數平台 OAuth 登入成功：會員 ID={}, Email={}", member.getId(), email);
        } else {
            // 3b. 未綁定，自動註冊新會員

            // 檢查 Email 是否已被使用
            if (memberRepository.existsByEmail(email)) {
                throw new BusinessException("此 Email 已被註冊，請使用帳號綁定功能");
            }

            // 建立新會員
            member = new Member();
            member.setName(name != null ? name : "中央點數平台使用者");
            member.setEmail(email);
            member.setPhone(userInfo.getPhone() != null ? userInfo.getPhone() : "");
            member.setPassword(null); // OAuth 登入不需要密碼
            member.setRole(Member.Role.ROLE_USER);
            member.setEnabled(true);

            member = memberRepository.save(member);

            // 建立點數帳戶
            PointAccount pointAccount = new PointAccount();
            pointAccount.setMember(member);
            pointAccount.setBalance(BigDecimal.ZERO);
            pointAccountRepository.save(pointAccount);

            // 建立 OAuth 綁定記錄
            UserOAuthBinding newBinding = new UserOAuthBinding();
            newBinding.setMember(member);
            newBinding.setProvider("CENTRAL_POINT_SYSTEM");
            newBinding.setPlatformUserId(centralUserId);
            newBinding.setPlatformEmail(email);
            oauthBindingRepository.save(newBinding);

            log.info("中央點數平台 OAuth 自動註冊新會員：ID={}, Email={}", member.getId(), email);
        }

        // 4. 產生 JWT Token
        return authService.generateTokensForMember(member);
    }

    @Override
    @Transactional
    public void bindCentralPointAccount(Long memberId, String accessToken) {
        // 1. 呼叫中央點數平台 API 驗證 Token
        CentralPointUserInfo userInfo = centralPointService.verifyTokenAndGetUserInfo(accessToken);
        if (userInfo == null) {
            throw new BusinessException("中央點數平台 Token 驗證失敗");
        }

        String centralUserId = userInfo.getUserId();
        String email = userInfo.getEmail();

        // 2. 查詢會員
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("會員不存在"));

        // 3. 檢查此中央平台帳號是否已被其他會員綁定
        oauthBindingRepository.findByProviderAndPlatformUserId("CENTRAL_POINT_SYSTEM", centralUserId)
                .ifPresent(existing -> {
                    throw new BusinessException("此中央點數平台帳號已被其他會員綁定");
                });

        // 4. 檢查此會員是否已綁定中央平台帳號
        oauthBindingRepository.findByMemberAndProvider(
                        member, "CENTRAL_POINT_SYSTEM")
                .ifPresent(existing -> {
                    throw new BusinessException("此會員已綁定中央點數平台帳號，請先解綁");
                });

        // 5. 建立綁定記錄
        UserOAuthBinding binding = new UserOAuthBinding();
        binding.setMember(member);
        binding.setProvider("CENTRAL_POINT_SYSTEM");
        binding.setPlatformUserId(centralUserId);
        binding.setPlatformEmail(email);
        oauthBindingRepository.save(binding);

        log.info("會員 {} 綁定中央點數平台帳號成功：{}", memberId, email);
    }

    @Override
    @Transactional
    public void unbindCentralPointAccount(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("會員不存在"));

        UserOAuthBinding binding = oauthBindingRepository
                .findByMemberAndProvider(member, "CENTRAL_POINT_SYSTEM")
                .orElseThrow(() -> new BusinessException("尚未綁定中央點數平台帳號"));

        // 檢查是否有設定密碼（如果沒有密碼且解綁，會無法登入）
        if (member.getPassword() == null || member.getPassword().isEmpty()) {
            throw new BusinessException("請先設定密碼後再解綁中央點數平台帳號");
        }

        oauthBindingRepository.delete(binding);
        log.info("會員 {} 解綁中央點數平台帳號成功", memberId);
    }

    /**
     * 驗證 Google ID Token
     */
    private GoogleIdToken.Payload verifyGoogleToken(String idTokenString) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(),
                    GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken != null) {
                return idToken.getPayload();
            }
        } catch (Exception e) {
            log.error("Google Token 驗證失敗", e);
        }
        return null;
    }
}

