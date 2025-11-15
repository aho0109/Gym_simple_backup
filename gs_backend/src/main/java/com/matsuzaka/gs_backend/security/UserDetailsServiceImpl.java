package com.matsuzaka.gs_backend.security;

import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.repository.MemberRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;

public class UserDetailsServiceImpl implements UserDetailsService {

    private final MemberRepository memberRepository;

    public UserDetailsServiceImpl(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    /**
     * Spring Security 在需要驗證時，會呼叫此方法。
     *
     * @param email (前端傳來的 username)
     */
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // 1. 從你的 member (表1) 查詢
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() ->
                        // UsernameNotFoundException 用於用戶名不存在的情況
                        new UsernameNotFoundException("查無此會員: " + email)
                );

        // 2. 檢查帳號狀態 (你設計的 is_enabled)
        if (!member.isEnabled()) {
            // Spring Security 有更精確的 DisabledException
            // DisabledException 用於帳號被禁用的情況
            throw new DisabledException("此帳號已被停用");
        }

        // 3. 將你的 Member 實體 轉換成 Spring Security 認識的 UserDetails
        // (我們使用 Spring Security 內建的 User 物件)
        return User.builder()
                .username(member.getEmail())
                .password(member.getPassword()) // 資料庫中儲存的「已加密」密碼
                .authorities(member.getRole().toString())
                .roles(member.getRole().toString())
                .build();
    }

}
