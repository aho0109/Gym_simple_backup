package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.dto_vo.response.MemberProfileResponse;

public interface MemberService {

    /**
     * 取得當下個人資料
     * 使用 AuthService 取得目前登入的會員，並回傳其個人資料。
     * @return 會員個人資料
     */
    MemberProfileResponse getMyProfile();

}
