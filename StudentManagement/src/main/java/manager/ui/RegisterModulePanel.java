package manager.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import manager.control.RegisterModuleControl;
import manager.entity.RegisterModuleEntity;

public class RegisterModulePanel extends JPanel implements HubtWindow.UnsavedChanges {
    private final RegisterModuleControl control = new RegisterModuleControl();
    private final JComboBox<String> semester = new JComboBox<>();
    private final JTextField code = new JTextField(13);
    private final JLabel status = new JLabel(" ");
    private final JLabel codeError = new JLabel(" ");
    private final JLabel total = new JLabel();
    private final Map<String, RegisterModuleEntity> draft = new LinkedHashMap<>();
    private final Set<String> saved = new LinkedHashSet<>();
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Mã học phần", "Tên học phần", "Tín chỉ", "Trạng thái"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(rows);
    private final JButton save = HubtWindow.button("Lưu đăng ký", this::save);
    private final JButton add = HubtWindow.button("Thêm", this::addModule);
    private final JButton remove = HubtWindow.button("Bỏ học phần", this::removeModule);
    private final String student;
    private String loadedSemester;
    private boolean restoringSemester;

    public RegisterModulePanel(String student) {
        super(new BorderLayout(0, 12));
        this.student = student;
        for (String term : control.getSemesterList()) {
            semester.addItem(term);
        }
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.add(new JLabel("Học kỳ"));
        toolbar.add(semester);
        toolbar.add(new JLabel("Mã học phần"));
        toolbar.add(code);
        toolbar.add(add);
        toolbar.add(remove);
        toolbar.add(save);
        toolbar.add(HubtWindow.button("Tải lại", () -> load(true)));
        semester.addActionListener(event -> {
            if (!restoringSemester) {
                load(true);
            }
        });
        code.addActionListener(event -> addModule());
        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleTable(table, scroll);
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(status, BorderLayout.CENTER);
        footer.add(total, BorderLayout.EAST);
        JPanel controls = new JPanel(new BorderLayout());
        controls.add(toolbar, BorderLayout.NORTH);
        codeError.setForeground(UITheme.ERROR);
        controls.add(codeError, BorderLayout.SOUTH);
        add(controls, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        load(false);
    }

    private void load(boolean confirmDiscard) {
        String selected = (String) semester.getSelectedItem();
        if (confirmDiscard && !canLeave()) {
            if (!loadedSemester.equals(selected)) {
                restoringSemester = true;
                semester.setSelectedItem(loadedSemester);
                restoringSemester = false;
            }
            return;
        }
        loadedSemester = null;
        saved.clear();
        draft.clear();
        if (selected != null) {
            try {
                for (RegisterModuleEntity module : control.getRegisteredModule(student, selected)) {
                    draft.put(module.getMaHp(), module);
                    saved.add(module.getMaHp());
                }
                loadedSemester = selected;
                message(saved.isEmpty() ? "Chưa đăng ký học phần trong học kỳ này." : "Đã tải danh sách đăng ký.", false);
            } catch (RuntimeException failure) {
                message("Không tải được dữ liệu đăng ký.", true);
            }
        } else {
            message("Hiện chưa có học kỳ mở đăng ký.", false);
        }
        boolean ready = loadedSemester != null;
        save.setEnabled(ready);
        add.setEnabled(ready);
        remove.setEnabled(ready);
        renderRows();
    }

    @Override
    public boolean canLeave() {
        return saved.equals(draft.keySet())
                || JOptionPane.showConfirmDialog(this, "Bỏ thay đổi chưa lưu?", "Đăng ký học phần",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void addModule() {
        if (loadedSemester == null) {
            return;
        }
        String value = code.getText().trim().toUpperCase(Locale.ROOT);
        codeError.setText(" ");
        if (!value.matches("[A-Z0-9_-]{1,20}")) {
            rejectCode("Nhập mã học phần tối đa 20 ký tự.");
            return;
        }
        try {
            RegisterModuleEntity module = control.getModule(value);
            if (module == null) {
                rejectCode("Không tìm thấy mã học phần.");
            } else if (draft.putIfAbsent(module.getMaHp(), module) != null) {
                rejectCode("Học phần đã có trong danh sách.");
            } else {
                renderRows();
                code.setText("");
                message("Đã thêm vào danh sách. Chọn Lưu đăng ký để xác nhận.", false);
            }
        } catch (RuntimeException failure) {
            message("Không tra cứu được học phần.", true);
        }
    }

    private void rejectCode(String message) {
        codeError.setText(message);
        code.requestFocusInWindow();
    }

    private void removeModule() {
        int index = table.getSelectedRow();
        if (index < 0) {
            message("Chọn học phần muốn bỏ.", true);
            return;
        }
        draft.remove(rows.getValueAt(table.convertRowIndexToModel(index), 0));
        renderRows();
        message("Chọn Lưu đăng ký để xác nhận thay đổi.", false);
    }

    private void save() {
        if (loadedSemester == null) {
            return;
        }
        try {
            control.saveRegistration(student, loadedSemester, saved, draft.keySet());
            saved.clear();
            saved.addAll(draft.keySet());
            renderRows();
            message("Đã lưu đăng ký học phần.", false);
        } catch (IllegalArgumentException failure) {
            message(failure.getMessage(), true);
        } catch (RuntimeException failure) {
            message("Không lưu được đăng ký. Danh sách đã lưu trước đó vẫn được giữ.", true);
        }
    }

    private void renderRows() {
        rows.setRowCount(0);
        int credits = 0;
        for (RegisterModuleEntity module : draft.values()) {
            credits += module.getTinChi();
            rows.addRow(new Object[]{module.getMaHp(), module.getTenHp(), module.getTinChi(),
                saved.contains(module.getMaHp()) ? "Đã lưu" : "Chưa lưu"});
        }
        total.setText("Tổng tín chỉ: " + credits);
    }

    private void message(String text, boolean error) {
        status.setForeground(error ? UITheme.ERROR : UITheme.TEXT_SECONDARY);
        status.setText(text);
    }
}
