package com.bookstore.bookstores.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum TrangThaiDonHang {


    PENDING("Chờ xác nhận"),       // Đơn mới tạo, chờ hệ thống/admin duyệt
    CONFIRMED("Đã xác nhận"),     // Đã duyệt đơn, đang đóng gói chuẩn bị giao
    SHIPPING("Đang giao hàng"),   // Đã giao cho đơn vị vận chuyển
    DELIVERED("Đã giao hàng"),    // Khách đã nhận hàng và thanh toán thành công
    CANCELLED("Đã hủy"),          // Khách hoặc Admin hủy đơn
    REFUNDED("Đã hoàn tiền");     // Đơn bị trả lại và đã hoàn tiền cho khách

    private final String moTa;
}