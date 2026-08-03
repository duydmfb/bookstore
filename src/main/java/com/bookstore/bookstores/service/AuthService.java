package com.bookstore.bookstores.service;

import com.bookstore.bookstores.config.JwtUtil;
import com.bookstore.bookstores.dto.request.LoginRequest;
import com.bookstore.bookstores.dto.request.RegisterRequest;
import com.bookstore.bookstores.dto.response.AuthResponse;
import com.bookstore.bookstores.entity.KhachHang;
import com.bookstore.bookstores.enums.Role;
import com.bookstore.bookstores.exception.EmailAlreadyExistsException;
import com.bookstore.bookstores.exception.InvalidCredentialsException;
import com.bookstore.bookstores.repository.KhachHangRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor   // Lombok tự sinh constructor cho các field final → Spring tự tiêm vào
public class AuthService {

    private final KhachHangRepository khachHangRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // ĐĂNG KÝ
    public AuthResponse register(RegisterRequest req) {
        // 1. Check email đã tồn tại chưa → có thì throw
        if (khachHangRepository.existsByEmail(req.getEmail())) {
            throw new EmailAlreadyExistsException("Email " + req.getEmail() + " đã được sử dụng: ");
        };

        // 2. Tạo KhachHang mới, set các field từ req
        KhachHang kh = KhachHang.builder()
                .hoTen(req.getHoTen())
                .email(req.getEmail())
                .soDienThoai(req.getSoDienThoai())
                .matKhau(passwordEncoder.encode(req.getMatKhau()))
                .role(Role.CUSTOMER) //set role mặc định = Role.CUSTOMER
                .build();

        // 3. Lưu xuống DB
        khachHangRepository.save(kh);

        // 4. Sinh token + trả AuthResponse
        String token = jwtUtil.sinhToken(kh.getEmail(), kh.getRole());

        return taoAuthResponse(kh, token);
    }

    // ĐĂNG NHẬP
    public AuthResponse login(LoginRequest req) {
        // 1. Tìm user theo email — không thấy thì throw "Email hoặc mật khẩu không đúng"
        KhachHang kh = khachHangRepository.findByEmail(req.getEmail())
                .orElseThrow(() ->  new InvalidCredentialsException ("Email hoặc mật khẩu không đúng"));

        // 2. So mật khẩu — sai thì throw CÙNG một câu chung
        if (!passwordEncoder.matches(req.getMatKhau(), kh.getMatKhau()))
            throw new InvalidCredentialsException ("Email hoặc mật khẩu không đúng");

        // 3. Đúng → sinh token + trả AuthResponse
        String token = jwtUtil.sinhToken(kh.getEmail(), kh.getRole());

        return taoAuthResponse(kh, token);
    }

    // Helper gom phần tạo response cho gọn (tránh lặp code)
    private AuthResponse taoAuthResponse(KhachHang kh, String token) {
        AuthResponse res = new AuthResponse();
        res.setToken(token);
        res.setHoTen(kh.getHoTen());
        res.setEmail(kh.getEmail());
        res.setRole(kh.getRole());
        return res;
    }
}