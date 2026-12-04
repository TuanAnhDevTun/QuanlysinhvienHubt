-- Dữ liệu giả lập để thử bảng điểm HUBT. Chạy CoSoDuLieu.sql trước, sau đó chạy toàn bộ tệp này.
-- Có thể chạy lại. Giữ nguyên hồ sơ, tài khoản và điểm đã có.
USE [StudentManager];
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;

DECLARE @Password varchar(100) = 'HubtDemo2026!';
DECLARE @Hash varchar(64) = LOWER(CONVERT(varchar(64),
    HASHBYTES('SHA2_256', LOWER(CONVERT(varchar(32), HASHBYTES('MD5', @Password), 2))), 2));
DECLARE @Students table (
    mssv varchar(50) PRIMARY KEY, ho nvarchar(50), dem nvarchar(50), ten nvarchar(50),
    ngay_sinh date, ma_lop varchar(20), ma_ctdt int
);
INSERT @Students VALUES
    ('26091001', N'Nguyễn', N'Hoàng', N'Nam', '20070610', 'DEMO-QTKD-K26', 260911),
    ('26091002', N'Trần', N'Phương', N'Thảo', '20070823', 'DEMO-QTKD-K26', 260911),
    ('26091003', N'Lê', N'Đức', N'Huy', '20070905', 'DEMO-QTKD-K26', 260911),
    ('26091004', N'Phạm', N'Minh', N'Châu', '20070619', 'DEMO-NNA-K26', 260912),
    ('26091005', N'Vũ', N'Thùy', N'Linh', '20071012', 'DEMO-NNA-K26', 260912),
    ('26091006', N'Đỗ', N'Gia', N'Bảo', '20071107', 'DEMO-NNA-K26', 260912);

INSERT dbo.Users (user_name, pass_word, permission)
SELECT demo.user_name, @Hash, demo.permission
FROM (SELECT mssv AS user_name, 's' AS permission FROM @Students
      UNION ALL SELECT 'gvhubtmau', 'g') demo
WHERE NOT EXISTS (SELECT 1 FROM dbo.Users u WITH (UPDLOCK, HOLDLOCK) WHERE u.user_name = demo.user_name);

INSERT dbo.KhoaVien (ma_khoa, ten_khoa)
SELECT demo.ma_khoa, demo.ten_khoa
FROM (VALUES ('DEMO-QTKD', N'Quản trị kinh doanh'), ('DEMO-NNA', N'Ngôn ngữ Anh')) demo(ma_khoa, ten_khoa)
WHERE NOT EXISTS (SELECT 1 FROM dbo.KhoaVien k WHERE k.ma_khoa = demo.ma_khoa);

INSERT dbo.ChuongTrinhDT (ma_ctdt, ten_ctdt)
SELECT demo.ma_ctdt, demo.ten_ctdt
FROM (VALUES (260911, N'Chương trình mẫu Quản trị kinh doanh'),
             (260912, N'Chương trình mẫu Ngôn ngữ Anh')) demo(ma_ctdt, ten_ctdt)
WHERE NOT EXISTS (SELECT 1 FROM dbo.ChuongTrinhDT p WHERE p.ma_ctdt = demo.ma_ctdt);

INSERT dbo.LopSV (ma_lop, ten_lop, ma_khoa)
SELECT demo.ma_lop, demo.ten_lop, demo.ma_khoa
FROM (VALUES ('DEMO-QTKD-K26', N'QTKD 26B', 'DEMO-QTKD'),
             ('DEMO-NNA-K26', N'NNA 26B', 'DEMO-NNA')) demo(ma_lop, ten_lop, ma_khoa)
WHERE NOT EXISTS (SELECT 1 FROM dbo.LopSV l WHERE l.ma_lop = demo.ma_lop);

INSERT dbo.SinhVien (mssv, ho, dem, ten, ngay_sinh, ma_lop, email, he_hoc, trang_thai, ma_ctdt)
SELECT s.mssv, s.ho, s.dem, s.ten, s.ngay_sinh, s.ma_lop,
       CONCAT(s.mssv, '@example.invalid'), N'Chính quy', N'Đang học', s.ma_ctdt
FROM @Students s
JOIN dbo.Users u ON u.user_name = s.mssv AND u.permission = 's'
WHERE NOT EXISTS (SELECT 1 FROM dbo.SinhVien old WHERE old.mssv = s.mssv);

DECLARE @Courses table (
    ma_hp varchar(20) PRIMARY KEY, ten_hp nvarchar(255), ma_khoa varchar(20), ma_ctdt int,
    thoi_luong varchar(12), tinchi tinyint, tinchi_hocphi float, trong_so float
);
INSERT @Courses VALUES
    ('DEMO301', N'Quản trị học', 'DEMO-QTKD', 260911, '3(3-0-0-6)', 3, 3, 0.6),
    ('DEMO302', N'Marketing căn bản', 'DEMO-QTKD', 260911, '3(2-1-0-6)', 3, 3, 0.5),
    ('DEMO401', N'Kỹ năng nghe tiếng Anh', 'DEMO-NNA', 260912, '2(1-1-0-4)', 2, 2, 0.5),
    ('DEMO402', N'Kỹ năng viết tiếng Anh', 'DEMO-NNA', 260912, '3(2-1-0-6)', 3, 3.5, 0.6);

INSERT dbo.HocPhan (ma_hp, ten_hp, ma_khoa, thoi_luong, tinchi, tinchi_hocphi, trong_so)
SELECT c.ma_hp, c.ten_hp, c.ma_khoa, c.thoi_luong, c.tinchi, c.tinchi_hocphi, c.trong_so
FROM @Courses c
WHERE NOT EXISTS (SELECT 1 FROM dbo.HocPhan h WHERE h.ma_hp = c.ma_hp);

INSERT dbo.HocPhanCTDT (ma_ctdt, ma_hp)
SELECT c.ma_ctdt, c.ma_hp FROM @Courses c
WHERE NOT EXISTS (SELECT 1 FROM dbo.HocPhanCTDT p WHERE p.ma_ctdt = c.ma_ctdt AND p.ma_hp = c.ma_hp);

INSERT dbo.LopDK (ma_hp, sl_dk, sl_toida, loai_lop, trang_thai)
SELECT c.ma_hp, 3, 35, 'HUBT-DEMO-EXTRA', N'Đang mở' FROM @Courses c
WHERE NOT EXISTS (SELECT 1 FROM dbo.LopDK l WHERE l.ma_hp = c.ma_hp AND l.loai_lop = 'HUBT-DEMO-EXTRA');

DECLARE @Classes table (ma_hp varchar(20) PRIMARY KEY, ma_lop_dk int);
INSERT @Classes
SELECT l.ma_hp, MIN(l.ma_lop_dk) FROM dbo.LopDK l JOIN @Courses c ON c.ma_hp = l.ma_hp
WHERE l.loai_lop = 'HUBT-DEMO-EXTRA' GROUP BY l.ma_hp;

INSERT dbo.PhanQuyenLopDK (ma_lop_dk, ma_giaovien)
SELECT c.ma_lop_dk, u.user_name FROM @Classes c
JOIN dbo.Users u ON u.user_name = 'gvhubtmau' AND u.permission = 'g'
WHERE NOT EXISTS (SELECT 1 FROM dbo.PhanQuyenLopDK p WHERE p.ma_lop_dk = c.ma_lop_dk AND p.ma_giaovien = u.user_name);

INSERT dbo.DangKyLop (mssv, ma_lop_dk, hoc_ky, diem_chuyen_can, diem_kiem_tra, diem_qt, diem_ck, diem_chu)
SELECT d.mssv, c.ma_lop_dk, d.hoc_ky, d.cc, d.kt, d.qt, d.ck, d.chu
FROM (VALUES
    ('26091001','DEMO301','20261',9.0,8.0,8.5,8.8,'A'),
    ('26091001','DEMO302','20262',9.5,8.5,9.0,9.0,'A+'),
    ('26091002','DEMO301','20261',8.5,7.0,7.8,8.0,'B'),
    ('26091002','DEMO302','20262',9.0,9.0,9.0,8.5,'A'),
    ('26091003','DEMO301','20261',6.0,4.5,5.3,3.0,'F'),
    ('26091003','DEMO302','20262',8.0,7.0,7.5,NULL,NULL),
    ('26091004','DEMO401','20261',9.5,9.0,9.3,9.2,'A+'),
    ('26091004','DEMO402','20262',9.0,8.0,8.5,8.0,'B+'),
    ('26091005','DEMO401','20261',8.0,7.5,7.8,7.5,'B'),
    ('26091005','DEMO402','20262',8.0,8.5,8.3,8.5,'B+'),
    ('26091006','DEMO401','20261',7.5,6.0,6.8,6.2,'C'),
    ('26091006','DEMO402','20262',NULL,NULL,NULL,NULL,'I')
) d(mssv,ma_hp,hoc_ky,cc,kt,qt,ck,chu)
JOIN @Classes c ON c.ma_hp = d.ma_hp
JOIN dbo.SinhVien s ON s.mssv = d.mssv
WHERE NOT EXISTS (SELECT 1 FROM dbo.DangKyLop existing WHERE existing.mssv = d.mssv AND existing.ma_lop_dk = c.ma_lop_dk);

COMMIT TRANSACTION;

SELECT s.mssv, CONCAT(s.ho, N' ', s.dem, N' ', s.ten) AS ho_ten, d.hoc_ky, h.ma_hp, h.ten_hp,
       d.ma_lop_dk, d.diem_chuyen_can, d.diem_kiem_tra, d.diem_qt, d.diem_ck, d.diem_chu
FROM dbo.SinhVien s JOIN dbo.DangKyLop d ON d.mssv = s.mssv
JOIN @Classes c ON c.ma_lop_dk = d.ma_lop_dk JOIN dbo.HocPhan h ON h.ma_hp = c.ma_hp
JOIN @Students sample ON sample.mssv = s.mssv
ORDER BY s.mssv, d.hoc_ky, h.ma_hp;
GO
