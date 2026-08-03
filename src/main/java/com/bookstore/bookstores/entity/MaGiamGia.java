package com.bookstore.bookstores.entity;

import com.bookstore.bookstores.enums.LoaiGiamGia;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "ma_giam_gia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaGiamGia {

    // Khóa chính tự tăng
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã coupon duy nhất
    @Column(name = "ma", unique = true, nullable = false, length = 50)
    private String ma;

    // Loại giảm giá
    @Enumerated(EnumType.STRING)
    @Column(name = "loai", nullable = false, length = 30)
    private LoaiGiamGia loai;

    // Giá trị giảm
    @Column(name = "gia_tri", nullable = false, precision = 12, scale = 0)
    private BigDecimal giaTri;

    // Đơn tối thiểu để mã có hiệu lực
    @Column(name = "don_toi_thieu", precision = 12, scale = 0)
    private BigDecimal donToiThieu;

    // Trần giảm tối đa cho loại PHAN_TRAM
    @Column(name = "giam_toi_da", precision = 12, scale = 0)
    private BigDecimal giamToiDa;

    // Ngày bắt đầu có hiệu lực
    @Column(name = "ngay_bat_dau", nullable = false)
    private LocalDateTime ngayBatDau;

    // Ngày hết hạn
    @Column(name = "ngay_ket_thuc", nullable = false)
    private LocalDateTime ngayKetThuc;

    // Giới hạn tổng số lượt sử dụng của mã
    @Column(name = "so_luot_toi_da")
    private Integer soLuotToiDa;

    // Số lượt đã được khách hàng sử dụng
    @Column(name = "so_luot_da_dung", nullable = false)
    @Builder.Default
    private Integer soLuotDaDung = 0;

    // Cờ bật/tắt mã giảm giá cho Admin
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    // --- HELPER METHODS  ---

    // Kiểm tra mã giảm giá có đang hợp lệ về mặt thời gian, trạng thái và lượt dùng hay không.

    public boolean isDangHieuLuc() {
        LocalDateTime now = LocalDateTime.now();

        // 1. Kiểm tra active
        if (!Boolean.TRUE.equals(this.active)) return false;

        // 2. Kiểm tra khoảng thời gian
        if (now.isBefore(ngayBatDau) || now.isAfter(ngayKetThuc)) return false;

        // 3. Kiểm tra số lượt còn lại
        if (soLuotToiDa != null && soLuotDaDung >= soLuotToiDa) return false;

        return true;
    }

    // Tính toán chính xác số tiền được giảm dựa trên tổng tiền hàng của đơn.

    public BigDecimal tinhSoTienGiam(BigDecimal tongTienHang) {
        if (tongTienHang == null || !isDangHieuLuc()) {
            return BigDecimal.ZERO;
        }

        // Nếu đơn chưa đạt giá trị tối thiểu -> Không được giảm
        if (donToiThieu != null && tongTienHang.compareTo(donToiThieu) < 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal tienGiam = BigDecimal.ZERO;

        if (this.loai == LoaiGiamGia.SO_TIEN_CO_DINH) {
            tienGiam = this.giaTri;
        } else if (this.loai == LoaiGiamGia.PHAN_TRAM) {
            // tienGiam = tongTienHang * (giaTri / 100)
            tienGiam = tongTienHang.multiply(this.giaTri)
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);

            // Nếu có trần giảm tối đa và tiền giảm vượt trần -> Lấy trần giamToiDa
            if (giamToiDa != null && tienGiam.compareTo(giamToiDa) > 0) {
                tienGiam = giamToiDa;
            }
        }

        // Đảm bảo tiền giảm không vượt quá tổng tiền hàng
        if (tienGiam.compareTo(tongTienHang) > 0) {
            tienGiam = tongTienHang;
        }

        return tienGiam;
    }
}