package com.bookstore.bookstores.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;


@Entity //đặt trên class, báo cho JPA biết: "class này là một bảng trong database"
@Table(name = "sach") //ặt trên class, chỉ định tên bảng trong MySQL. Nếu không có thì JPA tự đặt tên theo class.
@Getter //Generate tất cả getter
@Setter //Generate tất cả setter
@NoArgsConstructor //Generate constructor không tham số
@AllArgsConstructor //Generate constructor đầy đủ tham số
public class Sach {
    @Id //đặt trên field id, báo đây là khóa chính
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //bảo database tự động tăng id mỗi khi thêm bản ghi mới
    //IDENTITY nghĩa là để database tự quản lý việc tăng id
    private Long id;
    private String tenSach;
    private String tacGia;
    @Column(precision = 12, scale = 0)
    private BigDecimal gia;
    private int soLuongTonKho;
    private String moTa;
    private String hinhAnh;
    private boolean active;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khuyen_mai_id") // Cho phép NULL (Sách nào không giảm giá thì khuyen_mai_id = NULL)
    private KhuyenMai khuyenMai;


}
