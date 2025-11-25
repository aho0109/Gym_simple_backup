package com.matsuzaka.gs_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
//@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Scanner {
    @Id
    @Column(length = 50)
    private String id;

    @Column(nullable = false, length = 100)
    private String name;

    // 使用外部 Enum 類別 Facility
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Facility facility;

    // 使用外部 Enum 類別 Purpose
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Purpose purpose;

    @CreationTimestamp
    private LocalDateTime createdTime;
}