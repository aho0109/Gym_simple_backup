package com.matsuzaka.gs_backend.security;

import com.matsuzaka.gs_backend.model.entity.Member;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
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
    private final Member member;

    // 把權限與實體分開存，提升效能
    private final Collection<? extends GrantedAuthority> authorities;

    public MyUDImpl(Member member) {
        this.member = member;
        this.authorities = List.of(new SimpleGrantedAuthority(member.getRole().toString()));
    }


    // --- 以下是 UserDetails 介面要求的方法 ---

    /**
     * 返回使用者的權限 (角色)
     */
    // UserDetails 應該是「快照」
    // MyUDImpl 代表的是驗證當下那一刻的使用者狀態
    // 若有權限變更應透過 CRUD service 更新資料庫 → 使用者重新登入或強制刷新 token 才生效
    // 所以這裡僅單純回傳建構子時設定的權限集合，而非延遲查詢 authorities
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return member.getPassword();
    }

    @Override
    public String getUsername() {
        return member.getEmail();
    }

    // 以下四個布林值，如果你資料庫沒有對應欄位，預設回傳 true
    // 如果你有做「黑名單」或「帳號啟用」功能，就在這裡判斷
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true; // 如果你有 userEntity.isActive() 就在這回傳
    }


    // --- 其他自訂方法 ---
    public Long getMemberId() {
        return this.member.getId();
    }

}
