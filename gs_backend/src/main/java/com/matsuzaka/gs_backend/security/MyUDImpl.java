package com.matsuzaka.gs_backend.security;

import com.matsuzaka.gs_backend.model.entity.Member;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// 自行實作 UserDetails 介面
// 算是一種 適配器模式 (Adapter Pattern)
// 將你的 Member 實體轉換成 Spring Security 可理解的使用者詳細資訊。
// 這個類別的實例會被 UserDetailsServiceImpl 回傳，供 Spring Security 進行身份驗證和授權。
public class MyUDImpl implements UserDetails {

    // 包裝你的 Member 實體，
    // 是 組合 (Composition) 關係，取代 繼承 (Inheritance)
    final Member member;

    public MyUDImpl(Member member) {
        this.member = member;
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return "";
    }
}
