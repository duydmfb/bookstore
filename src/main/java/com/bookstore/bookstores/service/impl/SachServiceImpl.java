package com.bookstore.bookstores.service.impl;

import com.bookstore.bookstores.dto.request.SachRequest;
import com.bookstore.bookstores.dto.request.SachUpdateRequest;
import com.bookstore.bookstores.dto.response.SachResponse;
import com.bookstore.bookstores.entity.KhuyenMai;
import com.bookstore.bookstores.entity.Sach;
import com.bookstore.bookstores.exception.ResourceNotFoundException;
import com.bookstore.bookstores.repository.ChiTietDonHangRepository;
import com.bookstore.bookstores.repository.SachRepository;
import com.bookstore.bookstores.service.ISachService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class SachServiceImpl implements ISachService {
    // Constructor Injection:
    // private final SachService sachService;
    // public SachController(SachService sachService) {
    //     this.sachService = sachService;
    // }

    private final SachRepository sachRepository;
    private final ChiTietDonHangRepository chiTietDonHangRepository;

    // Constructor Injection
    public SachServiceImpl(SachRepository sachRepository, ChiTietDonHangRepository chiTietDonHangRepository) {
        this.sachRepository = sachRepository;
        this.chiTietDonHangRepository = chiTietDonHangRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public List<SachResponse> danhSachSach() {
        return sachRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public SachResponse timIdSach(Long id) {
        Sach sach = sachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id: " + id));
        return toResponse(sach); // Map từ Entity sang Response DTO
    }

    @Transactional
    @Override
    public SachResponse themSach(SachRequest sachRequest) {
        // 1. Chuyển từ Request DTO sang Entity để chuẩn bị lưu vào DB
        Sach sachMoi = new Sach();
        sachMoi.setTenSach(sachRequest.getTenSach());
        sachMoi.setGia(sachRequest.getGia());
        sachMoi.setSoLuongTonKho(sachRequest.getSoLuongTonKho());
        sachMoi.setTacGia(sachRequest.getTacGia());
        sachMoi.setMoTa(sachRequest.getMoTa());
        sachMoi.setHinhAnh(sachRequest.getHinhAnh());
        sachMoi.setActive(true); // nên thêm — sách mới tạo mặc định active
        // 2. Lưu Entity vào Database
        Sach sachDaLuu = sachRepository.save(sachMoi);

        // 3. Trả về Response DTO cho Client
        return toResponse(sachDaLuu);

    }

    @Transactional
    @Override
    public SachResponse capNhatSach(Long id, SachUpdateRequest sachUpdateRequest) {

        Sach sachCu = sachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id: " + id));


        // Cập nhật dữ liệu mới từ request vào entity cũ
        if (sachUpdateRequest.getTenSach() != null)
            sachCu.setTenSach(sachUpdateRequest.getTenSach());
        if (sachUpdateRequest.getGia() != null)
            sachCu.setGia(sachUpdateRequest.getGia());
        if (sachUpdateRequest.getTacGia() != null)
            sachCu.setTacGia(sachUpdateRequest.getTacGia());
        if (sachUpdateRequest.getSoLuongTonKho() != null)
            sachCu.setSoLuongTonKho(sachUpdateRequest.getSoLuongTonKho());
        if (sachUpdateRequest.getMoTa() != null)
            sachCu.setMoTa(sachUpdateRequest.getMoTa());
        if (sachUpdateRequest.getHinhAnh() != null)
            sachCu.setHinhAnh(sachUpdateRequest.getHinhAnh());
        if (sachUpdateRequest.getActive() != null)
            sachCu.setActive(sachUpdateRequest.getActive());

        // Lưu lại vào DB
        Sach sachCapNhat = sachRepository.save(sachCu);

        // Trả về Response DTO
        return toResponse(sachCapNhat);
    }

    @Transactional
    @Override
    public boolean xoaSach(Long id) {
        // 1. Tối ưu: Dùng findById vừa lấy object 'sach', vừa check tồn tại và ném Exception
        Sach sach = sachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách để xóa với id: " + id));

        // 2. Hỏi ChiTietDonHangRepository xem sách này đã từng được bán chưa
        boolean daCoTrongDonHang = chiTietDonHangRepository.existsBySachId(id);

        if (daCoTrongDonHang) {
            // Nếu ĐÃ có đơn -> Soft Delete (Ẩn khỏi hệ thống để bảo toàn lịch sử hóa đơn)
            sach.setActive(false);
            sachRepository.save(sach);
        } else {
            // Nếu CHƯA từng có ai mua -> Hard Delete (Xóa hẳn khỏi Database)
            sachRepository.deleteById(id);
        }

        return true;
    }


    private SachResponse toResponse(Sach sach) {
        if (sach == null) return null;
        BigDecimal giaSauGiam = tinhGiaSauGiam(sach);
        return new SachResponse(sach, giaSauGiam);
    }

    @Override
    public BigDecimal tinhGiaSauGiam(Sach sach) {
        BigDecimal giaGoc = sach.getGia();
        KhuyenMai km = sach.getKhuyenMai();
        // NHÁNH 1: sách không thuộc chương trình nào -> giữ giá gốc
        // NHÁNH 2: có chương trình NHƯNG đã hết hạn / bị admin tắt -> cũng giữ giá gốc
        if (km == null || !km.isDangHieuLuc()) {
            return giaGoc;
        }

        // NHÁNH 3: đang giảm thật
        BigDecimal tiLeConLai = BigDecimal.valueOf(100 - km.getPhanTramGiam());
        return giaGoc.multiply(tiLeConLai)
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
    }

}
