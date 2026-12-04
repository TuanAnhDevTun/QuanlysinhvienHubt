package manager.ui.teacher;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import manager.control.AcademicTranscriptControl;
import manager.entity.AcademicTranscriptEntity;
import manager.ui.HubtWindow;
import manager.ui.UITheme;

public class ManagerTranscript extends JPanel implements HubtWindow.UnsavedChanges {
    private static final String[] GRADES = {"", "A+", "A", "B+", "B", "C+", "C", "D+", "D", "F", "I", "R"};
    private final AcademicTranscriptControl control = new AcademicTranscriptControl();
    private final JComboBox<String> filter = new JComboBox<>(new String[]{"Mã sinh viên", "Mã lớp học phần"});
    private final JTextField keyword = new JTextField(18);
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Học kỳ", "Mã SV", "Lớp HP", "Mã HP", "Tên học phần", "Điểm QT", "Điểm thi", "Điểm chữ"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column >= 5;
        }
    };
    private final JTable table = new JTable(rows);
    private final List<AcademicTranscriptEntity> loaded = new ArrayList<>();
    private final JButton save = HubtWindow.button("Lưu điểm", this::save);
    private final String teacher;
    private boolean dirty;

    public ManagerTranscript(String teacher) {
        super(new BorderLayout(0, 12));
        this.teacher = teacher;
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.add(filter);
        toolbar.add(keyword);
        toolbar.add(HubtWindow.button("Tra cứu", this::search));
        toolbar.add(save);
        keyword.addActionListener(event -> search());
        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleTable(table, scroll);
        table.getColumnModel().getColumn(4).setPreferredWidth(240);
        table.getColumnModel().getColumn(7).setCellEditor(new DefaultCellEditor(new JComboBox<>(GRADES)));
        rows.addTableModelListener(event -> {
            if (event.getType() == javax.swing.event.TableModelEvent.UPDATE && event.getColumn() >= 5) {
                dirty = true;
            }
        });
        save.setEnabled(false);
        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    private void search() {
        if (!canLeave()) {
            return;
        }
        rows.setRowCount(0);
        loaded.clear();
        dirty = false;
        save.setEnabled(false);
        String value = keyword.getText().trim();
        try {
            List<AcademicTranscriptEntity> result;
            if (filter.getSelectedIndex() == 0) {
                if (!value.matches("[0-9]{8}")) {
                    message("Mã sinh viên cần 8 chữ số.", true);
                    return;
                }
                result = control.getTranscriptForTeacherSc(value, teacher);
            } else {
                result = control.getTranscriptForTeacherCc(Integer.parseInt(value), teacher);
            }
            loaded.addAll(result);
            for (AcademicTranscriptEntity row : loaded) {
                rows.addRow(new Object[]{row.getHocKy(), row.getMssv(), row.getMaLopDK(), row.getMaHp(),
                    row.getTenHp(), row.getDiemQt(), row.getDiemCk(), row.getDiemChu()});
            }
            save.setEnabled(!loaded.isEmpty());
            message(loaded.isEmpty() ? "Không có kết quả trong lớp được phân công."
                    : loaded.size() + " kết quả. Chỉnh điểm trực tiếp trong bảng.", false);
        } catch (NumberFormatException failure) {
            message("Mã lớp học phần phải là số nguyên.", true);
        } catch (RuntimeException failure) {
            message("Không tải được bảng điểm.", true);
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
                Float progress = score(rows.getValueAt(index, 5));
                Float exam = score(rows.getValueAt(index, 6));
                Object letterCell = rows.getValueAt(index, 7);
                String letter = letterCell == null || letterCell.toString().isEmpty() ? null : letterCell.toString();
                if (!java.util.Objects.equals(progress, initial.getDiemQt())
                        || !java.util.Objects.equals(exam, initial.getDiemCk())
                        || !java.util.Objects.equals(letter, initial.getDiemChu())) {
                    changed.add(new AcademicTranscriptEntity(initial.getMssv(), initial.getMaLopDK(),
                            initial.getHocKy(), progress, exam, letter, initial.getTenHp(), initial.getMaHp(), initial.getTc()));
                }
            }
            if (changed.isEmpty()) {
                dirty = false;
                message("Chưa có thay đổi để lưu.", false);
                return;
            }
            control.updateTranscript(changed, teacher);
            for (AcademicTranscriptEntity row : loaded) {
                for (AcademicTranscriptEntity update : changed) {
                    if (row.getMssv().equals(update.getMssv()) && row.getMaLopDK().equals(update.getMaLopDK())) {
                        row.setDiemQt(update.getDiemQt());
                        row.setDiemCk(update.getDiemCk());
                        row.setDiemChu(update.getDiemChu());
                        break;
                    }
                }
            }
            message("Đã lưu " + changed.size() + " kết quả.", false);
            dirty = false;
        } catch (IllegalArgumentException failure) {
            message("Điểm thành phần phải là số từ 0 đến 10.", true);
        } catch (RuntimeException failure) {
            message("Không lưu được điểm. Hãy kiểm tra phân công và thử lại.", true);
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
