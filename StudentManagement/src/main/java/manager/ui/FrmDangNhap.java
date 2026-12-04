package manager.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import manager.LoaiNguoiDung;
import manager.control.DieuKhienDangNhap;
import manager.ui.admin.FrmQuanTriVien;
import manager.ui.teacher.FrmGiangVien;

public class FrmDangNhap extends JFrame {
    private final JTextField username = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);
    private final JLabel status = new JLabel(" ");
    private final JLabel usernameError = new JLabel(" ");
    private final JLabel passwordError = new JLabel(" ");
    private final JButton submit = FrmTrangChu.button("Đăng nhập", this::login);

    public FrmDangNhap() {
        super("Đăng nhập · Quản lý sinh viên HUBT");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(570, 440));

        JPanel brand = new JPanel(new BorderLayout(0, 4));
        brand.setBackground(GiaoDienChung.SIDEBAR_BG);
        brand.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        JLabel title = new JLabel("HUBT");
        title.setFont(new Font(GiaoDienChung.FONT_FAMILY, Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Hệ thống quản lý sinh viên");
        subtitle.setForeground(GiaoDienChung.TEXT_ON_DARK);
        brand.add(title, BorderLayout.NORTH);
        brand.add(subtitle, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(15, 26, 18, 26));
        GridBagConstraints layout = new GridBagConstraints();
        layout.gridx = 0;
        layout.gridy = 0;
        layout.fill = GridBagConstraints.HORIZONTAL;
        layout.insets = new Insets(4, 0, 5, 0);
        addField(form, layout, "Tên đăng nhập", username, usernameError);
        addField(form, layout, "Mật khẩu", password, passwordError);
        form.add(submit, layout);
        layout.gridy++;
        status.setFont(GiaoDienChung.FONT_BODY);
        form.add(status, layout);

        add(brand, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        getRootPane().setDefaultButton(submit);
        pack();
        setLocationRelativeTo(null);
    }

    private static void addField(JPanel form, GridBagConstraints layout, String name, JTextField field, JLabel error) {
        JLabel label = new JLabel(name);
        label.setLabelFor(field);
        form.add(label, layout);
        layout.gridy++;
        GiaoDienChung.styleField(field);
        form.add(field, layout);
        layout.gridy++;
        error.setForeground(GiaoDienChung.ERROR);
        form.add(error, layout);
        layout.gridy++;
    }

    private void login() {
        String name = username.getText().trim();
        String enteredPassword = new String(password.getPassword());
        usernameError.setText(" ");
        passwordError.setText(" ");
        message(" ", false);
        if (!name.matches("[A-Za-z0-9_]{5,25}")) {
            usernameError.setText("Nhập 5–25 ký tự chữ, số hoặc dấu gạch dưới.");
            username.requestFocusInWindow();
            return;
        }
        if (enteredPassword.isEmpty()) {
            passwordError.setText("Nhập mật khẩu.");
            password.requestFocusInWindow();
            return;
        }

        submit.setEnabled(false);
        username.setEnabled(false);
        password.setEnabled(false);
        message("Đang kiểm tra tài khoản…", false);
        SwingWorker<LoaiNguoiDung, Void> request = new SwingWorker<LoaiNguoiDung, Void>() {
            @Override
            protected LoaiNguoiDung doInBackground() {
                DieuKhienDangNhap control = new DieuKhienDangNhap(FrmDangNhap.this);
                control.setLoginParameter(name, passwordHash(enteredPassword));
                return control.check_login();
            }

            @Override
            protected void done() {
                if (!isDisplayable()) {
                    return;
                }
                try {
                    LoaiNguoiDung role = get();
                    if (role == null) {
                        passwordError.setText("Tên đăng nhập hoặc mật khẩu không đúng.");
                        return;
                    }
                    JFrame workspace;
                    switch (role) {
                        case ADMIN:
                            workspace = new FrmQuanTriVien(name);
                            break;
                        case TEACHER:
                            workspace = new FrmGiangVien(name);
                            break;
                        default:
                            workspace = new FrmSinhVien(name);
                    }
                    workspace.setVisible(true);
                    dispose();
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    message("Đăng nhập bị gián đoạn. Hãy thử lại.", true);
                } catch (ExecutionException failure) {
                    message("Không kết nối được SQL Server. Kiểm tra cấu hình.", true);
                } finally {
                    submit.setEnabled(true);
                    username.setEnabled(true);
                    password.setEnabled(true);
                    password.setText("");
                    password.requestFocusInWindow();
                }
            }
        };
        request.execute();
    }

    private void message(String text, boolean error) {
        status.setForeground(error ? GiaoDienChung.ERROR : GiaoDienChung.TEXT_SECONDARY);
        status.setText(text);
    }

    public static String passwordHash(String password) {
        return getHash(getHash(password, "MD5"), "SHA-256");
    }

    public static String getHash(String data, String algorithm) {
        if (data == null) {
            return null;
        }
        try {
            byte[] digest = MessageDigest.getInstance(algorithm).digest(data.getBytes());
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                hex.append(Character.forDigit((value & 0xff) >>> 4, 16));
                hex.append(Character.forDigit(value & 0xf, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException(failure);
        }
    }

    public static void main(String[] args) {
        GiaoDienChung.applySystemLookAndFeel();
        EventQueue.invokeLater(() -> new FrmDangNhap().setVisible(true));
    }
}
