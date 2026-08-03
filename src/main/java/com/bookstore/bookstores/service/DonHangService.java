package com.bookstore.bookstores.service;

import com.bookstore.bookstores.dto.request.ChiTietDonHangRequest;
import com.bookstore.bookstores.dto.request.TaoDonHangRequest;
import com.bookstore.bookstores.entity.ChiTietDonHang;
import com.bookstore.bookstores.entity.DonHang;
import com.bookstore.bookstores.entity.KhachHang;
import com.bookstore.bookstores.entity.Sach;
import com.bookstore.bookstores.exception.ResourceNotFoundException;
import com.bookstore.bookstores.repository.DonHangRepository;
import com.bookstore.bookstores.repository.KhachHangRepository;
import com.bookstore.bookstores.repository.MaGiamGiaRepository;
import com.bookstore.bookstores.repository.SachRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class DonHangService {

    private final KhachHangRepository khachHangRepository;
    private final SachRepository sachRepository;
    private final DonHangRepository donHangRepository;
    private final MaGiamGiaRepository maGiamGiaRepository;
    private final ISachService sachService;

    @Transactional
    public DonHang taoDonHang(String email, TaoDonHangRequest request) {

            // BƯỚC 1: Xác định khách hàng từ email token JWT
            KhachHang khachHang = khachHangRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng với email: " + email));

            // BƯỚC 2: Khởi tạo đơn hàng mới (Dùng Factory Method, mặc định PENDING và các số tiền = 0)
            DonHang donHang = DonHang.taoDonMoi(khachHang);

            // BƯỚC 3: Duyệt từng dòng sản phẩm trong request
            for (ChiTietDonHangRequest dong : request.getDanhSachChiTiet()) {

                // 3a. Tìm sách theo ID
                Sach sach = sachRepository.findById(dong.getSachId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với ID: " + dong.getSachId()));

                // 3b. Kiểm tra trạng thái active
                if (!sach.isActive()) {
                    throw new IllegalStateException("Sách '" + sach.getTenSach() + "' đã ngừng kinh doanh");
                }

                // 3c. Kiểm tra tồn kho
                if (sach.getSoLuongTonKho() < dong.getSoLuong()) {
                    throw new IllegalStateException("Sách '" + sach.getTenSach() + "' không đủ số lượng tồn kho (Còn: " + sach.getSoLuongTonKho() + ")");
                }

                // 3d & 3e. Snapshot đơn giá & Tạo ChiTietDonHang bằng Factory Method
                BigDecimal donGiaGoc = sach.getGia();
                BigDecimal giaBan = sachService.tinhGiaSauGiam(sach); // Gọi hàm qua interface ISachService

                // Factory Method taoChiTiet đã tự động tính thanhTien = giaBan * soLuong
                ChiTietDonHang ct = ChiTietDonHang.taoChiTiet(sach, dong.getSoLuong(), giaBan, donGiaGoc);

                // 3f. Đồng bộ quan hệ 2 chiều
                donHang.themChiTiet(ct);

                // 3g. Trừ số lượng tồn kho
                sach.setSoLuongTonKho(sach.getSoLuongTonKho() - dong.getSoLuong());
                sachRepository.save(sach);
            }

            // BƯỚC 4: Tính toán lại tổng tiền của đơn hàng
            // Chỉ cần gọi 1 hàm capNhatTongTien(), toàn bộ tongTienHang và tongTien sẽ được tự động tính chuẩn CQS
            donHang.capNhatTongTien();

            // (Xử lý coupon sẽ bổ sung ở bước tiếp theo...)

            // BƯỚC 5: Lưu đơn hàng (Cùng với danh sách chi tiết nhờ CascadeType.ALL)
            return donHangRepository.save(donHang);
        }

}

