package com.bookstore.bookstores.repository;

import com.bookstore.bookstores.entity.DonHang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DonHangRepository extends JpaRepository<DonHang, Long> {

    // 1. Lấy tất cả đơn hàng theo ID của khách hàng
    List<DonHang> findByKhachHangId(Long khachHangId);
    // 2. [Khuyên dùng cho API Lịch sử đơn hàng] Lấy theo Email khách hàng + Sắp xếp mới nhất lên đầu
    //List<DonHang> findByKhachHangEmailOrderByNgayDatDesc(String email);
}
