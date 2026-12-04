# Quản lý sinh viên HUBT

Ứng dụng Java Swing, Hibernate và SQL Server cho sinh viên, giảng viên và quản trị viên.

## Khởi tạo cơ sở dữ liệu

1. Mở [CoSoDuLieu.sql](Database/CoSoDuLieu.sql) trong SQL Server Management Studio, kết nối với SQL Server bằng tài khoản có quyền tạo cơ sở dữ liệu và chạy toàn bộ tệp bằng **Execute**.
2. Tập lệnh tạo cơ sở dữ liệu `StudentManager` nếu chưa có, rồi tạo các bảng, khóa ngoại, view, thủ tục và dữ liệu mẫu. Có thể chạy lại trên cơ sở dữ liệu của dự án. Bản ghi hiện có và mật khẩu đã đổi được giữ lại.
3. Cấu hình địa chỉ, cổng và tên đăng nhập **SQL Server** trong `StudentManagement/src/main/resources/hibernate.cfg.xml`. Đặt biến môi trường `QLSV_DB_PASSWORD` bằng mật khẩu của tài khoản SQL Server trước khi mở IDE. Đây là thông tin kết nối cơ sở dữ liệu.
4. Mở thư mục `StudentManagement` dưới dạng dự án Maven với JDK 11 và chạy lớp `manager.ui.FrmDangNhap`. Khi nâng cấp từ bản cũ, chạy Clean and Build một lần để xóa lớp biên dịch mang tên cũ. Nếu JVM của IDE báo lỗi truy cập phản chiếu từ Hibernate cũ, thêm tùy chọn JVM `--add-opens java.base/java.lang=ALL-UNNAMED`.

## Tài khoản đăng nhập phần mềm

Mật khẩu ban đầu của các tài khoản mẫu bên dưới là **`HubtDemo2026!`**. Dùng bộ tài khoản này trên máy kiểm thử cục bộ.

| Tên đăng nhập | Vai trò | Thao tác thử |
|---|---|---|
| `adminhubt` | Quản trị viên | Mở **Quản lý khoa**, **Quản lý sinh viên**, **Quản lý môn học** hoặc **Quản lý kết quả**. |
| `gvhubt` | Giảng viên | Tra cứu điểm theo mã sinh viên `26090001` hoặc mã lớp học phần ở bảng kết quả sau khi chạy SQL. Sửa và lưu điểm chuyên cần, điểm kiểm tra, điểm quá trình, điểm thi và điểm chữ trong lớp được phân công. |
| `26090001` | Sinh viên | Xem kết quả hai học phần và tra cứu sinh viên. |
| `26090002` | Sinh viên | Xem kết quả Nguyên lý kế toán và thử bộ lọc khoa khác. |

Khi thêm hồ sơ, quản trị viên tạo tài khoản sinh viên trước bằng cùng mã sinh viên (8 chữ số). Có thể dùng lớp mẫu `HUBT-IT-K26` hoặc `HUBT-KT-K26` và chương trình đào tạo `260901`. Giảng viên chốt điểm chữ trong bảng. GPA tính theo điểm chữ và tín chỉ của học kỳ, CPA dùng điểm chữ cao nhất của mỗi học phần đến học kỳ đó. Thang điểm mặc định của dự án là A+/A = 4, B+ = 3,5, B = 3, C+ = 2,5, C = 2, D+ = 1,5, D = 1 và F = 0. Điểm I, R và kết quả chưa có điểm chữ không tham gia tính GPA. Nếu chưa có điểm chữ quy đổi, báo cáo dùng GPA/CPA đã lưu nếu có.

Giảng viên, sinh viên và quản trị viên đổi mật khẩu bằng **Đổi mật khẩu**. Sinh viên mở **Đăng ký học phần**, chọn học kỳ, dùng **Chọn học phần** để xem các môn thuộc chương trình, rồi bấm **Lưu đăng ký** sau khi thêm hoặc bỏ môn. Quản trị viên tạo tài khoản lẻ hoặc theo dải mã, đặt lại mật khẩu và xóa tài khoản trong **Quản lý tài khoản**.

## Quản lý đào tạo

- **Quản lý khoa** liệt kê số lớp, sinh viên và học phần của từng khoa. Có thể thêm, sửa và xóa khoa chưa có dữ liệu liên kết.
- **Quản lý môn học** lưu mã, tên, khoa phụ trách, thời lượng, tín chỉ, tín chỉ học phí và trọng số thi cuối kỳ. Mỗi học phần có thể gán vào chương trình đào tạo và khai báo học phần tiên quyết, học trước hoặc song hành.
- **Quản lý kết quả** tra cứu theo mã sinh viên, mã lớp hoặc mã học phần. Khi thêm kết quả, quản trị viên dùng **Chọn sinh viên** để tìm theo mã hoặc họ tên, rồi dùng **Gợi ý lớp học phần** để tìm theo mã lớp, mã hoặc tên học phần. Danh sách ưu tiên học phần sinh viên đã đăng ký và học phần thuộc chương trình. Có thể bật **Hiện tất cả lớp** để chọn lớp khác. Học kỳ được điền khi lớp chỉ có một học kỳ đã ghi nhận và ô học kỳ đang trống. Giảng viên chỉ xem, sửa các lớp được phân công.
- **Bảng điểm** tách chuyên cần, kiểm tra, quá trình, thi cuối kỳ và điểm chữ. Chuyên cần và kiểm tra được lưu riêng, không tự gộp vào điểm quá trình. Khi nâng cấp, chạy lại toàn bộ SQL để thêm hai cột. Các kết quả cũ hiển thị trống ở hai cột mới cho đến khi nhập điểm.
- Các biểu mẫu quản trị báo lỗi ngay dưới ô nhập và giữ nội dung đang sửa. Điểm không hợp lệ được đánh dấu trong chính ô của bảng.

## Dữ liệu mẫu mở rộng

Sau khi chạy `Database/CoSoDuLieu.sql`, chạy [DuLieuMau.sql](Database/DuLieuMau.sql) để thêm 2 khoa, 2 lớp sinh viên, 4 học phần, 6 sinh viên và 12 kết quả qua hai học kỳ. Các dòng gồm môn đạt, môn trượt và môn còn thiếu điểm. Chạy lại tệp giữ nguyên dữ liệu đã thêm hoặc chỉnh sửa.

Đăng nhập bằng mã sinh viên `26091001` đến `26091006`, hoặc tài khoản giảng viên `gvhubtmau`. Mật khẩu ban đầu là `HubtDemo2026!`. Kết quả truy vấn cuối tệp cho biết mã sinh viên, mã lớp học phần và từng điểm mẫu.

## Gợi ý học phần và sao chép bảng

- Trong **Đăng ký học phần**, chọn học kỳ rồi bấm **Chọn học phần**. Tìm theo mã hoặc tên có dấu hay không dấu. Bảng ưu tiên môn thuộc chương trình chưa đạt và đủ điều kiện đã khai báo. Cột cuối cho biết môn tiên quyết, học trước hoặc song hành còn thiếu. Chọn **Thêm vào đăng ký**, sau đó bấm **Lưu đăng ký** ở màn hình chính.
- Trong **Quản lý môn học**, lọc theo khoa hoặc theo chương trình đào tạo để xem các mã học phần tương ứng.
- Chọn ô rồi bấm **Ctrl+C**, hoặc nhấp đúp vào ô chỉ đọc để sao chép giá trị. Nhấp phải để sao chép ô, dòng hoặc toàn bộ bảng đang xem. Dòng và bảng được phân cột bằng tab để dán vào bảng tính.
