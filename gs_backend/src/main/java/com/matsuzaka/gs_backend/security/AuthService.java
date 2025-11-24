package com.matsuzaka.gs_backend.security;

import com.matsuzaka.gs_backend.dto.request.LoginRequest;
import com.matsuzaka.gs_backend.dto.request.RefreshTokenRequest;
import com.matsuzaka.gs_backend.dto.request.RegisterRequest;
import com.matsuzaka.gs_backend.dto.response.AuthResponse;
import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.RefreshToken;
import com.matsuzaka.gs_backend.model.repository.MemberRepository;
import com.matsuzaka.gs_backend.model.repository.RefreshTokenRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;


@Service
public class AuthService {

    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    // Refresh Token 有效期：7天 (可放在 application.properties)
    private final long REFRESH_TOKEN_VALIDITY_DAYS = 7;

    public AuthService(MemberRepository memberRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.memberRepository = memberRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * 1. 註冊
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 檢查 Email/Phone 是否存在
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("此信箱已註冊過！"); // 建議自訂 Exception
        }
        if (memberRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("此號碼已註冊過！");
        }

        // 建立 Member
        Member member = new Member();
        member.setName(request.getName());
        member.setEmail(request.getEmail());
        member.setPhone(request.getPhone());
        member.setPassword(passwordEncoder.encode(request.getPassword())); // 密碼加密
        member.setRole(Member.Role.ROLE_USER);
        member.setEnabled(true);

        Member savedMember = memberRepository.save(member);

        // 註冊後直接登入，回傳 Token
        // (這一步需要 UserDetails，我們可以用 jwtService 裡的 userDetailsServiceImpl 載入，
        //  或者簡單點，重新執行一次 login 流程，或是手動生成)
        // 這裡示範手動生成：
        String accessToken = jwtService.generateToken(new org.springframework.security.core.userdetails.User(
                savedMember.getEmail(), savedMember.getPassword(),
                java.util.Collections.singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority(savedMember.getRole().name()))
        ));
        String refreshToken = createAndSaveRefreshToken(savedMember);

        return new AuthResponse(accessToken, refreshToken);
    }

    /**
     * 2. 登入
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        // 1. 使用 Spring Security 的 AuthenticationManager 進行驗證
        // 這會自動呼叫 UserDetailsServiceImpl.loadUserByUsername 並比對密碼
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. 驗證通過，從 DB 抓取 Member
        Member member = memberRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // 3. 產生 Access Token (JWT)
        // 這裡我們需要再次建構 UserDetails 物件給 JwtService 用
        // 實務上可以優化，但這樣寫最直觀
        var userDetails = new org.springframework.security.core.userdetails.User(
                member.getEmail(), member.getPassword(),
                java.util.Collections.singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority(member.getRole().name()))
        );
        String accessToken = jwtService.generateToken(userDetails);

        // 4. 產生 Refresh Token (Opaque) 並存入 DB
        String refreshToken = createAndSaveRefreshToken(member);

        return new AuthResponse(accessToken, refreshToken);
    }

    /**
     * 3. 刷新 Token
     */
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        // 1. 將前端傳來的明文 token 進行 HASH
        String tokenHash = hashToken(request.getRefreshToken());

        // 2. 查詢 DB
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new RuntimeException("Invalid Refresh Token"));

        // 3. 檢查是否撤銷 或 過期
        if (storedToken.getIsRevoked()) {
            throw new RuntimeException("Token has been revoked");
        }
        if (storedToken.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token expired");
        }

        // 4. 驗證通過，發發新的 Access Token
        Member member = storedToken.getMember();
        var userDetails = new org.springframework.security.core.userdetails.User(
                member.getEmail(), member.getPassword(),
                java.util.Collections.singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority(member.getRole().name()))
        );
        String newAccessToken = jwtService.generateToken(userDetails);

        // (可選) 這裡可以選擇是否要「旋轉 (Rotate)」Refresh Token (即發一個新的，舊的作廢)
        // 為了簡單起見，我們這裡只回傳新的 Access Token，Refresh Token 維持不變
        return new AuthResponse(newAccessToken, request.getRefreshToken());
    }

    /**
     * 4. 登出
     */
    @Transactional
    public void logout(RefreshTokenRequest request) {
        String tokenHash = hashToken(request.getRefreshToken());
        refreshTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(token -> {
                    token.setIsRevoked(true);
                    token.setRevokedTime(LocalDateTime.now());
                    refreshTokenRepository.save(token);
                });
    }

    /**
     * 取得當前登入的 Member 實體 (用於關聯設定)
     * 利用 MyUDImpl 直接獲取 ID，並回傳 Hibernate Proxy 以提升效能。
     */
    @Transactional(readOnly = true) // 雖然 getReference 不查 DB，但保持 Transactional 是好習慣
    public Member getCurrentMember() {
        // 1. 從 SecurityContext 取得 Authentication
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new RuntimeException("尚未登入驗證");
        }

        Object principal = authentication.getPrincipal();

        // 2. 轉型為你的 MyUDImpl
        if (principal instanceof MyUDImpl) {
            MyUDImpl myUDImpl = (MyUDImpl) principal;

            // 3. (關鍵優化)
            // 不直接回傳 myUDImpl.getMember() (因為它是 detached 的)
            // 而是拿 ID 去要一個 "Reference" (Proxy)
            // 這不會觸發 SQL 查詢，但能讓 Hibernate 知道 "喔，這個 Member ID 是 xxx"
            // 當你執行 ticketOrder.setMember(memberProxy) 時，完全沒問題。
            return memberRepository.getReferenceById(myUDImpl.getMemberId());
            // P.S. 你需要在 MyUDImpl 裡加一個 getMemberId() 方法，或者 getMember().getId()
        }

        // 防禦性程式碼 (理論上不應該發生，除非你混用了其他的 UserDetails 實作)
        throw new RuntimeException("Unknown principal type: " + principal.getClass().getName());
    }


    // --- Private Helper Methods ---

    private String createAndSaveRefreshToken(Member member) {
        // 1. 產生隨機字串 (明文)
        String rawToken = UUID.randomUUID().toString();

        // 2. 計算 Hash
        String tokenHash = hashToken(rawToken);

        // 3. 存入 DB (先撤銷舊的? 視需求而定，這裡示範允許多裝置登入，直接新增)
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setMember(member);
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setIssuedTime(LocalDateTime.now());
        refreshToken.setExpireTime(LocalDateTime.now().plusDays(REFRESH_TOKEN_VALIDITY_DAYS));
        refreshToken.setIsRevoked(false);

        refreshTokenRepository.save(refreshToken);

        return rawToken; // 回傳明文給前端
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }


}