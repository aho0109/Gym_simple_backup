package com.matsuzaka.gs_backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor // Lombok 自動生成建構子注入
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String requestPath = request.getRequestURI();
        System.out.println("🔍 JwtAuthFilter - 請求路徑: " + requestPath);

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("⚠️ JwtAuthFilter - 沒有 Authorization Header 或格式錯誤");
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7);
        System.out.println("✅ JwtAuthFilter - 找到 JWT Token: " + jwt.substring(0, Math.min(20, jwt.length())) + "...");

        try {
            userEmail = jwtService.extractUsername(jwt);
            System.out.println("✅ JwtAuthFilter - 解析出 Email: " + userEmail);
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            // 明確異常 1: Token 過期
            System.out.println("❌ JwtAuthFilter - Token 已過期: " + e.getMessage());
            sendUnauthorizedError(response, "Token 已過期");
            return;
        } catch (io.jsonwebtoken.security.SignatureException e) {
            // 明確異常 2: 簽名驗證失敗（Token 被篡改）
            System.out.println("❌ JwtAuthFilter - Token 簽名驗證失敗: " + e.getMessage());
            sendUnauthorizedError(response, "Token 簽名無效");
            return;
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            // 明確異常 3: Token 格式錯誤
            System.out.println("❌ JwtAuthFilter - Token 格式錯誤: " + e.getMessage());
            sendUnauthorizedError(response, "Token 格式無效");
            return;
        } catch (io.jsonwebtoken.UnsupportedJwtException e) {
            // 明確異常 4: Token 類型不支援
            System.out.println("❌ JwtAuthFilter - Token 類型不支援: " + e.getMessage());
            sendUnauthorizedError(response, "Token 類型不支援");
            return;
        } catch (IllegalArgumentException e) {
            // 明確異常 5: 必要參數缺失（如 claims 為空）
            System.out.println("❌ JwtAuthFilter - Token 參數無效: " + e.getMessage());
            sendUnauthorizedError(response, "Token 參數無效");
            return;
        } catch (Exception e) {
            // 其他異常：返回 500（伺服器錯誤）而不是 401
            System.err.println("❌ JwtAuthFilter - 未預期的異常: " + e.getClass().getSimpleName());
            System.err.println("❌ 錯誤訊息: " + e.getMessage());
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            try {
                response.getWriter().write("{\"error\":\"Internal Server Error\",\"message\":\"Token 處理異常\",\"status\":500}");
            } catch (IOException ex) {
                System.err.println("無法寫入回應: " + ex.getMessage());
            }
            return;
        }

        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            System.out.println("🔐 JwtAuthFilter - 載入使用者資料: " + userEmail);
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            if (jwtService.isTokenValid(jwt, userDetails)) {
                System.out.println("✅ JwtAuthFilter - Token 有效，設置認證");
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                System.out.println("✅ JwtAuthFilter - 認證設置完成，權限: " + userDetails.getAuthorities());
            } else {
                // Token 簽名驗證失敗或其他驗證邏輯失敗
                System.out.println("❌ JwtAuthFilter - Token 驗證失敗（簽名或其他原因）");
                sendUnauthorizedError(response, "Token 驗證失敗");
                return;
            }
        } else if (userEmail == null) {
            // 理論上不應該發生（因為已經在上面的 catch 中處理了），但防禦性編程
            System.out.println("⚠️ JwtAuthFilter - 無法解析 userEmail");
            sendUnauthorizedError(response, "Token 解析失敗");
            return;
        } else {
            // 已經認證過了，跳過
            System.out.println("⚠️ JwtAuthFilter - 已經認證，跳過");
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 輔助方法：發送 401 Unauthorized 回應
     */
    private void sendUnauthorizedError(HttpServletResponse response, String message) {
        try {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(
                    "{\"error\":\"Unauthorized\",\"message\":\"" + message + "\",\"status\":401}"
            );
        } catch (IOException ex) {
            System.err.println("無法寫入 401 回應: " + ex.getMessage());
        }
    }
}
