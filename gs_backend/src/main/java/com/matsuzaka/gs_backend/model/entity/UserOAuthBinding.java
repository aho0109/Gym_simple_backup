package com.matsuzaka.gs_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
//@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserOAuthBinding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="member_id", nullable = false)
    private Member member;

    //@Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private String provider;

    @Column(nullable = false, length = 255)
    private String platformUserId;

    @Column(length = 100)
    private String platformEmail;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime bindTime;

    private LocalDateTime unbindTime;

    @Column(columnDefinition = "TEXT")
    private String accessToken;

    @Column(columnDefinition = "TEXT")
    private String refreshToken;

    private LocalDateTime refreshTokenExpireTime;

    /**
     * 日後若要改成枚舉
     * OAuth Provider 枚舉
     * 支援多種第三方登入平台
     */
    public enum Provider {
        GOOGLE,              // Google OAuth 2.0
        LINE,                // LINE Login
        FACEBOOK,            // Facebook Login
        CENTRAL_POINT_SYSTEM // 中央點數平台 OAuth 2.0
    }
}