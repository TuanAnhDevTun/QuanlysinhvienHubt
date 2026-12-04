package manager.ui;

import java.awt.EventQueue;

public class FrmSinhVien extends FrmTrangChu {
    public FrmSinhVien(String userName) {
        super(userName, "Sinh viên");
        section("Thông tin cá nhân", () -> {
            FrmThongTinSinhVien information = new FrmThongTinSinhVien(userName);
            information.showInformation();
            return information;
        });
        section("Kết quả môn học", () -> new FrmBangDiem(userName));
        section("Tra cứu sinh viên", FrmTraCuuSinhVien::new);
        section("Đăng ký học phần", () -> new FrmDangKyHocPhan(userName));
        section("Danh mục môn học", this::moduleCatalog);
        section("Đổi mật khẩu", () -> new FrmDoiMatKhau(userName));
    }

    public static void main(String userName) {
        EventQueue.invokeLater(() -> new FrmSinhVien(userName).setVisible(true));
    }
}
