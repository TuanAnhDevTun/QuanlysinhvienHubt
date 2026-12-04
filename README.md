# Quản lý sinh viên HUBT

Ứng dụng Java Swing, Hibernate và SQL Server cho sinh viên, giảng viên và quản trị viên.

## Khởi tạo cơ sở dữ liệu

1. Mở [Database.sql](Database/Database.sql) trong SQL Server Management Studio, kết nối với SQL Server bằng tài khoản có quyền tạo cơ sở dữ liệu và chạy toàn bộ tệp bằng **Execute**.
2. Tập lệnh tạo cơ sở dữ liệu `StudentManager` nếu chưa có, rồi tạo các bảng, khóa ngoại, view, thủ tục và dữ liệu mẫu. Có thể chạy lại trên cơ sở dữ liệu của dự án. Bản ghi hiện có và mật khẩu đã đổi được giữ lại.
3. Cấu hình địa chỉ, cổng và tên đăng nhập **SQL Server** trong `StudentManagement/src/main/resources/hibernate.cfg.xml`. Đặt biến môi trường `QLSV_DB_PASSWORD` bằng mật khẩu của tài khoản SQL Server trước khi mở IDE. Đây là thông tin kết nối cơ sở dữ liệu.
4. Mở thư mục `StudentManagement` dưới dạng dự án Maven với JDK 11 và chạy lớp `manager.ui.LoginUI`. Nếu JVM của IDE báo lỗi truy cập phản chiếu từ Hibernate cũ, thêm tùy chọn JVM `--add-opens java.base/java.lang=ALL-UNNAMED`.

## Tài khoản đăng nhập phần mềm

Mật khẩu ban đầu của các tài khoản mẫu bên dưới là **`HubtDemo2026!`**. Dùng bộ tài khoản này trên máy kiểm thử cục bộ.

| Tên đăng nhập | Vai trò | Thao tác thử |
|---|---|---|
| `adminhubt` | Quản trị viên | Mở **Đào tạo → Khoa và sinh viên**, thêm hoặc sửa khoa, thêm hoặc sửa hồ sơ, tìm theo mã/họ tên và lọc theo khoa, xem kết quả môn học. |
| `gvhubt` | Giảng viên | Tra cứu điểm theo mã sinh viên `26090001` hoặc mã lớp học phần ở bảng kết quả sau khi chạy SQL. Sửa và lưu điểm quá trình, điểm thi trong lớp được phân công. |
| `26090001` | Sinh viên | Xem kết quả hai học phần và tra cứu sinh viên. |
| `26090002` | Sinh viên | Xem kết quả Nguyên lý kế toán và thử bộ lọc khoa khác. |

Khi thêm hồ sơ, quản trị viên tạo tài khoản sinh viên trước bằng cùng mã sinh viên (8 chữ số). Có thể dùng lớp mẫu `HUBT-IT-K26` hoặc `HUBT-KT-K26` và chương trình đào tạo `260901`. Điểm chữ, GPA và CPA được hiển thị theo dữ liệu trong SQL Server. Lưu điểm quá trình hoặc điểm thi không tự tính lại các chỉ số này.
