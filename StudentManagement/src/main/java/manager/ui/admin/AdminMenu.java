package manager.ui.admin;

import java.awt.EventQueue;
import manager.ui.ChangePassWordPanel;
import manager.ui.HubtWindow;
import manager.ui.teacher.ManagerTranscript;

public class AdminMenu extends HubtWindow {
    public AdminMenu(String userName) {
        super(userName, "Quản trị viên");
        section("Quản lý khoa", () -> new AcademicCatalogPanel(false));
        section("Quản lý sinh viên", HubtDirectoryPanel::new);
        section("Quản lý môn học", () -> new AcademicCatalogPanel(true));
        section("Quản lý kết quả", () -> new ManagerTranscript(userName, true));
        section("Quản lý tài khoản", () -> new HubtAccountPanel(userName));
        section("Đổi mật khẩu", () -> new ChangePassWordPanel(userName));
    }

    public static void main(String userName) {
        EventQueue.invokeLater(() -> new AdminMenu(userName).setVisible(true));
    }
}
