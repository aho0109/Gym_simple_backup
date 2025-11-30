package com.matsuzaka.gs_backend.security;

import com.matsuzaka.gs_backend.dto_vo.AuthResult;
import com.matsuzaka.gs_backend.dto_vo.request.LoginRequest;
import com.matsuzaka.gs_backend.dto_vo.request.RefreshTokenRequest;
import com.matsuzaka.gs_backend.dto_vo.request.RegisterRequest;
import com.matsuzaka.gs_backend.dto_vo.response.AuthResponse;
import com.matsuzaka.gs_backend.exception.AuthException;
import com.matsuzaka.gs_backend.exception.BusinessException;
import com.matsuzaka.gs_backend.exception.ResourceNotFoundException;
import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.entity.RefreshToken;
import com.matsuzaka.gs_backend.model.repository.MemberRepository;
import com.matsuzaka.gs_backend.model.repository.RefreshTokenRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
@RequiredArgsConstructor // 使用 Lombok 自動生成建構子注入
public class AuthService {

    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    // Refresh Token 有效期：7天 (可放在 application.properties)
    private final long REFRESH_TOKEN_VALIDITY_DAYS = 7;

    // Lombok 自動生成建構子注入

    /**
     * 1. 註冊
     */
    @Transactional
    public AuthResult register(RegisterRequest request) {
        // 檢查 Email/Phone 是否存在
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("此信箱已註冊過！"); // 建議自訂 Exception
        }
        if (memberRepository.existsByPhone(request.getPhone())) {
            throw new BusinessException("此號碼已註冊過！");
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
        /*String accessToken = jwtService.generateToken(new org.springframework.security.core.userdetails.User(
                savedMember.getEmail(), savedMember.getPassword(),
                java.util.Collections.singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority(savedMember.getRole().name()))
        ));
        String refreshToken = createAndSaveRefreshToken(savedMember);*/

        return generateTokens(savedMember);
    }

    /**
     * 2. 登入
     */
    @Transactional
    public AuthResult login(LoginRequest request) {
        // 0. 先檢查 Email 是否存在
        Member member = memberRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AuthException("信箱:" + request.getEmail() + " 尚未註冊"));
        // 0. 檢查帳號是否啟用
        if (!member.isEnabled()) {
            throw new AuthException("帳號已被停用，請聯繫客服");
        }
        // 1. 使用 Spring Security 的 AuthenticationManager 進行驗證
        // 這會自動呼叫 UserDetailsServiceImpl.loadUserByUsername 並比對密碼
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            System.out.println(e.getMessage());
            throw new AuthException("帳號或密碼錯誤");
        }

        // 2. 驗證通過，從 DB 抓取 Member
        /*Member member = memberRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.getEmail()));*/

        /*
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
        */

        return generateTokens(member);
    }

    /**
     * 3. 刷新 Token (實作 Token Rotation)
     *      驗證舊 Token
     *      撤銷舊 Token
     *      發放新 Token (Access + Refresh)
     */
    @Transactional
    public AuthResult refreshToken(String oldRefreshToken) {
        if (oldRefreshToken == null || oldRefreshToken.isBlank()) {
            throw new AuthException("Refresh Token 缺失");
        }
        // 1. 將前端傳來的明文 token 進行 HASH
        String oldRefreshTokenHash = hashToken(oldRefreshToken);

        // 2. 查詢 DB
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(oldRefreshTokenHash)
                .orElseThrow(() -> new AuthException("無效的 Refresh Token"));

        // 3. 檢查是否撤銷
        if (storedToken.getIsRevoked()) {
            // ⭐ 安全警報：這可能是一次重放攻擊 (Replay Attack)
            // 正常使用者不應該持有已撤銷的 token。
            // TODO: 最佳實踐：除了拋出例外，更嚴格的做法是撤銷該使用者「所有」的 Refresh Token，強制重新登入。
            // 這裡我們先簡單拋出例外。
            throw new AuthException("Token 已被撤銷，請重新登入");
        }
        //    檢查是否過期
        if (storedToken.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new AuthException("Token 已過期，請重新登入");
        }

        // 4. oldRefreshToken 驗證通過，發發新的 Access Token，並撤銷舊的 Refresh Token
        storedToken.setIsRevoked(true);
        storedToken.setRevokedTime(LocalDateTime.now());
        refreshTokenRepository.save(storedToken);

        // 2. 為會員生成全新的 Tokens (Access + 新 Refresh)
        Member member = storedToken.getMember();
        return generateTokens(member);
    }

    /**
     * 4. 登出
     */
    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null) return;

        String tokenHash = hashToken(refreshToken);
        refreshTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(token -> {
                    token.setIsRevoked(true);
                    token.setRevokedTime(LocalDateTime.now());
                    refreshTokenRepository.save(token);
                });
    }

    // --- Security Context Helpers ---

    /**
     * 私有輔助方法：從 SecurityContext 提取 MyUDImpl
     */
    private MyUDImpl getPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // 使用 Java 14+ 的 Pattern Matching (instanceof MyUDImpl principal)
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof MyUDImpl principal) {
            return principal;
        }
        throw new AuthException("用户未登入或身份異常");
    }

    /**
     * 取得當前登入的 Member 實體 (用於關聯設定)
     * 舊版，保留參考。
     * 利用 MyUDImpl 直接獲取 ID，並回傳 Hibernate Proxy 以提升效能。
     */
    @Transactional(readOnly = true) // 雖然 getReference 不查 DB，但保持 Transactional 是好習慣
    public Member getCurrentMember00() {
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
        throw new RuntimeException("未知 principal type: " + principal.getClass().getName());
    }

    /**
     * 取得當前登入會員的 ID
     * 最輕量的方法，直接從 Principal 取得 ID
     */
    public Long getCurrentMemberId() {
        return getPrincipal().getMemberId();
    }

    /**
     * 場景 1: 【外鍵設定專用】 (效能最佳)
     * 適用於：建立訂單、新增票券、記錄日誌等需要設定 FK 的場景。
     * 不會發送 SELECT 查詢，只會拿到 Hibernate Proxy。
     * 來源是 getPrincipal 所得到的 Member ID。
     */
    public Member getCurrentMemberReference() {
        try {
            return memberRepository.getReferenceById(getPrincipal().getMemberId());
        } catch (EntityNotFoundException e) {
            // 極端情況：Token 沒過期，但 DB 裡人被刪了。
            // 由於 getReference 是延遲載入，這個 Exception 通常會在真正使用資料時才爆開，
            // 但在 set FK 的場景下通常是安全的。
            throw new AuthException("會員資料參照失敗");
        }
    }

    /**
     * 場景 2: 【讀取資料專用】 (一般認證用)
     * 適用於：寄信、顯示個人資料、檢查狀態。
     * 會發送 SELECT 查詢，確保資料是熱騰騰的。
     * 來源是 getPrincipal 所得到的 Member ID。
     */
    public Member getCurrentMember() {
        return memberRepository.findById(getPrincipal().getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("查無此會員"));
    }

    /**
     * 場景 3: 【關鍵修改專用】 (悲觀鎖 SELECT ... FOR UPDATE)
     * 適用於：修改密碼、修改個人資料等「絕對不能併發」的操作。
     * 注意：這會鎖住該行記錄，直到 Transaction 結束。
     */
    public Member getCurrentMemberForUpdate() {
        return memberRepository.findByIdForUpdate(getPrincipal().getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("查無此會員"));
    }


    // --- Private Helper Methods ---

    /**
     * 統一生成 Tokens (Access + Refresh)
     * @return 回傳包含 Access Token 和 Refresh Token 的 AuthResult 物件
     */
    private AuthResult generateTokens(Member member) {
        String accessToken = jwtService.generateToken(new MyUDImpl(member));
        String refreshToken = createAndSaveRefreshToken(member);

        return new AuthResult(
                accessToken,
                refreshToken,
                member.getId(),
                member.getName(),
                member.getRole().name()
        );
    }

    /**
     * 公開方法：供 OAuth 服務使用
     * 為指定會員產生 Tokens
     */
    public AuthResult generateTokensForMember(Member member) {
        return generateTokens(member);
    }

    /**
     * 私有輔助方法：產生並存儲 Refresh Token
     * @return 回傳明文的 Refresh Token 給前端
     */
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

        return rawToken;
        // 回傳明文給前端，優先把 refresh token 放在 HttpOnly、Secure、SameSite cookie 中，避免被 JavaScript 讀取（減少 XSS 風險）。
        // 為何回傳明文（rawToken）給前端？
        //    伺服器只在 DB 存 tokenHash（不可逆的 hash），無法從 hash 還原原始 token。
        //    前端必須持有原始 refresh token 的明文，才可在後續向伺服器提出刷新請求（伺服器收到明文後再 hash 比對 DB）。
        // 為何要傳給前端？
        //    前端要在需要時（access token 過期）把 refresh token 送回伺服器換取新的 access token。
        //    若不傳給前端，瀏覽器/客戶端就沒辦法發起刷新流程。
    }

    /**
     * 私有輔助方法：對 Refresh Token 進行 SHA-256 雜湊
     */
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