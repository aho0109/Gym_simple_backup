package com.matsuzaka.gs_backend.controller;


import com.matsuzaka.gs_backend.dto_vo.response.MemberProfileResponse;
import com.matsuzaka.gs_backend.service.MemberService;
import com.matsuzaka.gs_backend.util.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    /**
     * 取得當前登入會員的基本資料
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<MemberProfileResponse>> getMyProfile() {
        MemberProfileResponse profile = memberService.getMyProfile();
        return ResponseEntity.ok(ApiResponse.success(profile));
    }
}
