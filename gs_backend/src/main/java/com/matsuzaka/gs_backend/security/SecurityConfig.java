package com.matsuzaka.gs_backend.security;

// (你稍後還需要 JwtAuthFilter 和 UserDetailsService 的 import)

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // 啟用 @PreAuthorize 等方法級別的安全註解
public class SecurityConfig {

    // (下一步我們會建立 JwtAuthFilter)
    // private final JwtAuthFilter jwtAuthFilter;

    // (來自 UserDetailsServiceImpl)
    private final MyUDServiceImpl userDetailsService;

    /**
     * 最佳實踐：使用建構子注入 (Constructor Injection)
     * Spring 會自動將 JwtAuthFilter 和 UserDetailsService 的 Bean 注入進來。
     */
    public SecurityConfig(
            // JwtAuthFilter jwtAuthFilter,  // (下一步才會取消註解)
            MyUDServiceImpl userDetailsService
    ) {
        // this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
    }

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
     * 這是 Spring Security 執行身份驗證的「膠水」
     * 它會使用你自訂的 UserDetailsService (抓取會員)
     * 和你定義的 PasswordEncoder (比對密碼)
     */
    // SecurityFilterChain 中請求的認證流程會自動透過 AuthenticationConfiguration 提供的 AuthenticationManager，
    // 因此在某些情況下即使不顯式宣告 AuthenticationManager bean，Spring 仍能從現有的 AuthenticationProvider 或 UserDetailsService 自動組裝出一個管理器。
    // 但明確宣告 AuthenticationManager，可以在其他需要直接呼叫（例如 /login endpoint）時明確注入，避免自動配置帶來的不確定性，也方便未來自訂更多認證流程或替換 AuthenticationProvider。
    // Spring Security 6.x 之後，官方建議只註冊 AuthenticationManager bean 即可，即便會用到 OAuth2 或其他認證方式。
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
                        .requestMatchers(
                                "/api/v1/auth/register",
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh", // 重點，如果 access token 過期，可以用 refresh token 換新的，所以這裡必須要放行
                                "/api/v1/auth/logout",
                                "/hello/**"
                        ).permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**").permitAll()
                        .requestMatchers("/index.html").permitAll()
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