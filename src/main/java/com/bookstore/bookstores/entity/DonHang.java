package com.bookstore.bookstores.entity;

import com.bookstore.bookstores.enums.TrangThaiDonHang;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "don_hang")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DonHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 1. Liên kết N-1 về KhachHang
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khach_hang_id", nullable = false)
    private KhachHang khachHang;

    @Column(name = "ngay_dat", nullable = false, updatable = false)
    private LocalDateTime ngayDat;

    @PrePersist
    protected void onCreate() {
        this.ngayDat = LocalDateTime.now();
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, length = 30)
    private TrangThaiDonHang trangThai = TrangThaiDonHang.PENDING;


    @OneToMany(mappedBy = "donHang", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChiTietDonHang> danhSachChiTiet = new ArrayList<>();

    //  Tổng tiền hàng của các chi tiết đơn, TRƯỚC khi áp dụng coupon
    @Column(name = "tong_tien_hang", nullable = false, precision = 12, scale = 0)
    private BigDecimal tongTienHang = BigDecimal.ZERO;

    //  Mã coupon khách nhập (cho phép null nếu không dùng)
    @Column(name = "ma_giam_gia", length = 50)
    private String maGiamGia;

    //  Số tiền thực tế đã giảm từ coupon (mặc định ZERO để tránh NullPointerException khi tính toán)
    @Column(name = "tien_giam_coupon", nullable = false, precision = 12, scale = 0)
    private BigDecimal tienGiamCoupon = BigDecimal.ZERO;

    //  Tổng tiền khách THỰC TẾ phải trả (tongTien = tongTienHang - tienGiamCoupon)
    @Column(name = "tong_tien", nullable = false, precision = 12, scale = 0)
    private BigDecimal tongTien = BigDecimal.ZERO;

    // ==================== COMMAND METHODS ====================

    // COMMAND: Đồng bộ quan hệ 2 chiều
    public void themChiTiet(ChiTietDonHang chiTiet) {
        getDanhSachChiTiet().add(chiTiet);
        chiTiet.setDonHang(this);
    }

    // COMMAND: Cập nhật lại toàn bộ tiền của đơn hàng chuẩn CQS (Command Query Separation)
    public void capNhatTongTien() {
        // Bước 1 — COMMAND: Cập nhật thanhTien cho từng dòng chi tiết trước
        getDanhSachChiTiet().forEach(ChiTietDonHang::capNhatThanhTien);

        // Bước 2 — QUERY: Cộng dồn tongTienHang thuần túy bằng getter
        this.tongTienHang = getDanhSachChiTiet().stream()
                .map(ChiTietDonHang::getThanhTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Tính tiền thực trả = tongTienHang - tienGiamCoupon
        this.tongTien = getTongTienHang().subtract(getTienGiamCoupon());

        // Đảm bảo không bị âm
        if (this.tongTien.compareTo(BigDecimal.ZERO) < 0) {
            this.tongTien = BigDecimal.ZERO;
        }
    }

    // FACTORY METHOD: Tiện lợi khi tạo đơn mới ở Service
    public static DonHang taoDonMoi(KhachHang khachHang) {
        DonHang donHang = new DonHang();
        donHang.setKhachHang(khachHang);
        return donHang;
    }

    // ==================== DEFENSIVE GETTERS ====================

    public TrangThaiDonHang getTrangThai() {
        return trangThai != null ? trangThai : TrangThaiDonHang.PENDING;
    }

    public List<ChiTietDonHang> getDanhSachChiTiet() {
        if (danhSachChiTiet == null) {
            danhSachChiTiet = new ArrayList<>();
        }
        return danhSachChiTiet;
    }

    public BigDecimal getTongTienHang() {
        return tongTienHang != null ? tongTienHang : BigDecimal.ZERO;
    }

    public BigDecimal getTienGiamCoupon() {
        return tienGiamCoupon != null ? tienGiamCoupon : BigDecimal.ZERO;
    }

    public BigDecimal getTongTien() {
        return tongTien != null ? tongTien : BigDecimal.ZERO;
    }
}
