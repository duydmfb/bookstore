package com.bookstore.bookstores.repository;

import com.bookstore.bookstores.entity.MaGiamGia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaGiamGiaRepository extends JpaRepository<MaGiamGia,Long> {

    Optional<MaGiamGia> findByMa(String ma);
    List<MaGiamGia> findByActiveTrue();
}
