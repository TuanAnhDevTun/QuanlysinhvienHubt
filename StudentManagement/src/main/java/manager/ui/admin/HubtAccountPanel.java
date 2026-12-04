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
import manager.control.admin.AccountControl;
import manager.ui.HubtWindow;
import manager.ui.LoginUI;
import manager.ui.UITheme;

final class HubtAccountPanel extends JPanel {
    private final AccountControl control = new AccountControl();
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

    HubtAccountPanel(String administrator) {
        super(new BorderLayout(0, 12));
        this.administrator = administrator;
        JPanel toolbar = new JPanel(new GridLayout(2, 1));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 7));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 7));
        filters.add(new JLabel("Tên đăng nhập"));
        filters.add(keyword);
        keyword.addActionListener(event -> search());
        filters.add(HubtWindow.button("Tìm", this::search));
        actions.add(HubtWindow.button("Tạo tài khoản", this::create));
        actions.add(HubtWindow.button("Tạo theo dải mã", this::createGroup));
        actions.add(HubtWindow.button("Đặt lại mật khẩu", this::reset));
        actions.add(HubtWindow.button("Xóa", this::delete));
        toolbar.add(filters);
        toolbar.add(actions);
        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleTable(table, scroll);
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
            status.setForeground(UITheme.TEXT_SECONDARY);
            status.setText(rows.getRowCount() == 0 ? "Không tìm thấy tài khoản." : rows.getRowCount() + " tài khoản");
        } catch (RuntimeException failure) {
            error("Không tải được danh sách tài khoản.");
        }
    }

    private void create() {
        JTextField username = new JTextField(20);
        JPasswordField password = new JPasswordField(20);
        JComboBox<String> role = new JComboBox<>(new String[]{"Sinh viên", "Giảng viên", "Quản trị viên"});
        if (!confirm("Tạo tài khoản", form("Tên đăng nhập", username, "Vai trò", role, "Mật khẩu ban đầu", password))) {
            return;
        }
        String name = username.getText().trim();
        int selectedRole = role.getSelectedIndex();
        if (selectedRole == 0 ? !name.matches("[0-9]{8}") : !name.matches("[A-Za-z0-9_]{5,25}")) {
            error("Mã sinh viên cần 8 chữ số. Tên giảng viên hoặc quản trị viên cần 5–25 ký tự chữ, số hoặc dấu gạch dưới.");
            return;
        }
        saveNew(Collections.singletonList(name), new String[]{"s", "g", "a"}[selectedRole], password);
    }

    private void createGroup() {
        JTextField first = new JTextField(12);
        JTextField last = new JTextField(12);
        JPasswordField password = new JPasswordField(20);
        if (!confirm("Tạo tài khoản sinh viên theo dải mã",
                form("Mã đầu", first, "Mã cuối", last, "Mật khẩu ban đầu", password))) {
            return;
        }
        String start = first.getText().trim();
        String end = last.getText().trim();
        if (!start.matches("[0-9]{8}") || !end.matches("[0-9]{8}")) {
            error("Nhập mã sinh viên gồm 8 chữ số.");
            return;
        }
        int lower = Integer.parseInt(start);
        int upper = Integer.parseInt(end);
        if (upper < lower || upper - lower >= 200) {
            error("Mã cuối phải từ mã đầu trở lên. Mỗi lượt tạo tối đa 200 tài khoản.");
            return;
        }
        List<String> names = new ArrayList<>();
        for (int code = lower; code <= upper; code++) {
            names.add(String.format(Locale.ROOT, "%08d", code));
        }
        saveNew(names, "s", password);
    }

    private void saveNew(List<String> names, String role, JPasswordField field) {
        String password = new String(field.getPassword());
        if (password.length() < 8) {
            error("Mật khẩu cần ít nhất 8 ký tự.");
            return;
        }
        try {
            control.createAccounts(names, role, LoginUI.passwordHash(password));
            refresh("Đã tạo " + names.size() + " tài khoản.");
        } catch (RuntimeException failure) {
            error("Không tạo được tài khoản. Kiểm tra tên bị trùng và kết nối SQL Server.");
        }
    }

    private void reset() {
        String name = selected();
        if (name == null) {
            return;
        }
        JPasswordField field = new JPasswordField(20);
        if (!confirm("Đặt lại mật khẩu cho " + name, form("Mật khẩu mới", field))) {
            return;
        }
        String password = new String(field.getPassword());
        if (password.length() < 8) {
            error("Mật khẩu cần ít nhất 8 ký tự.");
            return;
        }
        try {
            control.resetPassword(name, LoginUI.passwordHash(password));
            refresh("Đã đặt lại mật khẩu cho " + name + ".");
        } catch (RuntimeException failure) {
            error("Không đặt lại được mật khẩu.");
        }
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
        status.setForeground(UITheme.SUCCESS);
        status.setText(message);
    }

    private void error(String message) {
        status.setForeground(UITheme.ERROR);
        status.setText(message);
    }

    private boolean confirm(String title, Object content) {
        return JOptionPane.showConfirmDialog(this, content, title, JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION;
    }

    private static JPanel form(Object... fields) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        for (int index = 0; index < fields.length; index += 2) {
            form.add(new JLabel((String) fields[index]));
            form.add((JComponent) fields[index + 1]);
        }
        return form;
    }
}
