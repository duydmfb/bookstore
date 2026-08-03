package com.bookstore.bookstores.service;

import com.bookstore.bookstores.dto.request.SachRequest;
import com.bookstore.bookstores.dto.request.SachUpdateRequest;
import com.bookstore.bookstores.dto.response.SachResponse;
import com.bookstore.bookstores.entity.Sach;

import java.math.BigDecimal;
import java.util.List;

public interface ISachService {

    // Lấy danh sách toàn bộ sách dưới dạng DTO
    List<SachResponse> danhSachSach();

    // Tìm sách theo ID và trả về DTO
    SachResponse timIdSach(Long id);

    // Nhận vào Request DTO để lưu và trả về Response DTO sau khi tạo thành công
    SachResponse themSach(SachRequest sachRequest);

    // Cập nhật dựa trên ID và thông tin mới từ Request DTO
    SachResponse capNhatSach(Long id, SachUpdateRequest sachUpdateRequest);

    // Xóa sách: Thay vì trả về Entity cũ, trả về boolean để xác nhận xóa thành công (hoặc void)
    boolean xoaSach(Long id);

    BigDecimal tinhGiaSauGiam(Sach sach);
}