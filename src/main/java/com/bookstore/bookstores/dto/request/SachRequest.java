package com.bookstore.bookstores.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;



@Getter //Generate tất cả getter
@Setter //Generate tất cả setter
@NoArgsConstructor //Generate constructor không tham số
@AllArgsConstructor //Generate constructor đầy đủ tham số
public class SachRequest {

    private @NotBlank String tenSach;
    private @NotBlank String tacGia;
    private @NotNull @DecimalMin("0.0") BigDecimal giaGoc;
    private String moTa;
    private @Min(0) int phanTramGiamGia;
    private @Min(0) int soLuongTonKho;
    private  String hinhAnh;
}

