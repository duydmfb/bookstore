package com.bookstore.bookstores.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration  //đánh dấu class này là nơi khai báo cấu hình
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Bean //bảo Spring: "method này tạo ra một object, giữ lại trong container để chỗ nào cần thì tự tiêm vào.
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                // 1. Tắt CSRF — không cần với REST API stateless
                .csrf(csrf -> csrf.disable())

                // 2. Stateless: không tạo session, mỗi request tự mang token
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 3. Khai báo route nào public, route nào cần auth
                .authorizeHttpRequests(auth -> auth
                        // Public: đăng ký, đăng nhập
                        .requestMatchers("/api/auth/**").permitAll()

                        // Public: xem sách — khách chưa đăng nhập cũng phải xem được
                        .requestMatchers(HttpMethod.GET, "/api/sach/**").permitAll()

                        // Chỉ ADMIN: thêm / sửa / xóa sách
                        .requestMatchers(HttpMethod.POST, "/api/sach/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/sach/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/sach/**").hasRole("ADMIN")

                        // Còn lại: chỉ cần đăng nhập
                        .anyRequest().authenticated()
                )

                // 4. Tắt form login HTML + HTTP Basic mặc định
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}