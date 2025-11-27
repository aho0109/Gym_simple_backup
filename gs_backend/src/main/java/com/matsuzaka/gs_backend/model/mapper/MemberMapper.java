package com.matsuzaka.gs_backend.model.mapper;

import com.matsuzaka.gs_backend.dto_vo.response.MemberProfileResponse;
import com.matsuzaka.gs_backend.model.entity.Member;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MemberMapper {

    // 將 Member 實體轉換為 MemberProfileResponse DTO
    // MapStruct 會根據目標類（MemberProfileResponse）中的欄位名稱自動匹配來源類（Member）中的對應欄位。
    // 如果來源類有額外的欄位但目標類沒有匹配的欄位，這些額外欄位會被忽略。只有名稱相同的欄位會被映射。
    MemberProfileResponse toMemberProfileResponse(Member member);
}
