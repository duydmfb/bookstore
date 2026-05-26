package com.bookstore.bookstores.dto.response;

import com.bookstore.bookstores.entity.Sach;
import jakarta.annotation.Nonnull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter //Generate tất cả getter
@Setter //Generate tất cả setter
@NoArgsConstructor //Generate constructor không tham số
@AllArgsConstructor //Generate constructor đầy đủ tham số
public class SachResponse {
    private Long id;
    private String tenSach;
    private String tacGia;
    private String moTa;
    private String hinhAnh;
    private BigDecimal giaGoc;
    private BigDecimal giaSauGiam;
    private boolean conHang;

    public SachResponse(@Nonnull Sach sach, BigDecimal giaSauGiam) {
        this.id = sach.getId();
        this.tenSach = sach.getTenSach();
        this.tacGia = sach.getTacGia();
        this.moTa = sach.getMoTa();
        this.hinhAnh = sach.getHinhAnh();
        this.giaGoc = sach.getGiaGoc();
        this.conHang = sach.getSoLuongTonKho() > 0;
        this.giaSauGiam= giaSauGiam;
    }

}
