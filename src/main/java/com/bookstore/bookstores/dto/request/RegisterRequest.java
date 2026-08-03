package com.bookstore.bookstores.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
public class RegisterRequest {
    @Email(message = "Email không đúng định dạng")
    @NotBlank
    private String email;
    @Size(min = 8, message = "Mật khẩu phải có ít nhất 8 ký tự")
    //@Pattern(
            //regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#+-]).{8,}$",
            //message = "Mật khẩu phải có chữ hoa, chữ thường, số và ký tự đặc biệt"
    //)
    @NotBlank
    private String matKhau;
    //@Pattern(regexp = "^0\\d{9}$")
    @NotBlank
    private String soDienThoai;
    @NotBlank
    private String hoTen;
}
