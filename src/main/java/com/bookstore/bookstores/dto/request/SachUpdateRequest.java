package com.bookstore.bookstores.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter //Generate tất cả getter
@Setter //Generate tất cả setter
@NoArgsConstructor //Generate constructor không tham số
@AllArgsConstructor //Generate constructor đầy đủ tham số
public class SachUpdateRequest {

    private  String tenSach;
    private  String tacGia;
    private BigDecimal giaGoc;
    private String moTa;
    private  String hinhAnh;
    private Boolean active;
    private Integer soLuongTonKho; // Integer thay int → có thể null
    private Integer phanTramGiamGia;
}
