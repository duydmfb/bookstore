package com.bookstore.bookstores.config; // sửa cho khớp package của bạn

import com.bookstore.bookstores.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    // Biến chuỗi secret thành SecretKey để jjwt dùng ký
    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // VIỆC 1: Sinh token
    public String sinhToken(String email, Role role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(email)            // sub = email
                .claim("role", role.name())// claim tuỳ ý: role
                .issuedAt(now)             // iat
                .expiration(expiryDate)    // exp  ← chính là cái bạn vừa trả lời đúng
                .signWith(getKey())        // ký bằng secret
                .compact();                // ra chuỗi Header.Payload.Signature
    }

    // VIỆC 2: Đọc toàn bộ claims ra
    private Claims layClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())      // verify chữ ký luôn ở bước này
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Lấy email từ token
    public String layEmail(String token) {
        return layClaims(token).getSubject();
    }

    // Lấy role từ token
    public String layRole(String token) {
       return layClaims(token).get("role",String.class);
    }

    // VIỆC 3: Kiểm tra token còn hợp lệ không
    public boolean kiemTraHopLe(String token) {
        try {
            layClaims(token); // nếu chữ ký sai hoặc hết hạn → ném exception
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}