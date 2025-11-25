package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.dto.response.MemberProfileResponse;
import com.matsuzaka.gs_backend.model.entity.Member;
import com.matsuzaka.gs_backend.model.repository.MemberRepository;
import com.matsuzaka.gs_backend.security.AuthService;
import com.matsuzaka.gs_backend.service.MemberService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final AuthService authService;

    public MemberServiceImpl(MemberRepository memberRepository, AuthService authService) {
        this.authService = authService;
        this.memberRepository = memberRepository;
    }

    /**
     * 取得當下個人資料
     * 使用 AuthService 取得目前登入的會員，並回傳其個人資料。
     * @return 會員個人資料
     */
    @Override
    public MemberProfileResponse getMyProfile() {
        Member currentMember = authService.getCurrentMember();
        return new MemberProfileResponse(
                currentMember.getId(),
                currentMember.getName(),
                currentMember.getPhone(),
                currentMember.getEmail(),
                currentMember.getCreatedTime(),
                currentMember.getUpdatedTime()
        );

    }
}