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
        } catch (Exception e) {
            System.out.println("❌ JwtAuthFilter - Token 解析失敗: " + e.getMessage());
            // Token 解析失敗，直接放行，讓 SecurityConfig 處理 403
            filterChain.doFilter(request, response);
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
                System.out.println("❌ JwtAuthFilter - Token 無效或已過期");
            }
        } else {
            System.out.println("⚠️ JwtAuthFilter - 跳過認證 (userEmail=" + userEmail + ", 已認證=" + (SecurityContextHolder.getContext().getAuthentication() != null) + ")");
        }

        filterChain.doFilter(request, response);
    }
}
