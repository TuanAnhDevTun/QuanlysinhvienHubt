# QuanlysinhvienHubt

Phần mềm quản lý sinh viên dùng Java Swing, Hibernate và SQL Server.

## Chạy dự án

1. Tạo cơ sở dữ liệu `StudentManager` bằng `Database/Database.sql`.
2. Cấu hình địa chỉ và tên đăng nhập SQL Server trong `StudentManagement/src/main/resources/hibernate.cfg.xml`. Đặt biến môi trường `QLSV_DB_PASSWORD` thành mật khẩu SQL Server trước khi chạy.
3. Mở thư mục `StudentManagement` dưới dạng dự án Maven với JDK 11, rồi chạy lớp `manager.ui.LoginUI`.

## Chức năng

- Sinh viên đăng nhập để xem kết quả môn học và tra cứu sinh viên.
- Giảng viên xem bảng điểm theo mã sinh viên hoặc mã lớp đăng ký.
- Quản trị viên mở **Đào tạo → Khoa và sinh viên** để thêm hoặc sửa khoa, tra cứu theo mã hoặc họ tên, lọc theo khoa và xem kết quả môn học của sinh viên được chọn.
- Khi thêm hồ sơ, mã sinh viên cần có tài khoản sinh viên tương ứng. Mã lớp và chương trình đào tạo phải tồn tại trong cơ sở dữ liệu.
