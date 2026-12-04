package manager.ui.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import manager.control.admin.DieuKhienTaiKhoan;
import manager.ui.FrmTrangChu;
import manager.ui.FrmDangNhap;
import manager.ui.GiaoDienChung;

final class FrmQuanLyTaiKhoan extends JPanel {
    private final DieuKhienTaiKhoan control = new DieuKhienTaiKhoan();
    private final JTextField keyword = new JTextField(16);
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel rows = new DefaultTableModel(new String[]{"Tên đăng nhập", "Vai trò"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(rows);
    private final String administrator;

    FrmQuanLyTaiKhoan(String administrator) {
        super(new BorderLayout(0, 12));
        this.administrator = administrator;
        JPanel toolbar = new JPanel(new GridLayout(2, 1));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 7));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 7));
        filters.add(new JLabel("Tên đăng nhập"));
        filters.add(keyword);
        keyword.addActionListener(event -> search());
        filters.add(FrmTrangChu.button("Tìm", this::search));
        actions.add(FrmTrangChu.button("Tạo tài khoản", this::create));
        actions.add(FrmTrangChu.button("Tạo theo dải mã", this::createGroup));
        actions.add(FrmTrangChu.button("Đặt lại mật khẩu", this::reset));
        actions.add(FrmTrangChu.button("Xóa", this::delete));
        toolbar.add(filters);
        toolbar.add(actions);
        JScrollPane scroll = new JScrollPane(table);
        GiaoDienChung.styleTable(table, scroll);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        search();
    }

    private void search() {
        rows.setRowCount(0);
        try {
            for (Object account : control.searchAccounts(keyword.getText().trim())) {
                Object[] row = (Object[]) account;
                String role = "a".equals(row[1]) ? "Quản trị viên" : "g".equals(row[1]) ? "Giảng viên" : "Sinh viên";
                rows.addRow(new Object[]{row[0], role});
            }
            status.setForeground(GiaoDienChung.TEXT_SECONDARY);
            status.setText(rows.getRowCount() == 0 ? "Không tìm thấy tài khoản." : rows.getRowCount() + " tài khoản");
        } catch (RuntimeException failure) {
            error("Không tải được danh sách tài khoản.");
        }
    }

    private void create() {
        JTextField username = new JTextField(20);
        JPasswordField password = new JPasswordField(20);
        JComboBox<String> role = new JComboBox<>(new String[]{"Sinh viên", "Giảng viên", "Quản trị viên"});
        BieuMauKiemTra form = new BieuMauKiemTra();
        form.field("Vai trò", role, () -> null);
        BieuMauKiemTra.Field usernameField = form.field("Tên đăng nhập", username, () -> {
            String name = username.getText().trim();
            if (role.getSelectedIndex() == 0) {
                return name.matches("[0-9]{8}") ? null : "Nhập mã sinh viên gồm 8 chữ số.";
            }
            return name.matches("[A-Za-z0-9_]{5,25}") ? null : "Nhập 5–25 ký tự chữ, số hoặc dấu gạch dưới.";
        });
        form.field("Mật khẩu ban đầu", password, () -> password.getPassword().length < 8 ? "Nhập ít nhất 8 ký tự." : null);
        form.showDialog(this, "Tạo tài khoản", () -> {
            try {
                saveNew(Collections.singletonList(username.getText().trim()),
                        new String[]{"s", "g", "a"}[role.getSelectedIndex()], password);
            } catch (org.hibernate.exception.ConstraintViolationException failure) {
                int code = failure.getSQLException().getErrorCode();
                if (code == 2627 || code == 2601) {
                    usernameField.reject("Tên đăng nhập đã tồn tại.");
                }
                throw failure;
            }
        });
    }

    private void createGroup() {
        JTextField first = new JTextField(12);
        JTextField last = new JTextField(12);
        JPasswordField password = new JPasswordField(20);
        BieuMauKiemTra form = new BieuMauKiemTra();
        form.field("Mã đầu", first, () -> first.getText().trim().matches("[0-9]{8}") ? null : "Nhập đúng 8 chữ số.");
        BieuMauKiemTra.Field endField = form.field("Mã cuối", last, () -> {
            String start = first.getText().trim();
            String end = last.getText().trim();
            if (!end.matches("[0-9]{8}")) {
                return "Nhập đúng 8 chữ số.";
            }
            if (start.matches("[0-9]{8}")) {
                int difference = Integer.parseInt(end) - Integer.parseInt(start);
                if (difference < 0 || difference >= 200) {
                    return "Mã cuối từ mã đầu trở lên, tối đa 200 tài khoản.";
                }
            }
            return null;
        });
        form.field("Mật khẩu ban đầu", password, () -> password.getPassword().length < 8 ? "Nhập ít nhất 8 ký tự." : null);
        form.showDialog(this, "Tạo tài khoản sinh viên theo dải mã", () -> {
            int lower = Integer.parseInt(first.getText().trim());
            int upper = Integer.parseInt(last.getText().trim());
            List<String> names = new ArrayList<>();
            for (int code = lower; code <= upper; code++) {
                names.add(String.format(Locale.ROOT, "%08d", code));
            }
            try {
                saveNew(names, "s", password);
            } catch (org.hibernate.exception.ConstraintViolationException failure) {
                int code = failure.getSQLException().getErrorCode();
                if (code == 2627 || code == 2601) {
                    endField.reject("Khoảng mã có tài khoản trùng. Hãy sửa dải mã.");
                }
                throw failure;
            }
        });
    }

    private void saveNew(List<String> names, String role, JPasswordField field) {
        control.createAccounts(names, role, FrmDangNhap.passwordHash(new String(field.getPassword())));
        refresh("Đã tạo " + names.size() + " tài khoản.");
    }

    private void reset() {
        String name = selected();
        if (name == null) {
            return;
        }
        JPasswordField password = new JPasswordField(20);
        BieuMauKiemTra form = new BieuMauKiemTra();
        form.field("Mật khẩu mới", password, () -> password.getPassword().length < 8 ? "Nhập ít nhất 8 ký tự." : null);
        form.showDialog(this, "Đặt lại mật khẩu cho " + name, () -> {
            control.resetPassword(name, FrmDangNhap.passwordHash(new String(password.getPassword())));
            refresh("Đã đặt lại mật khẩu cho " + name + ".");
        });
    }

    private void delete() {
        String name = selected();
        if (name == null || !confirm("Xóa tài khoản", "Xóa tài khoản " + name + "?")) {
            return;
        }
        try {
            control.deleteAccount(name, administrator);
            refresh("Đã xóa tài khoản " + name + ".");
        } catch (IllegalArgumentException failure) {
            error(failure.getMessage());
        } catch (RuntimeException failure) {
            error("Không xóa được tài khoản. Tài khoản có thể còn liên kết với hồ sơ hoặc lớp học.");
        }
    }

    private String selected() {
        int index = table.getSelectedRow();
        if (index < 0) {
            error("Chọn một tài khoản trong bảng.");
            return null;
        }
        return (String) rows.getValueAt(table.convertRowIndexToModel(index), 0);
    }

    private void refresh(String message) {
        search();
        status.setForeground(GiaoDienChung.SUCCESS);
        status.setText(message);
    }

    private void error(String message) {
        status.setForeground(GiaoDienChung.ERROR);
        status.setText(message);
    }

    private boolean confirm(String title, Object content) {
        return JOptionPane.showConfirmDialog(this, content, title, JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION;
    }

}
