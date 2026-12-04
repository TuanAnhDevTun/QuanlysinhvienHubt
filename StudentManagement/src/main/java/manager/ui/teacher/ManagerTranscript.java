package manager.ui.teacher;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import manager.control.AcademicTranscriptControl;
import manager.entity.AcademicTranscriptEntity;
import manager.ui.HubtWindow;
import manager.ui.UITheme;
import manager.ui.admin.InlineForm;

public class ManagerTranscript extends JPanel implements HubtWindow.UnsavedChanges {
    private static final String[] GRADES = {"", "A+", "A", "B+", "B", "C+", "C", "D+", "D", "F", "I", "R"};
    private final AcademicTranscriptControl control = new AcademicTranscriptControl();
    private final JComboBox<String> filter = new JComboBox<>(new String[]{"Mã sinh viên", "Mã lớp học phần", "Mã học phần"});
    private final JTextField keyword = new JTextField(18);
    private final JLabel status = new JLabel(" ");
    private final JLabel searchError = new JLabel(" ");
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Học kỳ", "Mã SV", "Lớp HP", "Mã HP", "Tên học phần", "Quá trình", "Thi cuối kỳ",
                "Điểm chữ", "Chuyên cần", "Kiểm tra"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column >= 5;
        }
    };
    private final JTable table = new JTable(rows);
    private final List<AcademicTranscriptEntity> loaded = new ArrayList<>();
    private final JButton save = HubtWindow.button("Lưu điểm", this::save);
    private final String teacher;
    private final boolean administrator;
    private boolean dirty;
    private int invalidRow = -1;
    private int invalidColumn = -1;

    public ManagerTranscript(String teacher) {
        this(teacher, false);
    }

    public ManagerTranscript(String teacher, boolean administrator) {
        super(new BorderLayout(0, 12));
        this.teacher = teacher;
        this.administrator = administrator;
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.add(filter);
        toolbar.add(keyword);
        toolbar.add(HubtWindow.button("Tra cứu", this::search));
        toolbar.add(save);
        if (administrator) {
            toolbar.add(HubtWindow.button("Thêm kết quả", this::addResult));
        }
        filter.addActionListener(event -> searchError.setText(" "));
        keyword.addActionListener(event -> search());
        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleTable(table, scroll);
        UITheme.setReadableColumnWidths(table, 82, 95, 78, 95, 220, 96, 102, 82, 94, 82);
        table.getColumnModel().getColumn(7).setCellEditor(new DefaultCellEditor(new JComboBox<>(GRADES)));
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                boolean invalid = source.convertRowIndexToModel(row) == invalidRow
                        && source.convertColumnIndexToModel(column) == invalidColumn;
                if (invalid) {
                    setBackground(new Color(254, 226, 226));
                    setForeground(UITheme.ERROR);
                } else if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : UITheme.TABLE_ALT_ROW);
                    setForeground(UITheme.TEXT_PRIMARY);
                }
                setToolTipText(invalid ? "Nhập số từ 0 đến 10. Có thể để trống nếu chưa có điểm." : null);
                return this;
            }
        });
        rows.addTableModelListener(event -> {
            if (event.getType() == javax.swing.event.TableModelEvent.UPDATE && event.getColumn() >= 5) {
                dirty = true;
                if (event.getFirstRow() == invalidRow && event.getColumn() == invalidColumn) {
                    try {
                        score(rows.getValueAt(invalidRow, invalidColumn));
                        invalidRow = -1;
                        invalidColumn = -1;
                        status.setText(" ");
                    } catch (IllegalArgumentException failure) {
                        // Keep highlighting the cell until the value is valid.
                    }
                }
            }
        });
        save.setEnabled(false);
        JPanel search = new JPanel(new BorderLayout());
        search.add(toolbar, BorderLayout.NORTH);
        searchError.setForeground(UITheme.ERROR);
        search.add(searchError, BorderLayout.SOUTH);
        add(search, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    private void search() {
        if (!canLeave()) {
            return;
        }
        rows.setRowCount(0);
        loaded.clear();
        invalidRow = -1;
        invalidColumn = -1;
        dirty = false;
        save.setEnabled(false);
        String value = keyword.getText().trim();
        int selectedFilter = filter.getSelectedIndex();
        searchError.setText(" ");
        if (selectedFilter == 0 && !value.matches("[0-9]{8}")) {
            rejectSearch("Mã sinh viên cần đúng 8 chữ số.");
            return;
        }
        if (selectedFilter == 2 && (value.isEmpty() || value.length() > 20)) {
            rejectSearch("Nhập mã học phần tối đa 20 ký tự.");
            return;
        }
        try {
            List<AcademicTranscriptEntity> result = control.findManagedTranscript(
                    selectedFilter, value, teacher, administrator);
            loaded.addAll(result);
            for (AcademicTranscriptEntity row : loaded) {
                rows.addRow(new Object[]{row.getHocKy(), row.getMssv(), row.getMaLopDK(), row.getMaHp(),
                    row.getTenHp(), row.getDiemQt(), row.getDiemCk(), row.getDiemChu(),
                    row.getDiemChuyenCan(), row.getDiemKiemTra()});
            }
            save.setEnabled(!loaded.isEmpty());
            message(loaded.isEmpty() ? "Không có kết quả phù hợp."
                    : loaded.size() + " kết quả. Chỉnh điểm trực tiếp trong bảng.", false);
        } catch (NumberFormatException failure) {
            rejectSearch("Mã lớp học phần phải là số nguyên.");
        } catch (RuntimeException failure) {
            message("Không tải được bảng điểm.", true);
        }
    }

    private void rejectSearch(String text) {
        searchError.setText(text);
        keyword.requestFocusInWindow();
    }

    private void addResult() {
        if (!canLeave()) {
            return;
        }
        JTextField student = new JTextField(18);
        JTextField classCode = new JTextField(18);
        JTextField term = new JTextField(18);
        InlineForm form = new InlineForm();
        InlineForm.Field studentField = form.field("Mã sinh viên", student,
                () -> student.getText().trim().matches("[0-9]{8}") ? null : "Nhập đúng 8 chữ số.");
        InlineForm.Field classField = form.field("Mã lớp học phần", classCode,
                () -> positiveInteger(classCode.getText()) ? null : "Nhập mã lớp bằng số nguyên dương.");
        form.field("Học kỳ", term, () -> term.getText().trim().matches("[0-9]{5,8}")
                ? null : "Nhập mã học kỳ, ví dụ 20261.");
        form.showDialog(this, "Thêm kết quả học phần", () -> {
            String studentCode = student.getText().trim();
            try {
                control.createTranscript(studentCode, Integer.parseInt(classCode.getText().trim()),
                        term.getText().trim(), teacher);
            } catch (IllegalArgumentException failure) {
                switch (failure.getMessage()) {
                    case "student": studentField.reject("Không tìm thấy sinh viên."); break;
                    case "class": classField.reject("Không tìm thấy lớp học phần."); break;
                    case "duplicate": classField.reject("Sinh viên đã có kết quả trong lớp này."); break;
                    default: throw failure;
                }
            }
            dirty = false;
            filter.setSelectedIndex(0);
            keyword.setText(studentCode);
            search();
        });
    }

    private static boolean positiveInteger(String value) {
        try {
            return Integer.parseInt(value.trim()) > 0;
        } catch (NumberFormatException failure) {
            return false;
        }
    }

    private void save() {
        if (table.isEditing() && !table.getCellEditor().stopCellEditing()) {
            return;
        }
        List<AcademicTranscriptEntity> changed = new ArrayList<>();
        try {
            for (int index = 0; index < loaded.size(); index++) {
                AcademicTranscriptEntity initial = loaded.get(index);
                Float progress = scoreAt(index, 5);
                Float exam = scoreAt(index, 6);
                Float attendance = scoreAt(index, 8);
                Float test = scoreAt(index, 9);
                Object letterCell = rows.getValueAt(index, 7);
                String letter = letterCell == null || letterCell.toString().isEmpty() ? null : letterCell.toString();
                if (!java.util.Objects.equals(progress, initial.getDiemQt())
                        || !java.util.Objects.equals(exam, initial.getDiemCk())
                        || !java.util.Objects.equals(attendance, initial.getDiemChuyenCan())
                        || !java.util.Objects.equals(test, initial.getDiemKiemTra())
                        || !java.util.Objects.equals(letter, initial.getDiemChu())) {
                    AcademicTranscriptEntity update = new AcademicTranscriptEntity(initial.getMssv(), initial.getMaLopDK(),
                            initial.getHocKy(), progress, exam, letter, initial.getTenHp(), initial.getMaHp(), initial.getTc());
                    update.setDiemChuyenCan(attendance);
                    update.setDiemKiemTra(test);
                    changed.add(update);
                }
            }
            if (changed.isEmpty()) {
                dirty = false;
                message("Chưa có thay đổi để lưu.", false);
                return;
            }
            control.updateTranscript(changed, teacher, administrator);
            for (AcademicTranscriptEntity row : loaded) {
                for (AcademicTranscriptEntity update : changed) {
                    if (row.getMssv().equals(update.getMssv()) && row.getMaLopDK().equals(update.getMaLopDK())) {
                        row.setDiemQt(update.getDiemQt());
                        row.setDiemCk(update.getDiemCk());
                        row.setDiemChu(update.getDiemChu());
                        row.setDiemChuyenCan(update.getDiemChuyenCan());
                        row.setDiemKiemTra(update.getDiemKiemTra());
                        break;
                    }
                }
            }
            message("Đã lưu " + changed.size() + " kết quả.", false);
            dirty = false;
        } catch (IllegalArgumentException failure) {
            if (invalidRow < 0) {
                message("Không lưu được. Hãy kiểm tra điểm và lớp học phần.", true);
                return;
            }
            message("Sửa ô " + rows.getColumnName(invalidColumn) + " ở dòng " + (invalidRow + 1)
                    + ". Nhập số từ 0 đến 10 hoặc để trống.", true);
        } catch (RuntimeException failure) {
            message("Không lưu được điểm. Hãy kiểm tra phân công và thử lại.", true);
        }
    }

    private Float scoreAt(int row, int column) {
        try {
            return score(rows.getValueAt(row, column));
        } catch (IllegalArgumentException failure) {
            invalidRow = row;
            invalidColumn = column;
            int visibleRow = table.convertRowIndexToView(row);
            int visibleColumn = table.convertColumnIndexToView(column);
            table.changeSelection(visibleRow, visibleColumn, false, false);
            table.scrollRectToVisible(table.getCellRect(visibleRow, visibleColumn, true));
            table.repaint();
            table.requestFocusInWindow();
            throw failure;
        }
    }

    @Override
    public boolean canLeave() {
        if (table.isEditing() && !table.getCellEditor().stopCellEditing()) {
            return false;
        }
        return !dirty || JOptionPane.showConfirmDialog(this, "Bỏ thay đổi điểm chưa lưu?", "Quản lý điểm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private static Float score(Object cell) {
        if (cell == null || cell.toString().trim().isEmpty()) {
            return null;
        }
        float value = Float.parseFloat(cell.toString().trim().replace(',', '.'));
        if (!Float.isFinite(value) || value < 0 || value > 10) {
            throw new IllegalArgumentException();
        }
        return value;
    }

    private void message(String message, boolean error) {
        status.setForeground(error ? UITheme.ERROR : UITheme.TEXT_SECONDARY);
        status.setText(message);
    }
}
