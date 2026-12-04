package manager.ui.teacher;

import java.awt.EventQueue;
import manager.ui.FrmDoiMatKhau;
import manager.ui.FrmTrangChu;

public class FrmGiangVien extends FrmTrangChu {
    public FrmGiangVien(String userName) {
        super(userName, "Giảng viên");
        section("Quản lý điểm", () -> new FrmQuanLyKetQua(userName));
        section("Đổi mật khẩu", () -> new FrmDoiMatKhau(userName));
    }

    public static void main(String userName) {
        EventQueue.invokeLater(() -> new FrmGiangVien(userName).setVisible(true));
    }
}
