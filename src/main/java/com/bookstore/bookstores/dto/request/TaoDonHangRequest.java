package com.bookstore.bookstores.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class TaoDonHangRequest {

    @NotEmpty(message = "Danh sách sản phẩm không được rỗng")
    @Valid
    private List<ChiTietDonHangRequest> danhSachChiTiet;

    private String maGiamGia; // Có thể null nếu không dùng coupon
}
