package manager.ui.teacher;

import java.awt.EventQueue;
import manager.ui.ChangePassWordPanel;
import manager.ui.HubtWindow;

public class TeacherMenu extends HubtWindow {
    public TeacherMenu(String userName) {
        super(userName, "Giảng viên");
        section("Quản lý điểm", () -> new ManagerTranscript(userName));
        section("Đổi mật khẩu", () -> new ChangePassWordPanel(userName));
    }

    public static void main(String userName) {
        EventQueue.invokeLater(() -> new TeacherMenu(userName).setVisible(true));
    }
}
