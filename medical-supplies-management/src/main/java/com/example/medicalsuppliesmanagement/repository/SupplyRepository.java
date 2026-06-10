package com.example.medical.repository;

import com.example.medical.entity.Supply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SupplyRepository extends JpaRepository<Supply, Long> {

    // Lấy danh sách vật tư chưa bị xóa
    List<Supply> findByIsDeletedFalse();

    // Tìm kiếm theo tên (chứa từ khóa, không phân biệt hoa thường) và chưa xóa
    List<Supply> findByIsDeletedFalseAndNameContainingIgnoreCase(String name);
}