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
import manager.control.DieuKhienDangKyHocPhan;
import manager.entity.DangKyHocPhan;

public class FrmDangKyHocPhan extends JPanel implements FrmTrangChu.UnsavedChanges {
    private final DieuKhienDangKyHocPhan control = new DieuKhienDangKyHocPhan();
    private final JComboBox<String> semester = new JComboBox<>();
    private final JTextField code = new JTextField(13);
    private final JLabel status = new JLabel(" ");
    private final JLabel codeError = new JLabel(" ");
    private final JLabel total = new JLabel();
    private final Map<String, DangKyHocPhan> draft = new LinkedHashMap<>();
    private final Map<String, DangKyHocPhan> available = new LinkedHashMap<>();
    private final Set<String> saved = new LinkedHashSet<>();
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Mã học phần", "Tên học phần", "Tín chỉ", "Trạng thái"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(rows);
    private final JButton save = FrmTrangChu.button("Lưu đăng ký", this::save);
    private final JButton add = FrmTrangChu.button("Thêm", this::addModule);
    private final JButton choose = FrmTrangChu.button("Chọn học phần", this::chooseModule);
    private final JButton remove = FrmTrangChu.button("Bỏ học phần", this::removeModule);
    private final String student;
    private String loadedSemester;
    private boolean restoringSemester;

    public FrmDangKyHocPhan(String student) {
        super(new BorderLayout(0, 12));
        this.student = student;
        for (String term : control.getSemesterList()) {
            semester.addItem(term);
        }
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.add(new JLabel("Học kỳ"));
        toolbar.add(semester);
        toolbar.add(remove);
        toolbar.add(save);
        toolbar.add(FrmTrangChu.button("Tải lại", () -> load(true)));
        semester.addActionListener(event -> {
            if (!restoringSemester) {
                load(true);
            }
        });
        code.addActionListener(event -> addModule());
        JScrollPane scroll = new JScrollPane(table);
        GiaoDienChung.styleTable(table, scroll);
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(status, BorderLayout.CENTER);
        footer.add(total, BorderLayout.EAST);
        JPanel controls = new JPanel(new BorderLayout());
        JPanel codeControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        codeControls.add(new JLabel("Mã học phần"));
        codeControls.add(code);
        codeControls.add(add);
        codeControls.add(choose);
        JPanel inputRows = new JPanel(new java.awt.GridLayout(2, 1));
        inputRows.add(toolbar);
        inputRows.add(codeControls);
        controls.add(inputRows, BorderLayout.NORTH);
        codeError.setForeground(GiaoDienChung.ERROR);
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
        available.clear();
        codeError.setText(" ");
        if (selected != null) {
            try {
                for (DangKyHocPhan module : control.getAvailableModules(student)) {
                    available.put(module.getMaHp().toUpperCase(Locale.ROOT), module);
                }
                for (DangKyHocPhan module : control.getRegisteredModule(student, selected)) {
                    draft.put(module.getMaHp(), module);
                    saved.add(module.getMaHp());
                }
                loadedSemester = selected;
                if (available.isEmpty()) {
                    message("Chưa có học phần được gán vào chương trình đào tạo của bạn.", false);
                } else {
                    message("Chọn học phần trong chương trình và bấm Lưu đăng ký.", false);
                }
            } catch (RuntimeException failure) {
                message("Không tải được dữ liệu đăng ký.", true);
            }
        } else {
            message("Hiện chưa có học kỳ mở đăng ký.", false);
        }
        boolean ready = loadedSemester != null;
        save.setEnabled(ready);
        add.setEnabled(ready);
        choose.setEnabled(ready && !available.isEmpty());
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
        DangKyHocPhan module = available.get(value);
        if (module == null) {
            rejectCode("Mã này không có trong chương trình của bạn. Bấm Chọn học phần để xem mã hợp lệ.");
        } else {
            addToDraft(module);
        }
    }

    private void chooseModule() {
        java.util.List<DangKyHocPhan> options = new java.util.ArrayList<>();
        DefaultListModel<String> labels = new DefaultListModel<>();
        for (DangKyHocPhan module : available.values()) {
            if (!draft.containsKey(module.getMaHp())) {
                options.add(module);
                labels.addElement(module.getMaHp() + " — " + module.getTenHp() + " (" + module.getTinChi() + " tín chỉ)");
            }
        }
        if (options.isEmpty()) {
            message("Các học phần trong chương trình đều đã có trong danh sách.", false);
            return;
        }
        JList<String> list = new JList<>(labels);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setSelectedIndex(0);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new java.awt.Dimension(440, Math.min(240, 40 + options.size() * 24)));
        if (JOptionPane.showConfirmDialog(this, scroll, "Học phần thuộc chương trình",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION && list.getSelectedIndex() >= 0) {
            addToDraft(options.get(list.getSelectedIndex()));
        }
    }

    private void addToDraft(DangKyHocPhan module) {
        if (draft.putIfAbsent(module.getMaHp(), module) != null) {
            rejectCode("Học phần đã có trong danh sách.");
            return;
        }
        codeError.setText(" ");
        code.setText("");
        renderRows();
        message("Đã thêm vào danh sách. Chọn Lưu đăng ký để xác nhận.", false);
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
        for (DangKyHocPhan module : draft.values()) {
            credits += module.getTinChi();
            rows.addRow(new Object[]{module.getMaHp(), module.getTenHp(), module.getTinChi(),
                saved.contains(module.getMaHp()) ? "Đã lưu" : "Chưa lưu"});
        }
        total.setText("Tổng tín chỉ: " + credits);
    }

    private void message(String text, boolean error) {
        status.setForeground(error ? GiaoDienChung.ERROR : GiaoDienChung.TEXT_SECONDARY);
        status.setText(text);
    }
}
