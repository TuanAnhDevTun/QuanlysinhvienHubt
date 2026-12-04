-- HUBT - cấu trúc dữ liệu và dữ liệu mẫu cho SQL Server 2014 trở lên.
-- Chạy toàn bộ tệp trong SSMS. Cơ sở dữ liệu đích: StudentManager.
-- Nếu đã có StudentManager, tập lệnh giữ dữ liệu cũ và chỉ thêm bản ghi mẫu còn thiếu.
USE [master];
GO
IF DB_ID(N'StudentManager') IS NULL
    EXEC(N'CREATE DATABASE [StudentManager]');
GO
USE [StudentManager];
GO
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

IF OBJECT_ID(N'dbo.SinhVien', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[SinhVien](
	[mssv] [varchar](50) NOT NULL,
	[ho] [nvarchar](50) NOT NULL,
	[dem] [nvarchar](50) NULL,
	[ten] [nvarchar](50) NOT NULL,
	[ngay_sinh] [datetime] NOT NULL,
	[ma_lop] [varchar](20) NOT NULL,
	[email] [nvarchar](255) NULL,
	[so_dt] [varchar](50) NULL,
	[dia_chi] [nvarchar](255) NULL,
	[he_hoc] [nvarchar](50) NULL,
	[trang_thai] [nvarchar](50) NULL,
	[image] [image] NULL,
	[ma_ctdt] [int] NOT NULL,
 CONSTRAINT [PK_SinhVien] PRIMARY KEY CLUSTERED 
(
	[mssv] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.LopSV', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[LopSV](
	[ma_lop] [varchar](20) NOT NULL,
	[ten_lop] [nvarchar](50) NOT NULL,
	[ma_khoa] [varchar](20) NOT NULL,
 CONSTRAINT [PK_LopSV] PRIMARY KEY CLUSTERED 
(
	[ma_lop] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.ThongTinSV', N'V') IS NULL
    EXEC(N'CREATE VIEW [dbo].[ThongTinSV]
AS
SELECT        dbo.SinhVien.mssv, dbo.SinhVien.ngay_sinh, dbo.SinhVien.ma_lop, dbo.SinhVien.email, dbo.SinhVien.so_dt, dbo.SinhVien.dia_chi, dbo.SinhVien.he_hoc, dbo.SinhVien.trang_thai, dbo.LopSV.ten_lop, STUFF(CONCAT(
                         CASE WHEN dbo.SinhVien.ho IS NOT NULL THEN CONCAT(N'' '', dbo.SinhVien.ho) ELSE N'''' END,
                         CASE WHEN dbo.SinhVien.dem IS NOT NULL THEN CONCAT(N'' '', dbo.SinhVien.dem) ELSE N'''' END,
                         CASE WHEN dbo.SinhVien.ten IS NOT NULL THEN CONCAT(N'' '', dbo.SinhVien.ten) ELSE N'''' END), 1, 1, N'''') AS ho_ten, dbo.SinhVien.image
FROM            dbo.LopSV INNER JOIN
                         dbo.SinhVien ON dbo.LopSV.ma_lop = dbo.SinhVien.ma_lop');
GO

IF OBJECT_ID(N'dbo.DsLopSV', N'V') IS NULL
    EXEC(N'CREATE VIEW [dbo].[DsLopSV]
AS
SELECT        dbo.SinhVien.mssv, dbo.SinhVien.ho, dbo.SinhVien.dem, dbo.SinhVien.ten, dbo.SinhVien.ngay_sinh, dbo.LopSV.ten_lop
FROM            dbo.LopSV INNER JOIN
                         dbo.SinhVien ON dbo.LopSV.ma_lop = dbo.SinhVien.ma_lop');
GO

IF OBJECT_ID(N'dbo.HocPhan', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[HocPhan](
	[ma_hp] [varchar](20) NOT NULL,
	[ten_hp] [nvarchar](255) NOT NULL,
	[thoi_luong] [varchar](12) NOT NULL,
	[tinchi] [tinyint] NOT NULL,
	[tinchi_hocphi] [float] NOT NULL,
	[trong_so] [float] NOT NULL,
	[ma_khoa] [varchar](20) NULL,
 CONSTRAINT [PK_HocPhan] PRIMARY KEY CLUSTERED 
(
	[ma_hp] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.DangKyLop', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[DangKyLop](
	[mssv] [varchar](50) NOT NULL,
	[ma_lop_dk] [int] NOT NULL,
	[hoc_ky] [varchar](8) NOT NULL,
	[diem_qt] [float] NULL,
	[diem_ck] [float] NULL,
	[diem_chu] [varchar](2) NULL,
 CONSTRAINT [PK_DangKyLop_1] PRIMARY KEY CLUSTERED 
(
	[mssv] ASC,
	[ma_lop_dk] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.LopDK', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[LopDK](
	[ma_hp] [varchar](20) NOT NULL,
	[sl_dk] [smallint] NULL,
	[sl_toida] [smallint] NULL,
	[loai_lop] [varchar](50) NULL,
	[trang_thai] [nvarchar](50) NULL,
	[ma_lop_dk] [int] IDENTITY(1,1) NOT NULL,
 CONSTRAINT [PK_LopDK] PRIMARY KEY CLUSTERED 
(
	[ma_lop_dk] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.BangdiemSV', N'V') IS NULL
    EXEC(N'CREATE VIEW [dbo].[BangdiemSV]
AS
SELECT        dbo.DangKyLop.mssv, dbo.DangKyLop.ma_lop_dk, dbo.DangKyLop.hoc_ky, dbo.DangKyLop.diem_qt, dbo.DangKyLop.diem_ck, dbo.DangKyLop.diem_chu, dbo.HocPhan.ten_hp, dbo.HocPhan.ma_hp, dbo.HocPhan.tinchi
FROM            dbo.DangKyLop INNER JOIN
                         dbo.LopDK ON dbo.DangKyLop.ma_lop_dk = dbo.LopDK.ma_lop_dk INNER JOIN
                         dbo.HocPhan ON dbo.LopDK.ma_hp = dbo.HocPhan.ma_hp
WHERE        (dbo.DangKyLop.diem_chu IS NOT NULL)');
GO

IF OBJECT_ID(N'dbo.KhoaVien', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[KhoaVien](
	[ma_khoa] [varchar](20) NOT NULL,
	[ten_khoa] [nvarchar](255) NOT NULL,
 CONSTRAINT [PK_KhoaVien_1] PRIMARY KEY CLUSTERED 
(
	[ma_khoa] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.DsHP', N'V') IS NULL
    EXEC(N'CREATE VIEW [dbo].[DsHP]
AS
SELECT        dbo.HocPhan.ma_hp, dbo.HocPhan.ten_hp, dbo.HocPhan.thoi_luong, dbo.HocPhan.tinchi, dbo.HocPhan.tinchi_hocphi, dbo.HocPhan.trong_so, dbo.KhoaVien.ten_khoa
FROM            dbo.HocPhan INNER JOIN
                         dbo.KhoaVien ON dbo.HocPhan.ma_khoa = dbo.KhoaVien.ma_khoa');
GO

IF OBJECT_ID(N'dbo.ChuongTrinhDT', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[ChuongTrinhDT](
	[ma_ctdt] [int] NOT NULL,
	[ten_ctdt] [nvarchar](255) NOT NULL,
 CONSTRAINT [PK_ChuongTrinhDT] PRIMARY KEY CLUSTERED 
(
	[ma_ctdt] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.DangKyHP', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[DangKyHP](
	[mssv] [varchar](50) NOT NULL,
	[ma_hp] [varchar](20) NOT NULL,
	[hoc_ky] [varchar](8) NOT NULL,
	[ngay_dk] [date] NOT NULL,
 CONSTRAINT [PK_DangKyHP] PRIMARY KEY CLUSTERED 
(
	[mssv] ASC,
	[ma_hp] ASC,
	[hoc_ky] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.HocKyMoDK', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[HocKyMoDK](
	[hoc_ky] [varchar](8) NOT NULL,
 CONSTRAINT [PK_HocKyMoDK] PRIMARY KEY CLUSTERED 
(
	[hoc_ky] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.HocPhanCTDT', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[HocPhanCTDT](
	[ma_ctdt] [int] NOT NULL,
	[ma_hp] [varchar](20) NOT NULL,
 CONSTRAINT [PK_HocPhanCTDT] PRIMARY KEY CLUSTERED 
(
	[ma_ctdt] ASC,
	[ma_hp] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.KetQuaHT', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[KetQuaHT](
	[hoc_ky] [varchar](8) NOT NULL,
	[mssv] [varchar](50) NOT NULL,
	[gpa] [float] NOT NULL,
	[cpa] [float] NOT NULL,
 CONSTRAINT [PK_GPA] PRIMARY KEY CLUSTERED 
(
	[hoc_ky] ASC,
	[mssv] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.PhanQuyenLopDK', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[PhanQuyenLopDK](
	[ma_lop_dk] [int] NOT NULL,
	[ma_giaovien] [varchar](50) NOT NULL,
 CONSTRAINT [PK_PhanQuyenLopDK] PRIMARY KEY CLUSTERED 
(
	[ma_lop_dk] ASC,
	[ma_giaovien] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.RangBuocHP', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[RangBuocHP](
	[ma_hp] [varchar](20) NOT NULL,
	[ma_hpdk] [varchar](20) NOT NULL,
	[loai_dk] [varchar](50) NULL,
 CONSTRAINT [PK_RangBuocHP] PRIMARY KEY CLUSTERED 
(
	[ma_hp] ASC,
	[ma_hpdk] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.Users', N'U') IS NULL
BEGIN
CREATE TABLE [dbo].[Users](
	[id] [int] IDENTITY(1,1) NOT NULL,
	[user_name] [varchar](50) NOT NULL,
	[pass_word] [varchar](255) NOT NULL,
	[permission] [varchar](2) NOT NULL,
 CONSTRAINT [PK_Users] PRIMARY KEY CLUSTERED 
(
	[user_name] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON) ON [PRIMARY]
) ON [PRIMARY]
END;
GO

IF OBJECT_ID(N'dbo.DF_GPA_gpa') IS NULL
    ALTER TABLE [dbo].[KetQuaHT] ADD  CONSTRAINT [DF_GPA_gpa]  DEFAULT ((0)) FOR [gpa]
GO

IF OBJECT_ID(N'dbo.DF_KetQuaHT_cpa') IS NULL
    ALTER TABLE [dbo].[KetQuaHT] ADD  CONSTRAINT [DF_KetQuaHT_cpa]  DEFAULT ((0)) FOR [cpa]
GO

IF OBJECT_ID(N'dbo.FK_DangKyHP_HocKyMoDK') IS NULL
    ALTER TABLE [dbo].[DangKyHP]  WITH CHECK ADD  CONSTRAINT [FK_DangKyHP_HocKyMoDK] FOREIGN KEY([hoc_ky])
REFERENCES [dbo].[HocKyMoDK] ([hoc_ky])
GO

IF OBJECT_ID(N'dbo.FK_DangKyHP_HocPhan') IS NULL
    ALTER TABLE [dbo].[DangKyHP]  WITH CHECK ADD  CONSTRAINT [FK_DangKyHP_HocPhan] FOREIGN KEY([ma_hp])
REFERENCES [dbo].[HocPhan] ([ma_hp])
GO

IF OBJECT_ID(N'dbo.FK_DangKyHP_SinhVien') IS NULL
    ALTER TABLE [dbo].[DangKyHP]  WITH CHECK ADD  CONSTRAINT [FK_DangKyHP_SinhVien] FOREIGN KEY([mssv])
REFERENCES [dbo].[SinhVien] ([mssv])
GO

IF OBJECT_ID(N'dbo.FK_DangKyLop_LopDK') IS NULL
    ALTER TABLE [dbo].[DangKyLop]  WITH CHECK ADD  CONSTRAINT [FK_DangKyLop_LopDK] FOREIGN KEY([ma_lop_dk])
REFERENCES [dbo].[LopDK] ([ma_lop_dk])
GO

IF OBJECT_ID(N'dbo.FK_DangKyLop_SinhVien') IS NULL
    ALTER TABLE [dbo].[DangKyLop]  WITH CHECK ADD  CONSTRAINT [FK_DangKyLop_SinhVien] FOREIGN KEY([mssv])
REFERENCES [dbo].[SinhVien] ([mssv])
GO

IF OBJECT_ID(N'dbo.FK_HocPhan_KhoaVien') IS NULL
    ALTER TABLE [dbo].[HocPhan]  WITH CHECK ADD  CONSTRAINT [FK_HocPhan_KhoaVien] FOREIGN KEY([ma_khoa])
REFERENCES [dbo].[KhoaVien] ([ma_khoa])
GO

IF OBJECT_ID(N'dbo.FK_HocPhanCTDT_ChuongTrinhDT') IS NULL
    ALTER TABLE [dbo].[HocPhanCTDT]  WITH CHECK ADD  CONSTRAINT [FK_HocPhanCTDT_ChuongTrinhDT] FOREIGN KEY([ma_ctdt])
REFERENCES [dbo].[ChuongTrinhDT] ([ma_ctdt])
GO

IF OBJECT_ID(N'dbo.FK_HocPhanCTDT_HocPhan') IS NULL
    ALTER TABLE [dbo].[HocPhanCTDT]  WITH CHECK ADD  CONSTRAINT [FK_HocPhanCTDT_HocPhan] FOREIGN KEY([ma_hp])
REFERENCES [dbo].[HocPhan] ([ma_hp])
GO

IF OBJECT_ID(N'dbo.FK_GPA_SinhVien') IS NULL
    ALTER TABLE [dbo].[KetQuaHT]  WITH CHECK ADD  CONSTRAINT [FK_GPA_SinhVien] FOREIGN KEY([mssv])
REFERENCES [dbo].[SinhVien] ([mssv])
GO

IF OBJECT_ID(N'dbo.FK_LopDK_HocPhan') IS NULL
    ALTER TABLE [dbo].[LopDK]  WITH CHECK ADD  CONSTRAINT [FK_LopDK_HocPhan] FOREIGN KEY([ma_hp])
REFERENCES [dbo].[HocPhan] ([ma_hp])
GO

IF OBJECT_ID(N'dbo.FK_LopSV_KhoaVien') IS NULL
    ALTER TABLE [dbo].[LopSV]  WITH CHECK ADD  CONSTRAINT [FK_LopSV_KhoaVien] FOREIGN KEY([ma_khoa])
REFERENCES [dbo].[KhoaVien] ([ma_khoa])
GO

IF OBJECT_ID(N'dbo.FK_PhanQuyenLopDK_LopDK') IS NULL
    ALTER TABLE [dbo].[PhanQuyenLopDK]  WITH CHECK ADD  CONSTRAINT [FK_PhanQuyenLopDK_LopDK] FOREIGN KEY([ma_lop_dk])
REFERENCES [dbo].[LopDK] ([ma_lop_dk])
GO

IF OBJECT_ID(N'dbo.FK_PhanQuyenLopDK_Users') IS NULL
    ALTER TABLE [dbo].[PhanQuyenLopDK]  WITH CHECK ADD  CONSTRAINT [FK_PhanQuyenLopDK_Users] FOREIGN KEY([ma_giaovien])
REFERENCES [dbo].[Users] ([user_name])
GO

IF OBJECT_ID(N'dbo.FK_RangBuocHP_HocPhan') IS NULL
    ALTER TABLE [dbo].[RangBuocHP]  WITH CHECK ADD  CONSTRAINT [FK_RangBuocHP_HocPhan] FOREIGN KEY([ma_hp])
REFERENCES [dbo].[HocPhan] ([ma_hp])
GO

IF OBJECT_ID(N'dbo.FK_RangBuocHP_HocPhan1') IS NULL
    ALTER TABLE [dbo].[RangBuocHP]  WITH CHECK ADD  CONSTRAINT [FK_RangBuocHP_HocPhan1] FOREIGN KEY([ma_hpdk])
REFERENCES [dbo].[HocPhan] ([ma_hp])
GO

IF OBJECT_ID(N'dbo.FK_SinhVien_ChuongTrinhDT') IS NULL
    ALTER TABLE [dbo].[SinhVien]  WITH CHECK ADD  CONSTRAINT [FK_SinhVien_ChuongTrinhDT] FOREIGN KEY([ma_ctdt])
REFERENCES [dbo].[ChuongTrinhDT] ([ma_ctdt])
GO

IF OBJECT_ID(N'dbo.FK_SinhVien_LopSV') IS NULL
    ALTER TABLE [dbo].[SinhVien]  WITH CHECK ADD  CONSTRAINT [FK_SinhVien_LopSV] FOREIGN KEY([ma_lop])
REFERENCES [dbo].[LopSV] ([ma_lop])
GO

IF OBJECT_ID(N'dbo.FK_SinhVien_Users') IS NULL
    ALTER TABLE [dbo].[SinhVien]  WITH CHECK ADD  CONSTRAINT [FK_SinhVien_Users] FOREIGN KEY([mssv])
REFERENCES [dbo].[Users] ([user_name])
GO

IF OBJECT_ID(N'dbo.CK_DangKyLop') IS NULL
    ALTER TABLE [dbo].[DangKyLop]  WITH CHECK ADD  CONSTRAINT [CK_DangKyLop] CHECK  (([diem_qt]>=(0) AND [diem_qt]<=(10)))
GO

IF OBJECT_ID(N'dbo.CK_DangKyLop_1') IS NULL
    ALTER TABLE [dbo].[DangKyLop]  WITH CHECK ADD  CONSTRAINT [CK_DangKyLop_1] CHECK  (([diem_ck]>=(0) AND [diem_ck]<=(10)))
GO

IF OBJECT_ID(N'dbo.CK_DangKyLop_2') IS NULL
    ALTER TABLE [dbo].[DangKyLop]  WITH CHECK ADD  CONSTRAINT [CK_DangKyLop_2] CHECK  (([diem_chu]='R' OR [diem_chu]='I' OR [diem_chu]='F' OR [diem_chu]='D' OR [diem_chu]='D+' OR [diem_chu]='C' OR [diem_chu]='C+' OR [diem_chu]='B' OR [diem_chu]='B+' OR [diem_chu]='A' OR [diem_chu]='A+'))
GO

IF OBJECT_ID(N'dbo.CK_RangBuocHP') IS NULL
    ALTER TABLE [dbo].[RangBuocHP]  WITH CHECK ADD  CONSTRAINT [CK_RangBuocHP] CHECK  (([loai_dk]='t' OR [loai_dk]='h' OR [loai_dk]='s'))
GO

IF OBJECT_ID(N'dbo.CK_Users_permission') IS NULL
    ALTER TABLE [dbo].[Users]  WITH CHECK ADD  CONSTRAINT [CK_Users_permission] CHECK  (([permission]='a' OR [permission]='s' OR [permission]='g'))
GO

IF OBJECT_ID(N'dbo.CK_Users_username') IS NULL
    ALTER TABLE [dbo].[Users]  WITH CHECK ADD  CONSTRAINT [CK_Users_username] CHECK  (([permission]='s' AND [user_name] like '[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]' OR [permission]='a' OR [permission]='g'))
GO

IF OBJECT_ID(N'dbo.changePassWord', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE [dbo].[changePassWord]
	@old_pass varchar(255), @new_pass varchar(255), @user_name varchar(50)
AS
BEGIN
	SET NOCOUNT ON;

	DECLARE @retval INT;

	IF (SELECT COUNT(*) FROM Users WHERE Users.user_name = @user_name AND Users.pass_word = @old_pass) > 0
	BEGIN
		UPDATE Users SET pass_word = @new_pass WHERE user_name = @user_name;
		SET @retval = 0;
	END
	ELSE SET @retval = 1;

	SELECT @retval AS RetVal;
END');
GO

IF OBJECT_ID(N'dbo.checkDkhp', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE [dbo].[checkDkhp]
	@maHp varchar(20), @mssv varchar(50)
AS
BEGIN
	SET NOCOUNT ON;
	DECLARE @retVal nvarchar(255);
	SET @retVal = '''';
	
	IF (SELECT COUNT(*)
		FROM(
			(SELECT ma_ctdt FROM SinhVien WHERE @mssv = mssv)t1
			INNER JOIN
			(SELECT ma_ctdt FROM HocPhanCTDT WHERE @maHp = ma_hp)t2
			ON t1.ma_ctdt = t2.ma_ctdt
		)
	) > 0
	BEGIN
		DECLARE @hocTruoc nvarchar(255);
		DECLARE @tienQuyet nvarchar(255);
		DECLARE @songHanh nvarchar(255);

		DECLARE @BangDiemSinhVien table
		(diem_chu varchar(2), ma_hp varchar(20));
	
		INSERT INTO @BangDiemSinhVien(diem_chu, ma_hp) 
		SELECT diem_chu, ma_hp
		FROM dbo.BangdiemSV WHERE mssv=@mssv;

		DECLARE curModuleConstraint CURSOR
		FOR SELECT ma_hpdk, loai_dk FROM dbo.RangBuocHP WHERE ma_hp=@maHp;
		
		DECLARE @maHpDk varchar(20), @loaiDk varchar(50);
		OPEN curModuleConstraint;

		WHILE(0=0)
		BEGIN
			FETCH NEXT FROM curModuleConstraint into @maHpDk, @loaiDk;
			IF(@@FETCH_STATUS <> 0) break;

			IF @loaiDk = ''h''
			BEGIN
				IF((SELECT COUNT(*) FROM @BangDiemSinhVien WHERE ma_hp = @maHpDk) <= 0)
					SET @hocTruoc = CASE WHEN @hocTruoc IS NULL THEN @maHpDk ELSE CONCAT(@hocTruoc, N'', '', @maHpDk) END;
			END
			ElSE IF @loaiDk = ''t''
			BEGIN
				IF((SELECT COUNT(*) FROM @BangDiemSinhVien
				WHERE diem_chu IN (''A'', ''A+'',''B'', ''B+'', ''C'', ''C+'', ''D'', ''D+'') AND ma_hp = @maHpDk) <= 0) 
					SET @tienQuyet = CASE WHEN @tienQuyet IS NULL THEN @maHpDk ELSE CONCAT(@tienQuyet, N'', '', @maHpDk) END;
			END
			ELSE IF @loaiDk = ''s''
			BEGIN
				;
				IF ((SELECT COUNT(*) FROM @BangDiemSinhVien WHERE ma_hp = @maHpDk) <= 0)
				BEGIN
					IF ((SELECT COUNT(*) FROM DangKyHP WHERE ma_hp = @maHpDk) <= 0) 
						SET @songHanh = CASE WHEN @songHanh IS NULL THEN @maHpDk ELSE CONCAT(@songHanh, N'', '', @maHpDk) END;
				END
			END
		END

		CLOSE curModuleConstraint;
		DEALLOCATE curModuleConstraint;

		IF (@tienQuyet <> '''') SET @retVal = CONCAT(@retVal, ''; '', N''thiếu học phần tiên quyết '', @tienQuyet); 
		IF (@hocTruoc <> '''') SET @retVal = CONCAT(@retVal, ''; '', N''thiếu học phần học trước '', @hocTruoc); 
		IF (@songHanh <> '''') SET @retVal = CONCAT(@retVal, ''; '', N''thiếu học phần song hành '', @songHanh); 
	END
	ELSE
	BEGIN
		SET @retVal = CONCAT(@maHp,N'' Không nằm trong chương trình đào tạo.'');
	END

	SELECT @retVal AS retVal;
END');
GO

IF OBJECT_ID(N'dbo.checkLogin', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE [dbo].[checkLogin]
	@user_name varchar(50), @pass_word varchar(255)
AS
BEGIN
	SET NOCOUNT ON;
	DECLARE @retVal INT;
	DECLARE @type VARCHAR(2);

	SELECT @type = Users.permission FROM [dbo].[Users] 
	WHERE Users.user_name = @user_name AND Users.pass_word = @pass_word;

    IF (@@ROWCOUNT > 0)
	BEGIN
		SET @retVal = 
		CASE @type
			WHEN ''a'' THEN 0
			WHEN ''g'' THEN 1
			WHEN ''s'' THEN 2
		END; --Login success
	END
	ELSE
		SET @retVal = -1; --Access denied

	SELECT @retVal AS RetVal;
END');
GO

IF OBJECT_ID(N'dbo.get_countByClass', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE [dbo].[get_countByClass]
	@ten_lop nvarchar(50)
AS
BEGIN
	-- SET NOCOUNT ON added to prevent extra result sets from
	-- interfering with SELECT statements.
	SET NOCOUNT ON;

    -- Insert statements for procedure here
	SELECT COUNT(*) FROM DsLopSV WHERE ten_lop = @ten_lop;
END');
GO

IF OBJECT_ID(N'dbo.get_countByStudentName', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE [dbo].[get_countByStudentName]
	@ho_ten nvarchar(255)
AS
BEGIN
	-- SET NOCOUNT ON added to prevent extra result sets from
	-- interfering with SELECT statements.
	SET NOCOUNT ON;

    -- Insert statements for procedure here
	SELECT COUNT(*) FROM DsLopSV WHERE STUFF(CONCAT(CASE WHEN DsLopSV.ho IS NOT NULL THEN CONCAT(N'' '', DsLopSV.ho) ELSE N'''' END, CASE WHEN DsLopSV.dem IS NOT NULL THEN CONCAT(N'' '', DsLopSV.dem) ELSE N'''' END, CASE WHEN DsLopSV.ten IS NOT NULL THEN CONCAT(N'' '', DsLopSV.ten) ELSE N'''' END), 1, 1, N'''') = @ho_ten;
END');
GO

IF OBJECT_ID(N'dbo.get_diemForTeacherCc', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE [dbo].[get_diemForTeacherCc]
	@classCode int
AS
BEGIN
	-- SET NOCOUNT ON added to prevent extra result sets from
	-- interfering with SELECT statements.
	SET NOCOUNT ON;

    SELECT        dbo.DangKyLop.mssv, dbo.DangKyLop.ma_lop_dk, dbo.DangKyLop.hoc_ky, dbo.DangKyLop.diem_qt, dbo.DangKyLop.diem_ck, dbo.DangKyLop.diem_chu, dbo.HocPhan.ten_hp, dbo.HocPhan.ma_hp, dbo.HocPhan.tinchi
	FROM            dbo.DangKyLop INNER JOIN
							 dbo.LopDK ON dbo.DangKyLop.ma_lop_dk = dbo.LopDK.ma_lop_dk INNER JOIN
							 dbo.HocPhan ON dbo.LopDK.ma_hp = dbo.HocPhan.ma_hp
	WHERE dbo.DangKyLop.ma_lop_dk=@classCode;
END');
GO

IF OBJECT_ID(N'dbo.get_diemForTeacherSc', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE [dbo].[get_diemForTeacherSc]
	@studentCode varchar(50)
AS
BEGIN
	-- SET NOCOUNT ON added to prevent extra result sets from
	-- interfering with SELECT statements.
	SET NOCOUNT ON;

    SELECT        dbo.DangKyLop.mssv, dbo.DangKyLop.ma_lop_dk, dbo.DangKyLop.hoc_ky, dbo.DangKyLop.diem_qt, dbo.DangKyLop.diem_ck, dbo.DangKyLop.diem_chu, dbo.HocPhan.ten_hp, dbo.HocPhan.ma_hp, dbo.HocPhan.tinchi
	FROM            dbo.DangKyLop INNER JOIN
							 dbo.LopDK ON dbo.DangKyLop.ma_lop_dk = dbo.LopDK.ma_lop_dk INNER JOIN
							 dbo.HocPhan ON dbo.LopDK.ma_hp = dbo.HocPhan.ma_hp
	WHERE mssv=@studentCode;
END');
GO

IF OBJECT_ID(N'dbo.getDsTenLop', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE dbo.getDsTenLop AS RETURN;');
GO
ALTER PROCEDURE [dbo].[getDsTenLop]
	@khoa_hoc varchar(255), @ten_khoa nvarchar(255)
AS
BEGIN
	SET NOCOUNT ON;
	SELECT ten_lop 
	FROM LopSV INNER JOIN KhoaVien ON LopSV.ma_khoa = KhoaVien.ma_khoa
	WHERE ten_khoa = @ten_khoa
	AND RIGHT(ma_lop, NULLIF(CHARINDEX('K', REVERSE(ma_lop)), 0) - 1) = @khoa_hoc;
END
GO

IF OBJECT_ID(N'dbo.getKetQuaHocTap', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE dbo.getKetQuaHocTap AS RETURN;');
GO
ALTER PROCEDURE dbo.getKetQuaHocTap @mssv varchar(50)
AS
BEGIN
    SET NOCOUNT ON;

    ;WITH Attempts AS (
        SELECT d.hoc_ky, l.ma_hp, CONVERT(int, h.tinchi) AS credits, d.diem_chu,
               CONVERT(decimal(4, 2), CASE d.diem_chu
                   WHEN 'A+' THEN 4 WHEN 'A' THEN 4 WHEN 'B+' THEN 3.5 WHEN 'B' THEN 3
                   WHEN 'C+' THEN 2.5 WHEN 'C' THEN 2 WHEN 'D+' THEN 1.5 WHEN 'D' THEN 1 WHEN 'F' THEN 0
               END) AS grade_points
        FROM dbo.DangKyLop d
        JOIN dbo.LopDK l ON l.ma_lop_dk = d.ma_lop_dk
        JOIN dbo.HocPhan h ON h.ma_hp = l.ma_hp
        WHERE d.mssv = @mssv
    ), Terms AS (
        SELECT hoc_ky FROM Attempts
        UNION
        SELECT hoc_ky FROM dbo.KetQuaHT WHERE mssv = @mssv
    )
    SELECT t.hoc_ky,
           CONVERT(float, ROUND(COALESCE(termResult.gpa, k.gpa, 0), 2)) AS gpa,
           CONVERT(float, ROUND(COALESCE(cumulative.cpa, k.cpa, 0), 2)) AS cpa,
           COALESCE(termResult.passed, 0) AS tc_qua,
           COALESCE(cumulative.passed, 0) AS tc_tich_luy,
           COALESCE(cumulative.registered, 0) - COALESCE(cumulative.passed, 0) AS tc_no_dk,
           COALESCE(cumulative.registered, 0) AS tc_dk,
           LEFT(COALESCE(pending.codes, ''), 255) AS thieu_diem,
           CASE WHEN COALESCE(cumulative.passed, 0) < 32 THEN N'Năm thứ nhất'
                WHEN cumulative.passed < 64 THEN N'Năm thứ hai'
                WHEN cumulative.passed < 96 THEN N'Năm thứ ba'
                WHEN cumulative.passed < 128 THEN N'Năm thứ tư'
                ELSE N'Năm thứ năm' END AS trinh_do
    FROM Terms t
    LEFT JOIN dbo.KetQuaHT k ON k.mssv = @mssv AND k.hoc_ky = t.hoc_ky
    OUTER APPLY (
        SELECT SUM(grade_points * credits) /
                   NULLIF(SUM(CASE WHEN grade_points IS NOT NULL THEN credits ELSE 0 END), 0) AS gpa,
               SUM(CASE WHEN grade_points > 0 THEN credits ELSE 0 END) AS passed
        FROM Attempts WHERE hoc_ky = t.hoc_ky
    ) termResult
    OUTER APPLY (
        SELECT SUM(best * credits) /
                   NULLIF(SUM(CASE WHEN best IS NOT NULL THEN credits ELSE 0 END), 0) AS cpa,
               SUM(CASE WHEN best > 0 THEN credits ELSE 0 END) AS passed,
               SUM(credits) AS registered
        FROM (
            SELECT ma_hp, MAX(credits) AS credits, MAX(grade_points) AS best
            FROM Attempts WHERE hoc_ky <= t.hoc_ky GROUP BY ma_hp
        ) bestResults
    ) cumulative
    OUTER APPLY (
        SELECT STUFF((
            SELECT DISTINCT '; ' + a.ma_hp FROM Attempts a
            WHERE a.hoc_ky = t.hoc_ky AND (a.diem_chu IS NULL OR a.diem_chu = 'I')
            FOR XML PATH(''), TYPE
        ).value('.', 'varchar(max)'), 1, 2, '') AS codes
    ) pending
    ORDER BY t.hoc_ky;
END;
GO

IF OBJECT_ID(N'dbo.getThongTinSv', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE [dbo].[getThongTinSv] 
	@mssv VARCHAR(50)
AS
BEGIN
	-- SET NOCOUNT ON added to prevent extra result sets from
	-- interfering with SELECT statements.
	SET NOCOUNT ON;

    -- Insert statements for procedure here
	SELECT * FROM [dbo].ThongTinSV WHERE mssv = @mssv;
END');
GO

IF OBJECT_ID(N'dbo.insertAccount', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE [dbo].[insertAccount]
	@userName varchar(50), @passWord varchar(255), @permission varchar(2)
AS
BEGIN
	SET NOCOUNT ON;

	BEGIN TRY 
		INSERT INTO dbo.Users(user_name, pass_word, permission)
		VALUES (@userName, @passWord, @permission);
	END TRY 
	BEGIN CATCH
		SELECT @@ERROR AS errorCode;
	END CATCH

	SELECT @@ERROR AS errorCode;
END');
GO

IF OBJECT_ID(N'dbo.insertGroupStudentAccount', N'P') IS NULL
    EXEC(N'CREATE PROCEDURE [dbo].[insertGroupStudentAccount]
	@startMssv int, @endMssv int
AS
BEGIN
	SET NOCOUNT ON;

	DECLARE @errorCode int;
	DECLARE @passWord varchar(255);

	BEGIN TRAN
	BEGIN TRY
		WHILE @startMssv <= @endMssv
		BEGIN
			SET @passWord = CONVERT(VARCHAR(255), @startMssv);
			SET @passWord = CONVERT(VARCHAR(255), HashBytes(''MD5'', @passWord),2);
			SET @passWord = LOWER(@passWord);
			SET @passWord = CONVERT(VARCHAR(255), HashBytes(''SHA2_256'', @passWord),2);
			SET @passWord = LOWER(@passWord);
		
			INSERT INTO dbo.Users(user_name, pass_word, permission)
			VALUES(CONVERT(varchar(50), @startMssv), @passWord, ''s'');
			SET @startMssv = @startMssv + 1;
		END
	END TRY 
	BEGIN CATCH
		SET @errorCode = @@ERROR;

		IF  @errorCode <> 0
		BEGIN
			SELECT @errorCode AS errorCode;
			ROLLBACK TRAN
			RETURN;
		END

	END CATCH

	SET @errorCode = @@ERROR;
	COMMIT TRAN
	SELECT @errorCode AS errorCode;
END');
GO

IF COL_LENGTH(N'dbo.DangKyLop', N'diem_chuyen_can') IS NULL
BEGIN
    ALTER TABLE dbo.DangKyLop ADD diem_chuyen_can float NULL;
END;
IF COL_LENGTH(N'dbo.DangKyLop', N'diem_kiem_tra') IS NULL
BEGIN
    ALTER TABLE dbo.DangKyLop ADD diem_kiem_tra float NULL;
END;
GO
IF OBJECT_ID(N'dbo.CK_DangKyLop_ChuyenCan', N'C') IS NULL
    ALTER TABLE dbo.DangKyLop ADD CONSTRAINT CK_DangKyLop_ChuyenCan CHECK (diem_chuyen_can BETWEEN 0 AND 10);
IF OBJECT_ID(N'dbo.CK_DangKyLop_KiemTra', N'C') IS NULL
    ALTER TABLE dbo.DangKyLop ADD CONSTRAINT CK_DangKyLop_KiemTra CHECK (diem_kiem_tra BETWEEN 0 AND 10);
GO

-- Tài khoản mẫu cho môi trường kiểm thử cục bộ.
-- Có thể đổi mật khẩu mẫu trước khi chạy lần đầu. Tài khoản đã tồn tại giữ nguyên mật khẩu.
SET XACT_ABORT ON;
BEGIN TRANSACTION;

DECLARE @DemoPassword varchar(100) = 'HubtDemo2026!';
DECLARE @PasswordHash varchar(64) = LOWER(CONVERT(varchar(64),
    HASHBYTES('SHA2_256', LOWER(CONVERT(varchar(32), HASHBYTES('MD5', @DemoPassword), 2))), 2));

INSERT dbo.Users (user_name, pass_word, permission)
SELECT demo.user_name, @PasswordHash, demo.permission
FROM (VALUES ('adminhubt', 'a'), ('gvhubt', 'g'), ('26090001', 's'), ('26090002', 's')) demo(user_name, permission)
WHERE NOT EXISTS (SELECT 1 FROM dbo.Users u WITH (UPDLOCK, HOLDLOCK) WHERE u.user_name = demo.user_name);

INSERT dbo.KhoaVien (ma_khoa, ten_khoa)
SELECT demo.ma_khoa, demo.ten_khoa
FROM (VALUES ('HUBT-CNTT', N'Công nghệ thông tin'), ('HUBT-KT', N'Kế toán')) demo(ma_khoa, ten_khoa)
WHERE NOT EXISTS (SELECT 1 FROM dbo.KhoaVien k WHERE k.ma_khoa = demo.ma_khoa);

IF NOT EXISTS (SELECT 1 FROM dbo.ChuongTrinhDT WHERE ma_ctdt = 260901)
    INSERT dbo.ChuongTrinhDT (ma_ctdt, ten_ctdt) VALUES (260901, N'Chương trình đào tạo mẫu HUBT');

INSERT dbo.LopSV (ma_lop, ten_lop, ma_khoa)
SELECT demo.ma_lop, demo.ten_lop, demo.ma_khoa
FROM (VALUES ('HUBT-IT-K26', N'CNTT 26A', 'HUBT-CNTT'), ('HUBT-KT-K26', N'Kế toán 26A', 'HUBT-KT')) demo(ma_lop, ten_lop, ma_khoa)
WHERE NOT EXISTS (SELECT 1 FROM dbo.LopSV l WHERE l.ma_lop = demo.ma_lop);

INSERT dbo.SinhVien (mssv, ho, dem, ten, ngay_sinh, ma_lop, email, he_hoc, trang_thai, ma_ctdt)
SELECT demo.mssv, demo.ho, demo.dem, demo.ten, CONVERT(date, demo.ngay_sinh, 112), demo.ma_lop,
       demo.email, N'Chính quy', N'Đang học', 260901
FROM (VALUES
    ('26090001', N'Nguyễn', N'Minh', N'Anh', '20070916', 'HUBT-IT-K26', '26090001@example.invalid'),
    ('26090002', N'Trần', N'Gia', N'Linh', '20071020', 'HUBT-KT-K26', '26090002@example.invalid')
) demo(mssv, ho, dem, ten, ngay_sinh, ma_lop, email)
JOIN dbo.Users u ON u.user_name = demo.mssv AND u.permission = 's'
WHERE NOT EXISTS (SELECT 1 FROM dbo.SinhVien s WHERE s.mssv = demo.mssv);

INSERT dbo.HocPhan (ma_hp, ten_hp, thoi_luong, tinchi, tinchi_hocphi, trong_so, ma_khoa)
SELECT demo.ma_hp, demo.ten_hp, '3(3-0-0-6)', 3, 3, 0.6, demo.ma_khoa
FROM (VALUES ('HUBT101', N'Nhập môn lập trình', 'HUBT-CNTT'),
             ('HUBT102', N'Cơ sở dữ liệu', 'HUBT-CNTT'),
             ('HUBT201', N'Nguyên lý kế toán', 'HUBT-KT')) demo(ma_hp, ten_hp, ma_khoa)
WHERE NOT EXISTS (SELECT 1 FROM dbo.HocPhan h WHERE h.ma_hp = demo.ma_hp);

INSERT dbo.HocPhanCTDT (ma_ctdt, ma_hp)
SELECT 260901, h.ma_hp FROM dbo.HocPhan h
WHERE h.ma_hp IN ('HUBT101', 'HUBT102', 'HUBT201')
AND NOT EXISTS (SELECT 1 FROM dbo.HocPhanCTDT p WHERE p.ma_ctdt = 260901 AND p.ma_hp = h.ma_hp);

INSERT dbo.LopDK (ma_hp, sl_dk, sl_toida, loai_lop, trang_thai)
SELECT h.ma_hp, 1, 40, 'HUBT-DEMO', N'Đang mở' FROM dbo.HocPhan h
WHERE h.ma_hp IN ('HUBT101', 'HUBT102', 'HUBT201')
AND NOT EXISTS (SELECT 1 FROM dbo.LopDK l WHERE l.ma_hp = h.ma_hp AND l.loai_lop = 'HUBT-DEMO');

INSERT dbo.PhanQuyenLopDK (ma_lop_dk, ma_giaovien)
SELECT l.ma_lop_dk, u.user_name FROM dbo.LopDK l
JOIN dbo.Users u ON u.user_name = 'gvhubt' AND u.permission = 'g'
WHERE l.loai_lop = 'HUBT-DEMO' AND l.ma_hp IN ('HUBT101', 'HUBT102')
AND NOT EXISTS (SELECT 1 FROM dbo.PhanQuyenLopDK p WHERE p.ma_lop_dk = l.ma_lop_dk AND p.ma_giaovien = u.user_name);

INSERT dbo.DangKyLop (mssv, ma_lop_dk, hoc_ky, diem_qt, diem_ck, diem_chu, diem_chuyen_can, diem_kiem_tra)
SELECT s.mssv, l.ma_lop_dk, '20261', demo.diem_qt, demo.diem_ck, demo.diem_chu, demo.diem_cc, demo.diem_kt
FROM (VALUES ('26090001', 'HUBT101', 8.0, 8.5, 'B+', 9.0, 7.0),
             ('26090001', 'HUBT102', 8.5, 9.0, 'A', 9.5, 7.5),
             ('26090002', 'HUBT201', 7.0, 8.0, 'B', 8.0, 6.0)) demo(mssv, ma_hp, diem_qt, diem_ck, diem_chu, diem_cc, diem_kt)
JOIN dbo.SinhVien s ON s.mssv = demo.mssv
JOIN dbo.LopDK l ON l.ma_hp = demo.ma_hp AND l.loai_lop = 'HUBT-DEMO'
WHERE NOT EXISTS (SELECT 1 FROM dbo.DangKyLop d WHERE d.mssv = s.mssv AND d.ma_lop_dk = l.ma_lop_dk);

INSERT dbo.KetQuaHT (hoc_ky, mssv, gpa, cpa)
SELECT '20261', s.mssv, demo.gpa, demo.gpa
FROM (VALUES ('26090001', 3.75), ('26090002', 3.00)) demo(mssv, gpa)
JOIN dbo.SinhVien s ON s.mssv = demo.mssv
WHERE NOT EXISTS (SELECT 1 FROM dbo.KetQuaHT k WHERE k.hoc_ky = '20261' AND k.mssv = s.mssv);

IF NOT EXISTS (SELECT 1 FROM dbo.HocKyMoDK WHERE hoc_ky = '20262')
    INSERT dbo.HocKyMoDK (hoc_ky) VALUES ('20262');

COMMIT TRANSACTION;

SELECT l.ma_lop_dk AS ma_lop_giang_vien, l.ma_hp
FROM dbo.LopDK l JOIN dbo.PhanQuyenLopDK p ON p.ma_lop_dk = l.ma_lop_dk
WHERE p.ma_giaovien = 'gvhubt' AND l.loai_lop = 'HUBT-DEMO'
ORDER BY l.ma_hp, l.ma_lop_dk;
GO
