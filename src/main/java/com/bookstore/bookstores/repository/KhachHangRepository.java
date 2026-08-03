package com.bookstore.bookstores.repository;

import com.bookstore.bookstores.entity.KhachHang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KhachHangRepository extends JpaRepository<KhachHang, Long> {
    Optional<KhachHang> findByEmail(String email);
    boolean existsByEmail(String email);

}
