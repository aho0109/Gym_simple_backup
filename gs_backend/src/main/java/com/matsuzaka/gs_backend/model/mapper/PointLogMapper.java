package com.matsuzaka.gs_backend.model.mapper;

import com.matsuzaka.gs_backend.dto_vo.response.PointLogResponse;
import com.matsuzaka.gs_backend.model.entity.PointLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PointLogMapper {
    // 單筆物件轉換
    @Mapping(source = "type", target = "type")
    @Mapping(source = "type.description", target = "typeDescription")
    @Mapping(source = "status", target = "status")
    PointLogResponse toResponse(PointLog pointLog);

    // List 轉換
    List<PointLogResponse> toResponseList(List<PointLog> pointLogs);

    // 分頁結果轉換 (可選)，page 需自己包一層 map。
    default Page<PointLogResponse> toResponsePage(Page<PointLog> logPage) {
        return logPage.map(this::toResponse);
    }
}
