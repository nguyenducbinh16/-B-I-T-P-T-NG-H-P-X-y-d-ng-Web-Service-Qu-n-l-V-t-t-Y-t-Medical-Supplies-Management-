package com.example.medical.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "supplies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Supply {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 500)
    private String specification;  // quy cách

    @Column(length = 255)
    private String provider;       // nhà sản xuất

    @Column(length = 100)
    private String unit;           // đơn vị tính

    @Builder.Default
    private Integer quantity = 0;  // số lượng tồn kho

    @Builder.Default
    private Boolean isDeleted = false;  // xóa mềm

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    // Tự động cập nhật updatedAt khi update
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}