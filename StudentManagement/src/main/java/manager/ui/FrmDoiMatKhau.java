package manager.ui;

import java.awt.*;
import javax.swing.*;
import manager.control.DieuKhienDoiMatKhau;

public class FrmDoiMatKhau extends JPanel {
    private final JPasswordField current = new JPasswordField(24);
    private final JPasswordField replacement = new JPasswordField(24);
    private final JPasswordField confirmation = new JPasswordField(24);
    private final JLabel status = new JLabel(" ");
    private final DieuKhienDoiMatKhau control;

    public FrmDoiMatKhau(String userName) {
        super(new BorderLayout());
        control = new DieuKhienDoiMatKhau(userName);
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        GridBagConstraints layout = new GridBagConstraints();
        layout.insets = new Insets(7, 7, 7, 7);
        layout.anchor = GridBagConstraints.WEST;
        JPasswordField[] fields = {current, replacement, confirmation};
        String[] labels = {"Mật khẩu hiện tại", "Mật khẩu mới", "Nhập lại mật khẩu mới"};
        for (int index = 0; index < fields.length; index++) {
            layout.gridy = index;
            layout.gridx = 0;
            card.add(new JLabel(labels[index]), layout);
            layout.gridx = 1;
            GiaoDienChung.styleField(fields[index]);
            card.add(fields[index], layout);
        }
        layout.gridy = fields.length;
        card.add(FrmTrangChu.button("Lưu mật khẩu", this::save), layout);
        layout.gridy++;
        layout.gridx = 0;
        layout.gridwidth = 2;
        card.add(status, layout);
        confirmation.addActionListener(event -> save());
        add(card, BorderLayout.NORTH);
    }

    private void save() {
        String oldPassword = new String(current.getPassword());
        String newPassword = new String(replacement.getPassword());
        status.setForeground(GiaoDienChung.ERROR);
        if (oldPassword.isEmpty() || newPassword.length() < 8) {
            status.setText("Nhập mật khẩu hiện tại và mật khẩu mới có ít nhất 8 ký tự.");
        } else if (!newPassword.equals(new String(confirmation.getPassword()))) {
            status.setText("Mật khẩu xác nhận không khớp.");
        } else {
            try {
                if (!control.changePassword(FrmDangNhap.passwordHash(oldPassword), FrmDangNhap.passwordHash(newPassword))) {
                    status.setText("Mật khẩu hiện tại không đúng.");
                    return;
                }
                current.setText("");
                replacement.setText("");
                confirmation.setText("");
                status.setForeground(GiaoDienChung.SUCCESS);
                status.setText("Đã đổi mật khẩu.");
            } catch (RuntimeException exception) {
                status.setText("Không đổi được mật khẩu. Hãy kiểm tra kết nối và thử lại.");
            }
        }
    }
}
