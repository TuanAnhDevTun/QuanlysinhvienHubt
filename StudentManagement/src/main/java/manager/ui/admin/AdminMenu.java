package manager.ui.admin;

import java.awt.EventQueue;
import manager.ui.ChangePassWordPanel;
import manager.ui.HubtWindow;

public class AdminMenu extends HubtWindow {
    public AdminMenu(String userName) {
        super(userName, "Quản trị viên");
        section("Khoa và sinh viên", HubtDirectoryPanel::new);
        section("Quản lý tài khoản", () -> new HubtAccountPanel(userName));
        section("Danh mục môn học", this::moduleCatalog);
        section("Đổi mật khẩu", () -> new ChangePassWordPanel(userName));
    }

    public static void main(String userName) {
        EventQueue.invokeLater(() -> new AdminMenu(userName).setVisible(true));
    }
}
