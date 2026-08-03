package com.bookstore.bookstores.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "khuyen_mai")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KhuyenMai {

    // Khóa chính tự động tăng
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tên chương trình khuyến mãi (VD: "Sale hè 2026", "Black Friday")
    @Column(name = "ten_chuong_trinh", nullable = false, length = 150)
    private String tenChuongTrinh;

    // Phần trăm giảm giá (VD: 10, 20, 50 tương ứng 10%, 20%, 50%)
    @Column(name = "phan_tram_giam", nullable = false)
    private Integer phanTramGiam;

    // Ngày bắt đầu chương trình
    @Column(name = "ngay_bat_dau", nullable = false)
    private LocalDateTime ngayBatDau;

    // Ngày kết thúc chương trình
    @Column(name = "ngay_ket_thuc", nullable = false)
    private LocalDateTime ngayKetThuc;

    // Cờ bật/tắt khuyến mãi gấp cho Admin
    // Mặc định = true. Khi set = false thì đợt giảm giá dừng lập tức kể cả chưa hết ngàyKetThuc
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    // Quan hệ 1-N với Sach
    // Một chương trình khuyến mãi áp dụng cho danh sách nhiều cuốn sách
    @OneToMany(mappedBy = "khuyenMai", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @Builder.Default
    private List<Sach> danhSachSach = new ArrayList<>();

    // --- HELPER METHODS ---

    // Thêm một cuốn sách vào chương trình khuyến mãi này
    public void themSach(Sach sach) {
        danhSachSach.add(sach);
        sach.setKhuyenMai(this);
    }

    // Gỡ một cuốn sách khỏi chương trình khuyến mãi
    public void xoaSach(Sach sach) {
        danhSachSach.remove(sach);
        sach.setKhuyenMai(null);
    }

    // Kiếm tra chương trình có đang thực sự hiệu lực hay không
    public boolean isDangHieuLuc() {
        LocalDateTime now = LocalDateTime.now();
        return Boolean.TRUE.equals(this.active)
                && (now.isAfter(ngayBatDau) || now.isEqual(ngayBatDau))
                && (now.isBefore(ngayKetThuc) || now.isEqual(ngayKetThuc));
    }
}