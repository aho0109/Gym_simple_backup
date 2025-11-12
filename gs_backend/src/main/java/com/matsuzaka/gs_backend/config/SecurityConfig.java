package com.matsuzaka.gs_backend.config;

// (你稍後還需要 JwtAuthFilter 和 UserDetailsService 的 import)

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // 啟用 @PreAuthorize 等方法級別的安全註解
public class SecurityConfig {

    // 稍後我們會在這裡注入 JWT 過濾器 (JwtAuthFilter)
    // @Autowired
    // private JwtAuthFilter jwtAuthFilter;

    // 稍後我們會在這裡注入 UserDetailsService
    // @Autowired
    // private UserDetailsService userDetailsService;

    /**
     * 核心：定義 PasswordEncoder (密碼加密器)
     * 我們使用 BCrypt，這是目前的黃金標準。
     * 你所有的密碼在存入 member 表之前，都必須用這個 Bean 來加密。
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 核心：定義 AuthenticationManager (身份驗證管理器)
     * 在 AuthController 的 /login 端點會用到它來驗證使用者。
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * 核心：SecurityFilterChain (安全過濾鏈)
     * 這是 Spring Security 的主要設定，決定了哪個 API 該放行，哪個該攔截。
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. 停用 CSRF (Cross-Site Request Forgery)
                // 因為我們使用 JWT，是無狀態的，不需要 CSRF 保護
                .csrf(csrf -> csrf.disable())

                // 2. 定義 API 的授權規則
                .authorizeHttpRequests(authz -> authz
                        // 允許我們設計的四個「認證」API 被公開訪問
                        .antMatchers(
                                "/api/v1/auth/register",
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/logout" // 登出本身可能需要 token，但請求體中會帶 refresh token
                        ).permitAll()

                        // (可選) 允許 Swagger / API 文件
                        .antMatchers("/v3/api-docs/**", "/swagger-ui/**").permitAll()

                        // 除了上述被 "permitAll" 的路徑外，「所有其他」的請求
                        // 都必須經過身份驗證（即 header 中必須有合法的 Access Token）
                        .anyRequest().authenticated()
                )

                // 3. 設定 Session 管理策略為「無狀態 (STATELESS)」
                // 這是 JWT 架構的關鍵，伺服器「不」儲存 session
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        // 4. (下一步) 在這裡加入你的 JWT 過濾器
        // http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}