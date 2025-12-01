package com.matsuzaka.gs_backend.security;

import com.matsuzaka.gs_backend.dto_vo.AuthResult;
import com.matsuzaka.gs_backend.dto_vo.request.LoginRequest;
import com.matsuzaka.gs_backend.dto_vo.request.RefreshTokenRequest;
import com.matsuzaka.gs_backend.dto_vo.request.RegisterRequest;
import com.matsuzaka.gs_backend.dto_vo.response.AuthResponse;
import com.matsuzaka.gs_backend.util.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Cookie 常數
    private static final String REFRESH_TOKEN_COOKIE_NAME = "refresh_token";
    private static final String REFRESH_TOKEN_PATH = "/api/v1/auth"; // 修正：設為 /api/v1/auth 讓 logout 也能吃到 cookie
    private static final long REFRESH_TOKEN_MAX_AGE = 7 * 24 * 60 * 60; // 7 天 (秒)


    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>>  register(@Valid @RequestBody RegisterRequest request) { // 驗證規則要寫在 DTO 的欄位上（@NotNull、@NotBlank、@Size、@Email ...）。
        AuthResult result = authService.register(request);
        return buildAuthResponse(result);
    }

    /** TODO: 修改 login 方法，將 refresh token 放入 HttpOnly Cookie **/
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResult result = authService.login(request);
        return buildAuthResponse(result);
    }
    /*
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login02(@RequestBody LoginRequest request) {
        // 1. 驗證帳密，生成 Tokens
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        // 2. 製作 HttpOnly Cookie (這就是指令)
        ResponseCookie cookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true) // 關鍵！禁止前端 JS 讀取
                .secure(true)   // 建議開啟 (只允許 HTTPS 傳輸，本地開發若是 localhost 可暫關，但在 render/aws 必須開)
                .path("/api/auth/refresh") // 關鍵優化！只有請求 "/refresh" 路徑時，瀏覽器才會帶這個 Cookie，其他 API 不帶
                .maxAge(7 * 24 * 60 * 60) // 存活時間 (例如 7 天)
                .sameSite("Strict") // 防止 CSRF 攻擊
                .build();

        // 3. 回傳 Access Token (放在 Body) + Refresh Token (放在 Header 的 Set-Cookie)
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString()) // 放入 Response Header
                .body(new AuthResponse(accessToken)); // Access Token 還是給前端 JS 拿
    }
     */

    /** TODO: 修改 refreshToken 方法，從 HttpOnly Cookie 讀取 refresh token **/
    // 重點，如果 access token 過期，可以用 refresh token 換新的，所亦這裡必須要放行
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @CookieValue(name = REFRESH_TOKEN_COOKIE_NAME, required = false) String refreshToken) {

        // 不需要手動檢查 null，Service 會拋出 AuthException，GlobalExceptionHandler 會接住
        AuthResult result = authService.refreshToken(refreshToken);

        // 關鍵：使用 buildAuthResponse 來回傳，
        // 這樣 Response Header 就會包含新的 Set-Cookie，覆蓋掉舊的 Refresh Token
        return buildAuthResponse(result);
    }
    /*
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken02(
            @CookieValue(name = "refresh_token", required = false) String refreshToken) {

        if (refreshToken == null) {
            throw new RuntimeException("Refresh Token 缺失，請重新登入");
        }

        // 驗證 refreshToken 並發新的 accessToken...
        // ...
    }
     */

    /** TODO: 修改 logout 方法，讓後端能命令瀏覽器刪除 HttpOnly Cookie **/
    // 登出時，前端清掉手上的 Access Token，
    // 後端則要負責「命令」瀏覽器丟掉 Refresh Token。方法是發一個同名但存活時間為 0 的 Cookie。
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(name = REFRESH_TOKEN_COOKIE_NAME, required = false) String refreshToken) {

        System.out.println("🔓 收到登出請求");
        System.out.println("🍪 Refresh Token: " + (refreshToken != null ? "存在" : "不存在"));

        authService.logout(refreshToken);

        // 清除 Cookie (Max-Age=0)
        // 重要：path 和 sameSite 必須與設置時完全一致！
        ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN_COOKIE_NAME, "")
                .httpOnly(true)
                //.secure(true) // 生產環境必須為 true
                //.path(REFRESH_TOKEN_PATH)
                .secure(false) // 開發環境 false，與登入時一致
                .path("/") // 與登入時一致（已修改為根路徑）
                .maxAge(0) // 立即過期
                //.sameSite("Strict") // 防止 CSRF
                .sameSite("Lax") // 與登入時一致（已修改為 Lax）
                .build();

        System.out.println("✅ 已設置清除 Cookie 的 Header");

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success("已成功登出", null));
    }
    /*
    @PostMapping("/logout")
    public ResponseEntity<Void> logout02() {
        ResponseCookie cookie = ResponseCookie.from("refresh_token", "") // 值設為空
                .httpOnly(true)
                .path("/api/auth/refresh") // 路徑要跟原本的一樣
                .maxAge(0) // 關鍵！設為 0 代表立即過期 (刪除)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }
     */

    // --- Helper: 建構含 Cookie 的回應 ---

    private ResponseEntity<ApiResponse<AuthResponse>> buildAuthResponse(AuthResult result) {
        // 1. 建立 HttpOnly Cookie
        ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN_COOKIE_NAME, result.getRefreshToken())
                .httpOnly(true)
                .secure(false) // 開發環境 false (localhost), 生產環境 true (https)
                //.path(REFRESH_TOKEN_PATH) // 限制 Cookie 只在 /refresh 路徑下發送，其他 API 請求不會帶此 Cookie，節省頻寬並增加安全
                .path("/") // 修改：設為根路徑，讓所有請求都能帶上 Cookie（簡化且更可靠）
                //.sameSite("Strict") // 防止 CSRF
                .sameSite("Lax") // 修改：從 Strict 改為 Lax，Strict 在某些情況下太嚴格
                .build();

        // 2. 建立 Response Body (只含 Access Token)
        AuthResponse responseBody = new AuthResponse(
                result.getAccessToken(),
                result.getMemberId(),
                result.getName(),
                result.getRole()
        );

        // 3. 回傳
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success(responseBody));
    }
}