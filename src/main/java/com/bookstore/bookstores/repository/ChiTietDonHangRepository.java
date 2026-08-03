package com.bookstore.bookstores.repository;

import com.bookstore.bookstores.entity.ChiTietDonHang;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHang, Long> {

    boolean existsBySachId(Long sachId);
}