package com.matsuzaka.gs_backend.dto_vo.response;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MemberProfileResponse {
    private Long id;
    private String name;
    private String phone;
    private String email;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
