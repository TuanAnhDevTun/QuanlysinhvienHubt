package manager.ui.admin;

import java.awt.EventQueue;
import manager.ui.FrmDoiMatKhau;
import manager.ui.FrmTrangChu;
import manager.ui.teacher.FrmQuanLyKetQua;

public class FrmQuanTriVien extends FrmTrangChu {
    public FrmQuanTriVien(String userName) {
        super(userName, "Quản trị viên");
        section("Quản lý khoa", () -> new FrmQuanLyKhoaHocPhan(false));
        section("Quản lý sinh viên", FrmQuanLySinhVien::new);
        section("Quản lý môn học", () -> new FrmQuanLyKhoaHocPhan(true));
        section("Quản lý kết quả", () -> new FrmQuanLyKetQua(userName, true));
        section("Quản lý tài khoản", () -> new FrmQuanLyTaiKhoan(userName));
        section("Đổi mật khẩu", () -> new FrmDoiMatKhau(userName));
    }

    public static void main(String userName) {
        EventQueue.invokeLater(() -> new FrmQuanTriVien(userName).setVisible(true));
    }
}
