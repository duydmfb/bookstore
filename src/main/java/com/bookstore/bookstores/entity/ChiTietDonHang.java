package com.bookstore.bookstores.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "chi_tiet_don_hang")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChiTietDonHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 1. Liên kết N-1 về DonHang
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "don_hang_id", nullable = false)
    private DonHang donHang;

    // 2. Liên kết N-1 về Sach (Sản phẩm)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sach_id", nullable = false)
    private Sach sach;

    // 3. Số lượng mua
    @Column(name = "so_luong", nullable = false)
    private Integer soLuong;

    // 4. donGiaGoc — Giá niêm yết 1 cuốn TRƯỚC khi giảm giá
    @Column(name = "don_gia_goc", nullable = false, precision = 12, scale = 0)
    private BigDecimal donGiaGoc;

    // 5. Giá bán tại thời điểm đặt
    @Column(name = "gia_ban", nullable = false, precision = 12, scale = 0)
    private BigDecimal giaBan;

    // 6. Thành tiền = soLuong * giaBan
    @Column(name = "thanh_tien",precision = 12, scale = 0)
    private BigDecimal thanhTien;

    // ==================== FACTORY METHOD ====================
    public static ChiTietDonHang taoChiTiet(Sach sach, Integer soLuong, BigDecimal giaBan, BigDecimal donGiaGoc) {
        ChiTietDonHang chiTiet = new ChiTietDonHang();
        chiTiet.setSach(sach);
        chiTiet.setSoLuong(soLuong);
        chiTiet.setGiaBan(giaBan);
        chiTiet.setDonGiaGoc(donGiaGoc);
        chiTiet.capNhatThanhTien(); // Tự tính sẵn thanhTien trong RAM
        return chiTiet;
    }

    // ==================== CQS: QUERY & COMMAND ====================

    // QUERY: Chỉ tính toán và trả về thành tiền, KHÔNG thay đổi trạng thái (this.thanhTien).
    public BigDecimal tinhThanhTien() {
        if (soLuong == null || giaBan == null) {
            throw new IllegalStateException("Thiếu soLuong hoặc giaBan!");
        }
        return giaBan.multiply(BigDecimal.valueOf(soLuong));
    }

    // COMMAND: Thay đổi trạng thái this.thanhTien, trả về void.
    public void capNhatThanhTien() {
        this.thanhTien = tinhThanhTien(); // Gọi Query để gán giá trị
    }

    //JPA Lifecycle Hook: Lưới an toàn trước khi insert/update vào DB.
    @PrePersist
    @PreUpdate
    protected void onSaveOrUpdate() {
        capNhatThanhTien(); // Bắt buộc gọi Command để ghi giá trị vào Database
    }
}
