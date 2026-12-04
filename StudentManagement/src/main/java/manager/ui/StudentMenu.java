package manager.ui;

import java.awt.EventQueue;

public class StudentMenu extends HubtWindow {
    public StudentMenu(String userName) {
        super(userName, "Sinh viên");
        section("Thông tin cá nhân", () -> {
            InformationPanel information = new InformationPanel(userName);
            information.showInformation();
            return information;
        });
        section("Kết quả môn học", () -> new AcademicTranscriptPanel(userName));
        section("Tra cứu sinh viên", ClassListPanel::new);
        section("Đăng ký học phần", () -> new RegisterModulePanel(userName));
        section("Danh mục môn học", this::moduleCatalog);
        section("Đổi mật khẩu", () -> new ChangePassWordPanel(userName));
    }

    public static void main(String userName) {
        EventQueue.invokeLater(() -> new StudentMenu(userName).setVisible(true));
    }
}
