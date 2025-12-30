package com.matsuzaka.gs_backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // 啟用 @PreAuthorize 等方法級別的安全註解
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    // ⭐ 修改這裡：使用介面 UserDetailsService，而不是實作類別 MyUDServiceImpl
    // Spring 會自動找到你的 MyUDServiceImpl Bean (只要它是唯一的 UserDetailsService 實作)
    private final UserDetailsService userDetailsService;

    /**
     * 最佳實踐：使用建構子注入 (Constructor Injection)
     * Spring 會自動將 JwtAuthFilter 和 UserDetailsService 的 Bean 注入進來。
     */
    public SecurityConfig(JwtAuthFilter jwtAuthFilter, MyUDServiceImpl userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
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
     * 核心：定義 AuthenticationProvider (身份驗證提供者)
     * 這個 Bean 告訴 Spring Security 如何取得使用者資料和如何驗證密碼。
     * 我們使用 DaoAuthenticationProvider，並注入我們的 UserDetailsService 和 PasswordEncoder。
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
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
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))


                // 2. 定義 API 的授權規則
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers(
                                "/api/v1/auth/register",
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh", // 重點，如果 access token 過期，可以用 refresh token 換新的，所以這裡必須要放行
                                "/api/v1/auth/logout",
                                "/api/v1/oauth/google/login", // Google OAuth 登入放行
                                "/api/v1/oauth/central-point/login", // 中央點數平台 OAuth 登入放行
                                "/api/v1/scanner/**", // 掃描器 API 放行（TODO: 後續應該使用 API Key 認證）
                                "/api/v1/payments/callback", // 綠界回調必須放行
                                "/api/v1/payments/health-check", // 綠界健康檢查放行
                                "/api/v1/payments/test-callback", // 綠界參數測試放行
                                "/api/v1/payments/test-success/**", // 測試端點放行（生產環境應移除）
                                "/api/v1/ticket-plans", // 票券方案查詢放行（公開）
                                "/api/v1/ticket-plans/**", // 票券方案詳情放行（公開）
                                "/hello/**",
                                "/error"
                        ).permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**").permitAll()
                        .requestMatchers("/index.html").permitAll()
                        .anyRequest().authenticated()
                )

                // 3. 設定 Session 管理策略為「無狀態 (STATELESS)」
                // 這是 JWT 架構的關鍵，伺服器「不」儲存 session
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // 4. 設定我們的 AuthenticationProvider
                .authenticationProvider(authenticationProvider())
                // 5. 在 UsernamePasswordAuthenticationFilter 前加入我們的 JWT 過濾器
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);



        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 允許的前端網域 (開發環境)
        configuration.setAllowedOrigins(List.of("http://localhost:5173","http://localhost:5174", "http://localhost:3000", "http://localhost:63342/", "http://127.0.0.1:5500"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true); // 關鍵：允許攜帶 Cookie

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}