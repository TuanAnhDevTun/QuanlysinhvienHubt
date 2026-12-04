package manager.ui.admin;

import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import manager.control.admin.DieuKhienDaoTao;
import manager.ui.FrmBangDiem;
import manager.ui.FrmTrangChu;
import manager.ui.GiaoDienChung;
import org.hibernate.exception.ConstraintViolationException;

final class FrmQuanLySinhVien extends JPanel {
    private final DieuKhienDaoTao directory = new DieuKhienDaoTao();
    private final JTextField keyword = new JTextField(19);
    private final JComboBox<String> facultyFilter = new JComboBox<>();
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã sinh viên", "Họ và tên", "Lớp", "Khoa", "Email"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);
    private final List<?> faculties;
    private List<?> students;

    FrmQuanLySinhVien() {
        super(new BorderLayout(0, 10));
        faculties = directory.findFaculties();
        facultyFilter.addItem("Tất cả khoa");
        for (Object entry : faculties) {
            Object[] row = (Object[]) entry;
            facultyFilter.addItem(row[0] + " — " + row[1]);
        }
        JPanel controls = new JPanel(new GridLayout(2, 1));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Mã hoặc họ tên"));
        filters.add(keyword);
        filters.add(facultyFilter);
        filters.add(FrmTrangChu.button("Tra cứu", this::search));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(FrmTrangChu.button("Thêm sinh viên", () -> edit(null)));
        actions.add(FrmTrangChu.button("Sửa hồ sơ", () -> {
            Object[] student = selected();
            if (student != null) {
                edit(student);
            }
        }));
        actions.add(FrmTrangChu.button("Xem bảng điểm", this::showResults));
        controls.add(filters);
        controls.add(actions);
        facultyFilter.addActionListener(event -> search());
        keyword.addActionListener(event -> search());
        JScrollPane scroll = new JScrollPane(table);
        GiaoDienChung.styleTable(table, scroll);
        add(controls, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        search();
    }

    private void search() {
        try {
            int index = facultyFilter.getSelectedIndex();
            String code = index > 0 ? ((Object[]) faculties.get(index - 1))[0].toString() : "";
            students = directory.findStudents(keyword.getText().trim(), code);
            model.setRowCount(0);
            for (Object row : students) {
                model.addRow(Arrays.copyOf((Object[]) row, model.getColumnCount()));
            }
            status.setForeground(GiaoDienChung.TEXT_SECONDARY);
            status.setText(students.size() + " sinh viên");
        } catch (RuntimeException failure) {
            status.setForeground(GiaoDienChung.ERROR);
            status.setText("Không tra cứu được sinh viên.");
        }
    }

    private void edit(Object[] row) {
        boolean editing = row != null;
        JTextField code = input(row, 0);
        code.setEditable(!editing);
        JTextField surname = input(row, 5);
        JTextField middleName = input(row, 6);
        JTextField name = input(row, 7);
        JTextField birth = input(row, 8);
        List<?> classes = directory.findClasses("", "");
        List<?> programs = directory.programsForCourse("");
        JComboBox<String> classCode = options("Chọn lớp", classes, editing ? row[9] : null);
        JComboBox<String> program = options("Chọn chương trình", programs, editing ? row[10] : null);
        BieuMauKiemTra form = new BieuMauKiemTra();
        BieuMauKiemTra.Field studentCode = form.field("Mã sinh viên", code, () -> code.getText().trim().matches("[0-9]{8}")
                ? null : "Nhập đúng 8 chữ số.");
        form.field("Họ", surname, () -> BieuMauKiemTra.required(surname, 50));
        form.field("Tên đệm", middleName, () -> middleName.getText().trim().length() > 50 ? "Nhập tối đa 50 ký tự." : null);
        form.field("Tên", name, () -> BieuMauKiemTra.required(name, 50));
        form.field("Ngày sinh (YYYY-MM-DD)", birth, () -> {
            try {
                return LocalDate.parse(birth.getText().trim()).isAfter(LocalDate.now())
                        ? "Ngày sinh phải là hôm nay hoặc trước đó." : null;
            } catch (DateTimeParseException failure) {
                return "Nhập ngày hợp lệ, ví dụ 2007-09-16.";
            }
        });
        form.field("Mã lớp", classCode, () -> classCode.getSelectedIndex() > 0 ? null : "Chọn lớp của sinh viên.");
        form.field("Chương trình đào tạo", program, () -> program.getSelectedIndex() > 0 ? null : "Chọn chương trình đào tạo.");
        form.showDialog(this, editing ? "Sửa hồ sơ sinh viên" : "Thêm hồ sơ sinh viên", () -> {
            try {
                directory.saveStudent(code.getText().trim(), surname.getText().trim(), middleName.getText().trim(),
                        name.getText().trim(), Date.valueOf(LocalDate.parse(birth.getText().trim())),
                        ((Object[]) classes.get(classCode.getSelectedIndex() - 1))[0].toString(),
                        (Integer) ((Object[]) programs.get(program.getSelectedIndex() - 1))[0], editing);
            } catch (ConstraintViolationException failure) {
                int error = failure.getSQLException().getErrorCode();
                if (error == 2627 || error == 2601) {
                    studentCode.reject("Mã này đã có hồ sơ sinh viên.");
                }
                throw failure;
            } catch (IllegalStateException failure) {
                if (!editing) {
                    studentCode.reject("Tạo tài khoản sinh viên với mã này trước.");
                }
                throw failure;
            }
            search();
        });
    }

    private void showResults() {
        Object[] row = selected();
        if (row != null) {
            JOptionPane.showMessageDialog(this, new FrmBangDiem(row[0].toString()),
                    "Kết quả môn học — " + row[0], JOptionPane.PLAIN_MESSAGE);
        }
    }

    private Object[] selected() {
        int index = table.getSelectedRow();
        if (index < 0) {
            status.setForeground(GiaoDienChung.ERROR);
            status.setText("Chọn một sinh viên trong bảng.");
            return null;
        }
        return (Object[]) students.get(table.convertRowIndexToModel(index));
    }

    private static JComboBox<String> options(String prompt, List<?> entries, Object value) {
        JComboBox<String> result = new JComboBox<>();
        result.addItem(prompt);
        for (int index = 0; index < entries.size(); index++) {
            Object[] entry = (Object[]) entries.get(index);
            result.addItem(entry[0] + " — " + entry[1]);
            if (entry[0].equals(value)) {
                result.setSelectedIndex(index + 1);
            }
        }
        return result;
    }

    private static JTextField input(Object[] row, int column) {
        return new JTextField(row == null || row[column] == null ? "" : row[column].toString(), 24);
    }
}
