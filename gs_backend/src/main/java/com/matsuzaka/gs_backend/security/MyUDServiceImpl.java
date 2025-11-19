package com.matsuzaka.gs_backend.security;

import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.repository.MemberRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;

public class MyUDServiceImpl implements UserDetailsService {

    private final MemberRepository memberRepository;

    public MyUDServiceImpl(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    /**
     * Spring Security 在需要驗證時，會呼叫此方法。
     * @param email (前端傳來的 username)
     */
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 建議把「資料查詢與狀態檢查」留在 MyUDServiceImpl（負責從 repository 載入與拋例外）
        // 把「權限與 UserDetails 的行為」放到你自己的 MyUserDetails 裡

        // 核心邏輯分三步驟：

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
        return new MyUDImpl(member);
    }


        // (我們使用 Spring Security 內建的 User 物件)
    /**
     * 如果不自己實作 UserDetails，可以使用 Spring Security 提供的內建 User 類別
     * 範例如下：
     * return User.builder()
     *                 .username(member.getEmail()) // 重要，我們自定義用 email 當 username
     *                 .password(member.getPassword()) // 資料庫中儲存的「已加密」密碼
     *                 .authorities(member.getRole().toString()) // 把你傳的字串當作 GrantedAuthority 原樣加入，不會自動加前綴。
     *                 //.roles(member.getRole().toString()) // 會自動把傳入的角色字串加上 ROLE_ 前綴並加入 GrantedAuthority（底層也會呼叫 authorities）。
     *                 .disabled(member.isEnabled()) // 帳號是否啟用 (true: 啟用, false: 停用)
     *                 .build();
     */
        // 在 Spring Security 中「權限」指的是 GrantedAuthority （的實作類）
        // 也就是放在 Authentication.getAuthorities() 裡的一組字串，
        // 授權機制（像是 AccessDecisionVoter、hasRole/hasAuthority、方法保護等）會比對這組字串來決定是否允許存取。
        // roles("ADMIN") 的「加入為權限」意思是：
        //      把傳入的 ADMIN 轉成一個 GrantedAuthority 並放進 UserDetails 的 authorities 集合
        //      且會自動加上 ROLE_ 前綴，
        //      最後實際加入的權限字串是 ROLE_ADMIN。
        // authorities("ROLE_ADMIN") 的「加入為權限」意思是：
        //      把傳入的 ROLE_ADMIN 直接轉成一個 GrantedAuthority 並放進 UserDetails 的 authorities 集合，
        //      不會做任何前綴處理。
        //      最後實際加入的權限字串是 ROLE_ADMIN。
        // 這會影響授權判斷：例如 hasRole("ADMIN") 會檢查是否有 ROLE_ADMIN，而 hasAuthority("ROLE_ADMIN") 則檢查是否有該精確字串。若用 authorities("ADMIN") 則加入的是 ADMIN（不會自動加 ROLE_）。同時呼叫 authorities(...) 與 roles(...) 會造成重複（例如同時有 ADMIN 與 ROLE_ADMIN）。
    }

}
