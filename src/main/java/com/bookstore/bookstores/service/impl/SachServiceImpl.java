package com.bookstore.bookstores.service.impl;

import com.bookstore.bookstores.dto.request.SachRequest;
import com.bookstore.bookstores.dto.request.SachUpdateRequest;
import com.bookstore.bookstores.dto.response.SachResponse;
import com.bookstore.bookstores.entity.Sach;
import com.bookstore.bookstores.exception.ResourceNotFoundException;
import com.bookstore.bookstores.repository.SachRepository;
import com.bookstore.bookstores.service.ISachService;
import org.springframework.stereotype.Service;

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

    // Constructor Injection chuẩn
    public SachServiceImpl(SachRepository sachRepository) {
        this.sachRepository = sachRepository;
    }
    @Override
    public List<SachResponse> danhSachSach() {
        return sachRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public SachResponse timIdSach(Long id) {
        Sach sach = sachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id: " + id));
        return toResponse(sach); // Map từ Entity sang Response DTO
    }


    @Override
    public SachResponse themSach(SachRequest sachRequest) {
        // 1. Chuyển từ Request DTO sang Entity để chuẩn bị lưu vào DB
        Sach sachMoi = new Sach();
        sachMoi.setTenSach(sachRequest.getTenSach());
        sachMoi.setGiaGoc(sachRequest.getGiaGoc());
        sachMoi.setSoLuongTonKho(sachRequest.getSoLuongTonKho());
        sachMoi.setPhanTramGiamGia(sachRequest.getPhanTramGiamGia());
        sachMoi.setTacGia(sachRequest.getTacGia());
        sachMoi.setMoTa(sachRequest.getMoTa());
        sachMoi.setHinhAnh(sachRequest.getHinhAnh());
        sachMoi.setActive(true); // nên thêm — sách mới tạo mặc định active
        // 2. Lưu Entity vào Database
        Sach sachDaLuu = sachRepository.save(sachMoi);

        // 3. Trả về Response DTO cho Client
        return toResponse(sachDaLuu);

    }

    @Override
    public SachResponse capNhatSach(Long id, SachUpdateRequest sachUpdateRequest) {

        Sach sachCu = sachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id: " + id));


        // Cập nhật dữ liệu mới từ request vào entity cũ
        if (sachUpdateRequest.getTenSach() != null)
            sachCu.setTenSach(sachUpdateRequest.getTenSach());
        if (sachUpdateRequest.getGiaGoc() != null)
            sachCu.setGiaGoc(sachUpdateRequest.getGiaGoc());
        if (sachUpdateRequest.getTacGia() != null)
            sachCu.setTacGia(sachUpdateRequest.getTacGia());
        if (sachUpdateRequest.getPhanTramGiamGia() != null)
            sachCu.setPhanTramGiamGia(sachUpdateRequest.getPhanTramGiamGia());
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

    @Override
    public boolean xoaSach(Long id) {
        if (!sachRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy sách để xóa với id: " + id);
        }
        sachRepository.deleteById(id);

        // Nếu KHÔNG tồn tại nữa (!) nghĩa là xóa thành công -> trả về true
        return !sachRepository.existsById(id);
    }


    private SachResponse toResponse(Sach sach) {
        if (sach == null) return null;
        BigDecimal giaSauGiam = tinhGiaSauGiam(sach.getGiaGoc(), sach.getPhanTramGiamGia());
        return new SachResponse(sach, giaSauGiam); // ✅ gọn hơn, đủ field hơn
    }

    private BigDecimal tinhGiaSauGiam(BigDecimal giaGoc, int phanTramGiamGia) {
        return giaGoc
                .multiply(BigDecimal.ONE.subtract(
                        BigDecimal.valueOf(phanTramGiamGia).divide(BigDecimal.valueOf(100))))
                .setScale(2, RoundingMode.HALF_UP); // ← thêm dòng này
    }

}
