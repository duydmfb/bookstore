# Tiến độ dự án Bookstore

REST API bán sách xây bằng Spring Boot 3.5 + Java 21 + MySQL.

**Cập nhật lần cuối:** 30/07/2026
**Đang làm:** `DonHangService` — nghiệp vụ tạo đơn hàng

---

## Tech stack

| Lớp | Công nghệ |
|---|---|
| Ngôn ngữ | Java 21 |
| Framework | Spring Boot 3.5, Spring Data JPA, Spring Security |
| Database | MySQL 8 |
| Auth | JWT (jjwt 0.13.0) + BCrypt |
| Build | Maven |
| Test API | Postman |

---

## Giai đoạn 1 — OOP thuần

Repo riêng: [`duydmfb/bookstore-java`](https://github.com/duydmfb/bookstore-java)

- [x] Interface `CoTimKiem`, `CoGiamGia`
- [x] Model `Sach`, `KhachHang`, `GioHang`, `DonHang`
- [x] Enum `Role`, `TrangThaiDonHang`
- [x] `SachService` dùng `Map` cho lookup O(1)
- [x] `GioHangService`
- [x] Xử lý lỗi bằng `IllegalArgumentException`

## Giai đoạn 2 — Collections & Exception

- [x] `List`, `Map`, `Set` và cách chọn đúng cấu trúc
- [x] Try-catch, custom exception, checked vs unchecked

## Giai đoạn 3 — Spring Boot REST API

### Nền tảng

- [x] Setup project, kết nối MySQL
- [x] CRUD `Sach` đầy đủ
- [x] DTO layer: `SachRequest`, `SachUpdateRequest`, `SachResponse`
  (có `giaSauGiam` và `conHang` tính động)
- [x] `@Transactional` cho method ghi, `readOnly = true` cho method đọc
- [x] Conditional delete: sách đã có đơn → soft delete (`active = false`);
  chưa ai mua → hard delete
- [x] `findByActiveTrue()` — danh sách công khai chỉ hiện sách đang bán

### Xác thực & bảo mật

- [x] `KhachHang` entity + repository (`findByEmail`, `existsByEmail`)
- [x] DTO auth: `RegisterRequest`, `LoginRequest`, `AuthResponse`
- [x] Mã hoá mật khẩu bằng BCrypt
- [x] `JwtUtil` — sinh token, đọc claims, kiểm tra hợp lệ
- [x] `AuthService` — register (chống trùng email) + login
- [x] `AuthController` — `POST /api/auth/register`, `POST /api/auth/login`
- [x] `SecurityConfig` — stateless, CSRF off, phân vùng route
- [x] `JwtFilter` — đọc token mỗi request, nạp `SecurityContext` kèm
  authority `ROLE_<role>`
- [x] **Phân quyền theo role** — `GET /api/sach/**` public;
  `POST`/`PUT`/`DELETE /api/sach/**` chỉ `ADMIN`
- [ ] Endpoint riêng cho admin xem **toàn bộ** sách (kể cả `active = false`)
  — thiếu cái này thì tắt nhầm sách là không tìm lại được để bật

### Xử lý lỗi

- [x] `GlobalExceptionHandler` với `@RestControllerAdvice`
- [x] `ResourceNotFoundException` → 404
- [x] `InvalidCredentialsException` → 401
- [x] `EmailAlreadyExistsException` → 409
- [x] `MethodArgumentNotValidException` → 400, gom nhiều lỗi theo từng field
- [ ] `DataIntegrityViolationException` → 409 (lỗi ràng buộc DB hiện đang
  hiện ra dưới dạng 403 bí ẩn — xem ghi chú "403 là mặt nạ")

### Nghiệp vụ đặt hàng

- [x] Entity `DonHang` — quan hệ `@ManyToOne` tới `KhachHang`,
  `@OneToMany` tới `ChiTietDonHang`
- [x] Entity `ChiTietDonHang` — hai `@ManyToOne` (tới `DonHang` và `Sach`)
- [x] Enum `TrangThaiDonHang` (PENDING → CONFIRMED → SHIPPING →
  DELIVERED / CANCELLED / REFUNDED), có kèm `moTa` tiếng Việt
- [x] Snapshot giá tại thời điểm mua: `donGiaGoc` (trước giảm) và
  `giaBan` (sau giảm)
- [x] Thang tiền đầy đủ: `thanhTien` → `tongTienHang` → `tongTien`
- [x] Helper `themChiTiet()` đồng bộ quan hệ hai chiều
- [x] Chuyển toàn bộ cột tiền sang `BigDecimal` `DECIMAL(12,0)` (VND)
- [ ] `DonHangService` — đọc giỏ → snapshot giá → trừ tồn kho → áp coupon
  → chốt `tongTien`, tất cả trong một `@Transactional`
- [ ] API tạo đơn, xem lịch sử đơn
- [ ] `GioHang` *(có thể bỏ — giỏ hàng xử lý phía frontend)*

### Khuyến mãi & mã giảm giá

- [x] Entity `KhuyenMai` — giảm giá theo **từng cuốn sách** (theo mùa),
  có `ngayBatDau` / `ngayKetThuc` / `active`, method `isDangHieuLuc()`
- [x] `Sach` `@ManyToOne` tới `KhuyenMai` (một sách thuộc tối đa
  một chương trình tại một thời điểm)
- [x] Entity `MaGiamGia` — coupon giảm **cả đơn**, hỗ trợ `PHAN_TRAM` và
  `SO_TIEN_CO_DINH`, có `donToiThieu`, `giamToiDa`, giới hạn số lượt
- [x] Enum `LoaiGiamGia`
- [x] `tinhSoTienGiam()` — logic tính coupon nằm trong entity (Rich Domain
  Model, vì chỉ dùng dữ liệu của chính nó)
- [x] `tinhGiaSauGiam()` trong service — 3 nhánh: không có chương trình /
  có nhưng hết hiệu lực / đang giảm thật
- [ ] CRUD API cho `KhuyenMai` và `MaGiamGia` (dành cho admin)
- [ ] Kiểm tra + tăng `soLuotDaDung` khi coupon được dùng
- [ ] **Quyết định còn treo:** coupon giảm ở cấp *đơn*, nên khi làm báo cáo
  "doanh thu theo từng đầu sách" phải chọn: báo cáo theo `thanhTien`
  (tổng theo sách sẽ lớn hơn doanh thu thật), hay phân bổ coupon về
  từng dòng theo tỉ lệ (chính xác hơn nhưng phải xử lý làm tròn)

### Hướng dữ liệu

- [ ] Analytics API — doanh thu theo ngày/tháng, sách bán chạy
- [ ] Event tracking — ghi nhận lượt xem, lượt thêm giỏ
- [ ] Batch job `@Scheduled` — tổng hợp dữ liệu định kỳ (ETL)
- [ ] Dashboard API + export CSV/Excel

### Khác

- [ ] Xử lý N+1 query bằng `JOIN FETCH` khi list sách kèm `KhuyenMai`
- [ ] Database migration với Flyway *(ưu tiên thấp, nhưng đã thấy lý do
  cần: `ddl-auto=update` không xóa được cột cũ)*

## Giai đoạn 4 — Frontend

- [ ] HTML/CSS/JavaScript cơ bản
- [ ] Giao diện: danh sách sách, chi tiết, đăng nhập, giỏ hàng
- [ ] Kết nối API, lưu và gửi JWT

## Giai đoạn 5 — Deploy

- [ ] Backend lên Render
- [ ] Database MySQL trên cloud
- [ ] Frontend lên Vercel
- [ ] Thêm link demo vào README

> **Ưu tiên CV:** deploy backend lên Render ngay sau khi `DonHangService`
> chạy được — không đợi analytics / ETL / dashboard xong. Một API chạy thật
> có sức nặng hơn repo nhiều tính năng chỉ chạy trên máy cá nhân.

---

## Ghi chú kỹ thuật & bài học

### Quy ước đặt tên

Class exception và method handler dùng tiếng Anh
(`InvalidCredentialsException`, `handleValidation`). Danh từ nghiệp vụ và
biến giữ tiếng Việt (`Sach`, `KhachHang`, `matKhau`, `hoTen`).

Theo CQS: **query** dùng `lay...` / `tinh...` / `is...`;
**command** dùng động từ ra lệnh `capNhat...` / `them...` / `xoa...`.

### Nguyên tắc snapshot — xương sống của thiết kế đơn hàng

> **Bảng luật trả lời "hôm nay tính thế nào".
> Đơn hàng trả lời "hôm đó đã tính thế nào".
> Cái sau không được phép đổi khi cái trước đổi.**

Giá sách, phần trăm khuyến mãi, luật coupon đều **sẽ thay đổi**. Nếu đơn
hàng đọc live từ các bảng đó thì hóa đơn cũ sẽ tự sửa quá khứ, hoặc không
tra được nữa khi luật bị xóa. Vì vậy mỗi bậc của thang tiền đều được đóng
băng vào `DonHang` / `ChiTietDonHang`:

```
donGiaGoc × soLuong                → giá niêm yết của dòng
  ↓ trừ giảm giá theo mùa
thanhTien (= giaBan × soLuong)     → tiền thực của dòng
  ↓ cộng tất cả các dòng
tongTienHang                       → tiền hàng của đơn
  ↓ trừ coupon
tongTien                           → tiền khách thực trả
```

Lưu **số tiền** đã giảm, không lưu phần trăm — số tiền là con số đã đóng
băng, không phụ thuộc luật còn tồn tại hay không. `maGiamGia` chỉ lưu để
truy vết, không dùng để tính lại.

Chính vì luật đổi được nên snapshot mới càng cần thiết. Hai thứ song song
và bổ trợ nhau, không thay thế nhau.

### `BigDecimal` cho tiền

`double` có lỗi làm tròn nhị phân cố hữu (`19.99 * 3` = `59.96999...`), và
sai số **tích lũy** khi cộng dồn — đúng chỗ tầng analytics sẽ làm.

- `BigDecimal` là **immutable**: mọi phép tính trả về object mới, bắt buộc
  phải gán lại. `tongTien.add(x);` mà quên gán thì **không cộng gì cả** và
  không báo lỗi — bug kinh điển.
- `precision` = tổng số chữ số; `scale` = số chữ số sau dấu phẩy.
  `DECIMAL(12,0)` cho VND (không có phần lẻ).
- Bỏ trống `@Column(precision/scale)` thì Hibernate tự áp giá trị không
  kiểm soát được → **phải khai giống nhau cho mọi cột tiền**.
- `multiply` cộng scale của hai toán hạng. `divide` **bắt buộc** truyền
  `RoundingMode`, nếu không sẽ ném `ArithmeticException` khi kết quả vô hạn
  tuần hoàn.
- **Nhân hết rồi mới chia một lần cuối.** Mỗi lần chia là một lần làm tròn;
  làm tròn nhiều lần thì sai số cộng dồn.
- Nếu scale trong code khác scale của cột, DB sẽ tự làm tròn ở chỗ mình
  không kiểm soát → chủ động làm tròn trong Java.

### Entity vs Service — trạng thái vs hành vi

**Entity lưu trạng thái (lưu cái gì), service làm hành vi (tính thế nào).**
Thêm field vào entity không phải là tính toán trong entity — nó là tạo chỗ
để ghi con số mà service tính ra.

Ngoại lệ hợp lệ: logic chỉ dùng dữ liệu **của chính entity đó** thì đặt
ngay trong entity (`MaGiamGia.tinhSoTienGiam()`, `KhuyenMai.isDangHieuLuc()`,
`ChiTietDonHang.tinhThanhTien()`). Đây gọi là **Rich Domain Model**, tốt hơn
**Anemic Domain Model** (entity rỗng chỉ có getter/setter, service phình to).

Thứ phải ở service là loại cần **phối hợp nhiều nguồn**: tra DB, kiểm tra
khách đã dùng coupon chưa, trừ tồn kho, tăng `soLuotDaDung`. Đó là *điều
phối*, không phải *tính toán thuần*.

### CQS — Command Query Separation

Một method chỉ nên là **một trong hai**:

- **Query** — trả về giá trị, KHÔNG đổi trạng thái. Gọi bao nhiêu lần cũng
  ra kết quả như nhau. → dễ viết unit test.
- **Command** — đổi trạng thái, trả về `void`.

Vi phạm CQS làm người đọc bị lừa: `.map(ChiTietDonHang::tinhThanhTien)`
trông như chỉ *đọc* số ra để cộng, nhưng thực ra đang *ghi* vào từng object.

Trong Stream API: **`map` dành cho biến đổi thuần, `forEach` mới là nơi hợp
lệ cho tác dụng phụ.** Đó là lý do Java đặt tên `forEach` riêng.

*(Ngoại lệ được chấp nhận rộng rãi: `stack.pop()` vừa trả về vừa xóa.
CQS là nguyên tắc để theo, không phải luật tuyệt đối.)*

### Quan hệ hai chiều trong JPA

JPA **chỉ nhìn phía giữ khóa ngoại** (`@ManyToOne`) để ghi cột FK. Chỉ
`list.add(chiTiet)` mà quên `chiTiet.setDonHang(this)` thì `don_hang_id`
sẽ null → vi phạm `nullable = false` → toang lúc lưu.

→ Luôn dùng helper method set cả hai chiều (`themChiTiet()`), không bao giờ
`add` trực tiếp.

Không đặt Lombok `@ToString` / `@EqualsAndHashCode` lên entity có quan hệ
hai chiều: gây đệ quy vô hạn hoặc kéo LAZY ngoài ý muốn.

`@ManyToOne` mặc định là **EAGER** — nên override về `LAZY`.

Không tự gán `new ArrayList<>()` trong getter của `@OneToMany`: Hibernate
thay list bằng collection riêng (`PersistentBag`) để theo dõi thay đổi, đè
mất nó thì Hibernate mất dấu các dòng con.

### Các bẫy đã gặp thật

**Annotation luôn gắn vào phần tử khai báo kế tiếp.** Comment mất một field
mà để nguyên annotation của nó thì annotation trôi xuống dính vào field
tiếp theo → lỗi mapping trỏ vào chỗ hoàn toàn khác.

**`@Builder.Default`:** Lombok gỡ phần khởi tạo khỏi field và chuyển vào
method chỉ builder gọi. Tạo object bằng `new` có thể ra `null` thay vì giá
trị mặc định mình nhìn thấy trong code. → Bỏ `@Builder` khỏi entity, giữ
field initializer, là cách triệt để nhất.

**`@PrePersist` chạy lúc Hibernate flush, KHÔNG phải lúc `new` object.**
Đừng để logic nghiệp vụ phụ thuộc vào thời điểm callback của JPA — callback
là **lưới an toàn**, không phải nơi đặt tính toán mà code khác trông chờ.
Sai chỗ này thì tổng tiền ra 0 mà không có exception nào.

**`.filter(x -> x != null)` có thể che mất bug** thay vì phòng thủ: thay vì
nổ `NullPointerException` cho biết, nó lặng lẽ bỏ qua và cho ra số sai.

**`@Transactional` phải dùng bản Spring**
(`org.springframework.transaction.annotation`), không phải
`jakarta.transaction`. Cả hai đều "chạy" nên đây là lỗi âm thầm. Bản Spring
có `readOnly` / `propagation` / `rollbackFor`; quy tắc rollback cũng khác:
Spring rollback với `RuntimeException`, jakarta rollback cả checked
exception.

**Gọi method qua tên interface là gọi static.** `ChiTietDonHangRepository`
(chữ hoa) là *bản thiết kế*; `chiTietDonHangRepository` (chữ thường) là
*object thật* Spring đã inject. Muốn làm việc phải gọi object thật.

**`existsById` + `findById` = hai query xuống DB.**
`findById(id).orElseThrow(...)` làm được cả hai việc trong một query.

### Soft delete vs hard delete

`chi_tiet_don_hang.sach_id` là FK `nullable = false` → DB **từ chối** xóa
sách đã có trong đơn. Nhưng sâu hơn: ngay cả khi xóa được thì cũng **không
nên** — hóa đơn cũ phải giữ được tham chiếu tới sách đã bán.

Giải pháp **conditional delete** — để service tự quyết dựa trên dữ liệu:

```
DELETE /api/sach/{id}
  ├── sách CHƯA có trong đơn nào → xóa hẳn (deleteById)
  └── sách ĐÃ có trong đơn       → chỉ set active = false
```

Điều kiện phân nhánh là **"đã có đơn hay chưa"** (`existsBySachId`),
KHÔNG phải `active`. Hai thứ độc lập: `active` là trạng thái bán/không bán;
"có đơn hàng hay chưa" là dữ liệu lịch sử.

Nguyên tắc chọn hướng an toàn: **bật cờ sai thì hồi phục được; xóa hẳn thì
mất vĩnh viễn.** Cái giá của một cú bấm nhầm chênh nhau rất xa.

Dữ liệu lịch sử được bảo vệ ở **cả tầng code lẫn tầng DB** — gọi là
*defense in depth*.

Kèm theo: soft delete chỉ trọn vẹn khi danh sách công khai lọc
`findByActiveTrue()`. Không lọc thì nút xóa nhìn như không có tác dụng.

### Spring Security & phân quyền

**Bẫy tiền tố `ROLE_`** — nguyên nhân số 1 của 403 bí ẩn:

| Nạp vào authority | Kiểm tra bằng |
|---|---|
| `"ROLE_ADMIN"` | `hasRole("ADMIN")` |
| `"ADMIN"` | `hasAuthority("ADMIN")` |

`hasRole()` **tự động thêm** tiền tố `ROLE_`; `hasAuthority()` khớp nguyên
văn. Chọn một cách và nhất quán.

**Thứ tự `requestMatchers` quyết định kết quả.** Spring Security duyệt từ
trên xuống và **dừng ở dòng khớp đầu tiên** → **cụ thể trước, tổng quát
sau**. Để `.anyRequest()` lên trước thì mọi dòng bên dưới thành vô nghĩa.

**Role nhúng trong payload JWT, không đọc live từ DB.** Đổi role trong DB
xong thì **token cũ vẫn mang role cũ** — phải login lại. Đây là bản chất
*stateless* của JWT, và cũng là lý do token nên hết hạn ngắn.

**Admin đầu tiên phải tạo thủ công** (SQL / seed script / migration), vì
`RegisterRequest` cố ý không có field `role` để chặn privilege escalation.
Admin đó mới phong cho người khác qua API.

`active` do **admin nhập** khi sửa (`SachUpdateRequest`), do **server gán**
khi tạo (`setActive(true)`) và khi xóa mềm — khác với `role`, thứ client
không bao giờ được gửi.

### Bài học debug — 403 là "mặt nạ"

Đã gặp **hai lần**, hai cơ chế khác nhau:

**Lần 1 — exception không ai bắt.** Spring forward request sang `/error`;
`/error` không nằm trong `permitAll` nên bị Security chặn → 403 che mất lỗi
thật. Ở chế độ `STATELESS`, lần dispatch sang `/error` không còn
`SecurityContext` nên bị coi là request vô danh.

**Lần 2 — thiếu token.** Đáng lẽ phải là 401, nhưng vì đã tắt `formLogin`
và `httpBasic` nên Spring Security không còn cách "thách thức" client đăng
nhập, rơi về `Http403ForbiddenEntryPoint` → chặn thẳng bằng 403.

Cách gỡ:
1. Đọc **stack trace từ dưới lên** để biết request đi được tới đâu. Nếu
   thấy tên service/controller của mình thì Security đã cho qua, lỗi nằm
   sâu hơn.
2. Bật `logging.level.org.springframework.security=DEBUG`.
3. Dán token vào jwt.io xem payload mang role gì.

### Schema evolution — `ddl-auto=update` chỉ thêm, không xóa

Xóa field khỏi entity thì cột cũ **vẫn còn trong DB**. Nếu cột đó
`NOT NULL` không default thì mọi lệnh INSERT sau đó đều fail
(`Field 'x' doesn't have a default value`). Hibernate không dám tự xóa cột
vì đó là mất dữ liệu.

→ Phải `ALTER TABLE ... DROP COLUMN` thủ công. Và đây chính là lý do tồn
tại của **Flyway/Liquibase**: viết từng bước thay đổi thành script có phiên
bản, chạy tuần tự, kiểm soát được cả việc xóa cột.

*(DBeaver có thể đang ở chế độ Manual Commit — chạy `UPDATE`/`ALTER` xong
phải **Commit**, nếu không thì chưa xuống DB thật.)*

### N+1 query problem

`Sach.khuyenMai` là LAZY → list 100 cuốn sách rồi gọi `getKhuyenMai()` cho
từng cuốn sẽ bắn 1 + 100 query. Lỗi kinh điển của JPA và là câu hỏi phỏng
vấn rất hay gặp. Cách chữa: `JOIN FETCH` trong query. Bật log SQL lên là
thấy ngay.

### Khái niệm độc lập — đừng để cái này quyết định cái kia

- `active` (công tắc ẩn/hiện của admin) vs `conHang` (suy ra từ
  `soLuongTonKho > 0`)
- `active` vs "sách đã có trong đơn hàng chưa" (dữ liệu lịch sử)
- Giảm giá theo **mùa** (gắn với từng cuốn sách → `ChiTietDonHang`) vs
  coupon (gắn với **cả đơn** → `DonHang`). Trộn vào nhau là hỏng báo cáo.
- `@Column(unique = true)` hoạt động ở tầng DB; `@NotBlank` / `@Email` hoạt
  động ở tầng application — hai việc độc lập.

### Bài học về phạm vi — quan trọng nhất của phiên này

Ý tưởng mới (coupon + khuyến mãi theo mùa) phát sinh **giữa chừng**, nhưng
thiết kế cũ **không phải đập đi** — chỉ thêm field và thêm bảng. Đó không
phải may: nguyên tắc snapshot vốn đã đúng nên nó chịu được thay đổi.

Kể cả dev nhiều năm cũng không thiết kế xong hết rồi mới code. Yêu cầu luôn
phát sinh — đó là bản chất nghề. Thứ phân biệt người có kinh nghiệm không
phải "vẽ sơ đồ hoàn hảo từ đầu", mà là **chọn được vài quyết định nền tảng
đủ vững để chịu được thay đổi sau này**.

Nên bài học không phải "lẽ ra phải vẽ sơ đồ trước", mà là:

> **Khoan mở rộng phạm vi khi phần cũ chưa chạy.**

Phiên này đã mở ba mặt trận cùng lúc (`DonHang` + `KhuyenMai` +
`MaGiamGia`) trong khi CV vẫn thiếu link demo. Hệ quả thật đã xuất hiện:
bỏ `phanTramGiamGia` khỏi `Sach` làm CRUD đang chạy tốt phải sửa lại
DTO + service, rồi lỗi cột cũ còn sót trong DB.

Cách làm đúng: **giữ nguyên các field snapshot, làm service chạy được
trước** (tạm đọc luật từ field cũ), rồi mới thay nguồn đọc sang bảng luật —
lúc đó chỉ sửa *bên trong service*, entity đơn hàng không phải đụng một
dòng nào. Đó chính là lợi ích của việc tách đúng trách nhiệm.