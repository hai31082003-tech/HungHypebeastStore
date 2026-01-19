1.HungHypebeastStore – E-Commerce Backend System
HungHypebeastStore là hệ thống Backend cho cửa hàng thời trang, được xây dựng bằng 
Spring Boot theo hướng Clean Architecture.
Hệ thống tập trung giải quyết bài toán độ chính xác của tồn kho trong môi trường n
hiều người dùng, thông qua:
- Pessimistic Locking tại tầng Database
- Inventory Reservation (giữ chỗ hàng tồn kho trong quá trình thanh toán)

2.Mục tiêu hệ thống
- Đảm bảo không oversell (bán vượt tồn kho)
- Xử lý an toàn các tình huống concurrent checkout
- Phân tách rõ ràng giữa:
  + API Layer
  + Business Logic
  + Data Access


3.Kiến trúc dự án (Clean Architecture)
Dự án được tổ chức theo cấu trúc modular, dễ mở rộng và bảo trì:
- config/: Cấu hình Security (JWT), Email Service và JPA.
- controller/: Tiếp nhận và kiểm soát các Request API (Public & Admin).
- service/: Chứa Business Logic (Xử lý đơn hàng, tính toán kho, giữ chỗ).
- entity/: Ánh xạ các bảng cơ sở dữ liệu (Order, Reservation, ProductVariant...).
- repositories/: Lớp truy vấn dữ liệu sử dụng Spring Data JPA.
- dto/: Các đối tượng chuyển đổi dữ liệu giữa Client và Server.
- mapper/: Chuyển đổi linh hoạt giữa Entity và DTO.

4.Tech Stack & Requirements
- Java: 17
- Framework: Spring Boot 4.0.1
- Database: MySQL 8.0+
- Security: Spring Security & JWT (Json Web Token)
- Messaging: Spring Mail Starter
- Build Tool: Maven

5.Setup Guide
5.1.Cài đặt môi trường
- Đảm bảo máy đã cài đặt Java JDK 17 và Maven.
- Cài đặt MySQL Server.
5.2.Thiết lập Database:
   1.Tạo database mới trong MySQL: 
   - CREATE DATABASE hung_hypebeast_store
   2.Cấu hình kết nối trong file src/main/resources/application.properties
   - spring.datasource.url=jdbc:mysql://localhost:3306/hung_hypebeast_store
   - spring.datasource.username=YOUR_DB_USERNAME
   - spring.datasource.password=YOUR_DB_PASSWORD
   - spring.jpa.hibernate.ddl-auto=update
   3.Khởi chạy Server
   - Tải dependencies và build dự án : chạy lệnh "mvn clean install" 
   - Chạy ứng dụng : chạy lệnh "mvn spring-boot:run"
   - Ứng dụng sẽ khởi chạy tại: http://localhost:8080
  
6.Core Business Logic
6.1.Pessimistic Locking (Khóa ghi)
Để tránh tình trạng Race Condition (nhiều người mua cùng 1 sản phẩm cuối cùng), 
hệ thống sử dụng khóa ghi tại tầng Database khi thực hiện Checkout:

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ProductVariant> findByIdWithLock(Long id);

6.2.Inventory Reservation (Giữ chỗ tồn kho)
Quy trình checkout được thiết kế theo mô hình Reservation:
- Checkout
   1.Lock sản phẩm
   2.Trừ tồn kho
   3.Tạo bản ghi Reservation
   4.Thời gian giữ chỗ: 15 phút
- Thanh toán thành công
  1.Reservation → COMPLETED
  2.Đơn hàng được xác nhận
- Quá thời gian / hủy thanh toán
  1.Reservation → RELEASED
  2.Hệ thống tự động nhả kho