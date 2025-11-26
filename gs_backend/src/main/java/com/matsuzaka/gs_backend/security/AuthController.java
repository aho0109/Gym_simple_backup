package com.matsuzaka.gs_backend.security;

import com.matsuzaka.gs_backend.dto.request.LoginRequest;
import com.matsuzaka.gs_backend.dto.request.RefreshTokenRequest;
import com.matsuzaka.gs_backend.dto.request.RegisterRequest;
import com.matsuzaka.gs_backend.dto.response.AuthResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    /** TODO: 修改 login 方法，將 refresh token 放入 HttpOnly Cookie **/
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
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
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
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
    public ResponseEntity<String> logout(@RequestBody RefreshTokenRequest request) {
        authService.logout(request);
        return ResponseEntity.ok("Logged out successfully");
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
}