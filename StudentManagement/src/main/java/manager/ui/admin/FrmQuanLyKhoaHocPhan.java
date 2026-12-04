package manager.ui.admin;

import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import manager.control.admin.DieuKhienDaoTao;
import manager.ui.FrmTrangChu;
import manager.ui.GiaoDienChung;
import org.hibernate.exception.ConstraintViolationException;

final class FrmQuanLyKhoaHocPhan extends JPanel {
    private static final String[] REQUIREMENT_NAMES = {"Tiên quyết", "Học trước", "Song hành"};
    private static final String[] REQUIREMENT_CODES = {"t", "h", "s"};
    private final DieuKhienDaoTao control = new DieuKhienDaoTao();
    private final boolean courses;
    private final JTextField keyword = new JTextField(21);
    private final JComboBox<String> faculty = new JComboBox<>();
    private final JComboBox<String> programFilter = new JComboBox<>();
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel model;
    private final JTable table;
    private final List<?> faculties;
    private final List<?> programs;
    private List<?> items;

    FrmQuanLyKhoaHocPhan(boolean courses) {
        super(new BorderLayout(0, 10));
        this.courses = courses;
        faculties = courses ? control.findFaculties() : java.util.Collections.emptyList();
        programs = courses ? control.programsForCourse("") : java.util.Collections.emptyList();
        String[] columns = courses
                ? new String[]{"Mã học phần", "Tên học phần", "Khoa", "Thời lượng", "Tín chỉ", "TC học phí", "Trọng số thi (%)"}
                : new String[]{"Mã khoa", "Tên khoa", "Số lớp", "Số sinh viên", "Số học phần"};
        model = readOnly(columns);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(table);
        GiaoDienChung.styleTable(table, scroll);
        table.getColumnModel().getColumn(1).setPreferredWidth(245);

        JPanel controls = new JPanel(new GridLayout(courses ? 3 : 2, 1));
        JPanel filters = bar(new JLabel("Mã hoặc tên"), keyword, FrmTrangChu.button("Tìm", this::reload));
        JPanel programFilters = bar();
        keyword.addActionListener(event -> reload());
        if (courses) {
            faculty.addItem("Tất cả khoa");
            for (Object entry : faculties) {
                faculty.addItem(((Object[]) entry)[1].toString());
            }
            faculty.addActionListener(event -> reload());
            programFilters.add(new JLabel("Khoa"));
            programFilters.add(faculty);
            programFilter.addItem("Tất cả chương trình");
            for (Object entry : programs) {
                Object[] program = (Object[]) entry;
                programFilter.addItem(program[0] + " — " + program[1]);
            }
            programFilter.setPrototypeDisplayValue("Tất cả chương trình đào tạo");
            programFilter.addActionListener(event -> reload());
            programFilters.add(new JLabel("Chương trình"));
            programFilters.add(programFilter);
        }
        JPanel actions = bar(FrmTrangChu.button(courses ? "Thêm học phần" : "Thêm khoa", () -> edit(null)),
                FrmTrangChu.button("Sửa", () -> {
                    Object[] row = selected();
                    if (row != null) {
                        edit(row);
                    }
                }), FrmTrangChu.button("Xóa", this::delete));
        if (courses) {
            actions.add(FrmTrangChu.button("Chương trình đào tạo", this::editPrograms));
            actions.add(FrmTrangChu.button("Điều kiện đăng ký", this::editRequirements));
        }
        controls.add(filters);
        if (courses) {
            controls.add(programFilters);
        }
        controls.add(actions);
        add(controls, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        reload();
    }

    private void reload() {
        try {
            int index = faculty.getSelectedIndex();
            String facultyCode = index > 0 ? ((Object[]) faculties.get(index - 1))[0].toString() : "";
            int selectedProgram = programFilter.getSelectedIndex();
            Integer programCode = selectedProgram > 0 ? (Integer) ((Object[]) programs.get(selectedProgram - 1))[0] : null;
            items = courses ? control.courseDetails(keyword.getText().trim(), facultyCode, programCode)
                    : control.facultyDetails(keyword.getText().trim());
            model.setRowCount(0);
            for (Object item : items) {
                Object[] row = Arrays.copyOf((Object[]) item, model.getColumnCount());
                if (courses) {
                    row[6] = java.math.BigDecimal.valueOf(((Number) row[6]).doubleValue())
                            .movePointRight(2).stripTrailingZeros().toPlainString();
                }
                model.addRow(row);
            }
            message(items.size() + (courses ? " học phần" : " khoa"), false);
        } catch (RuntimeException failure) {
            message("Không tải được danh sách.", true);
        }
    }

    private void edit(Object[] row) {
        boolean editing = row != null;
        JTextField code = input(row, 0);
        JTextField name = input(row, 1);
        code.setEditable(!editing);
        BieuMauKiemTra form = new BieuMauKiemTra();
        BieuMauKiemTra.Field codeField = form.field(courses ? "Mã học phần" : "Mã khoa", code,
                () -> code.getText().trim().matches("[A-Za-z0-9_-]{1,20}")
                        ? null : "Nhập 1–20 ký tự chữ, số, dấu gạch ngang hoặc gạch dưới.");
        form.field(courses ? "Tên học phần" : "Tên khoa", name, () -> BieuMauKiemTra.required(name, 255));
        if (!courses) {
            form.showDialog(this, editing ? "Sửa khoa" : "Thêm khoa", () -> {
                try {
                    control.saveFaculty(editing ? row[0].toString() : code.getText().trim().toUpperCase(Locale.ROOT),
                            name.getText().trim(), editing);
                } catch (ConstraintViolationException failure) {
                    rejectDuplicate(failure, codeField, "Mã khoa đã tồn tại.");
                }
                reload();
            });
            return;
        }

        JComboBox<String> owner = new JComboBox<>();
        owner.addItem("Chọn khoa");
        for (int index = 0; index < faculties.size(); index++) {
            Object[] entry = (Object[]) faculties.get(index);
            owner.addItem(entry[1] + " (" + entry[0] + ")");
            if (editing && entry[0].equals(row[7])) {
                owner.setSelectedIndex(index + 1);
            }
        }
        form.field("Khoa phụ trách", owner, () -> owner.getSelectedIndex() > 0 ? null : "Chọn khoa phụ trách học phần.");
        JTextField duration = input(row, 3);
        JTextField credits = input(row, 4);
        JTextField tuition = input(row, 5);
        JTextField weight = input(null, 0);
        if (editing) {
            weight.setText(java.math.BigDecimal.valueOf(((Number) row[6]).doubleValue())
                    .movePointRight(2).stripTrailingZeros().toPlainString());
        }
        form.field("Thời lượng", duration, () -> {
            String value = duration.getText().trim();
            return value.length() <= 12 && value.matches("[1-9][0-9]*(\\([0-9]+-[0-9]+-[0-9]+-[0-9]+\\))?")
                    ? null : "Nhập số tiết hoặc dạng 3(3-0-0-6), tối đa 12 ký tự.";
        });
        form.field("Số tín chỉ", credits, () -> validCredits(credits));
        form.field("Tín chỉ học phí", tuition, () -> validDecimal(tuition, Double.MAX_VALUE, "Nhập một số không âm."));
        form.field("Trọng số thi cuối kỳ (%)", weight, () -> validDecimal(weight, 100, "Nhập một số từ 0 đến 100."));
        form.showDialog(this, editing ? "Sửa học phần" : "Thêm học phần", () -> {
            try {
                String facultyCode = ((Object[]) faculties.get(owner.getSelectedIndex() - 1))[0].toString();
                control.saveCourse(editing ? row[0].toString() : code.getText().trim().toUpperCase(Locale.ROOT),
                        name.getText().trim(), facultyCode,
                        duration.getText().trim(), Integer.parseInt(credits.getText().trim()),
                        decimal(tuition), decimal(weight) / 100, editing);
            } catch (ConstraintViolationException failure) {
                rejectDuplicate(failure, codeField, "Mã học phần đã tồn tại.");
            }
            reload();
        });
    }

    private void delete() {
        Object[] row = selected();
        if (row == null || JOptionPane.showConfirmDialog(this, "Xóa " + row[0] + " — " + row[1] + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (courses) {
                control.deleteCourse(row[0].toString());
            } else {
                control.deleteFaculty(row[0].toString());
            }
            reload();
            message("Đã xóa " + row[0] + ".", false);
        } catch (ConstraintViolationException failure) {
            message(courses ? "Học phần còn liên kết với lớp, đăng ký, chương trình hoặc điều kiện học."
                    : "Khoa còn lớp hoặc học phần. Hãy chuyển các bản ghi liên quan trước khi xóa.", true);
        } catch (RuntimeException failure) {
            message("Không xóa được bản ghi.", true);
        }
    }

    private void editPrograms() {
        Object[] row = selected();
        if (row == null) {
            return;
        }
        String course = row[0].toString();
        try {
            List<?> programs = control.programsForCourse(course);
            if (programs.isEmpty()) {
                message("Chưa có chương trình đào tạo trong cơ sở dữ liệu.", true);
                return;
            }
            JComboBox<String> option = new JComboBox<>();
            for (Object program : programs) {
                Object[] details = (Object[]) program;
                option.addItem(details[0] + " — " + details[1]
                        + (((Integer) details[2]) == 1 ? " (đã gán)" : ""));
            }
            JCheckBox member = new JCheckBox("Thuộc chương trình được chọn", ((Integer) ((Object[]) programs.get(0))[2]) == 1);
            option.addActionListener(event -> member.setSelected(
                    ((Integer) ((Object[]) programs.get(option.getSelectedIndex()))[2]) == 1));
            BieuMauKiemTra form = new BieuMauKiemTra();
            form.field("Chương trình đào tạo", option, () -> null);
            form.field("Trạng thái", member, () -> null);
            form.showDialog(this, "Chương trình của học phần " + course, () -> {
                Object[] program = (Object[]) programs.get(option.getSelectedIndex());
                boolean alreadyAssigned = ((Integer) program[2]) == 1;
                if (member.isSelected() != alreadyAssigned) {
                    control.changeCourseProgram(course, (Integer) program[0], member.isSelected());
                    message((member.isSelected() ? "Đã gán vào " : "Đã bỏ khỏi ") + program[1] + ".", false);
                }
            });
        } catch (RuntimeException failure) {
            message("Không tải được chương trình đào tạo.", true);
        }
    }

    private void editRequirements() {
        Object[] row = selected();
        if (row == null) {
            return;
        }
        String course = row[0].toString();
        try {
            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Điều kiện đăng ký — " + course,
                    Dialog.ModalityType.APPLICATION_MODAL);
            JComboBox<String> action = new JComboBox<>(REQUIREMENT_NAMES);
            JTextField required = new JTextField(13);
            JLabel note = new JLabel(" ");
            DefaultTableModel requirements = readOnly(new String[]{"Mã học phần", "Tên học phần", "Loại điều kiện"});
            JTable list = new JTable(requirements);
            Runnable refresh = () -> {
                requirements.setRowCount(0);
                for (Object entry : control.courseRequirements(course)) {
                    Object[] details = (Object[]) entry;
                    int index = Arrays.asList(REQUIREMENT_CODES).indexOf(details[2]);
                    requirements.addRow(new Object[]{details[0], details[1], index < 0 ? details[2] : REQUIREMENT_NAMES[index]});
                }
            };
            BieuMauKiemTra input = new BieuMauKiemTra();
            BieuMauKiemTra.Field requiredField = input.field("Mã học phần liên quan", required,
                    () -> required.getText().trim().matches("[A-Za-z0-9_-]{1,20}")
                            ? null : "Nhập mã học phần tối đa 20 ký tự.");
            JPanel tools = bar(input, action, FrmTrangChu.button("Thêm điều kiện", () -> {
                String code = required.getText().trim().toUpperCase(Locale.ROOT);
                try {
                    if (!code.matches("[A-Z0-9_-]{1,20}") || code.equalsIgnoreCase(course)) {
                        requiredField.showError("Nhập mã của một học phần khác.");
                        return;
                    }
                    control.addCourseRequirement(course, code, REQUIREMENT_CODES[action.getSelectedIndex()]);
                    required.setText("");
                    note.setText("Đã thêm điều kiện.");
                    refresh.run();
                } catch (ConstraintViolationException failure) {
                    requiredField.showError("Mã học phần chưa tồn tại hoặc điều kiện đã có.");
                } catch (RuntimeException failure) {
                    note.setText("Không lưu được điều kiện.");
                }
            }), FrmTrangChu.button("Bỏ điều kiện", () -> {
                int index = list.getSelectedRow();
                if (index < 0) {
                    note.setText("Chọn điều kiện trong bảng.");
                    return;
                }
                try {
                    control.deleteCourseRequirement(course, requirements.getValueAt(index, 0).toString());
                    refresh.run();
                    note.setText("Đã bỏ điều kiện.");
                } catch (RuntimeException failure) {
                    note.setText("Không bỏ được điều kiện.");
                }
            }));
            dialog.add(tools, BorderLayout.NORTH);
            JScrollPane scroll = new JScrollPane(list);
            GiaoDienChung.styleTable(list, scroll);
            dialog.add(scroll, BorderLayout.CENTER);
            dialog.add(note, BorderLayout.SOUTH);
            dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            dialog.setSize(870, 385);
            dialog.setLocationRelativeTo(this);
            refresh.run();
            dialog.setVisible(true);
        } catch (RuntimeException failure) {
            message("Không tải được điều kiện đăng ký.", true);
        }
    }

    private Object[] selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            message("Chọn một dòng trong bảng.", true);
            return null;
        }
        return (Object[]) items.get(table.convertRowIndexToModel(row));
    }

    private void message(String text, boolean error) {
        status.setForeground(error ? GiaoDienChung.ERROR : GiaoDienChung.TEXT_SECONDARY);
        status.setText(text);
    }

    private static JTextField input(Object[] row, int column) {
        return new JTextField(row == null || row[column] == null ? "" : row[column].toString(), 25);
    }

    private static void rejectDuplicate(ConstraintViolationException failure, BieuMauKiemTra.Field field, String message) {
        int code = failure.getSQLException().getErrorCode();
        if (code == 2627 || code == 2601) {
            field.reject(message);
        }
        throw failure;
    }

    private static String validCredits(JTextField input) {
        try {
            int credits = Integer.parseInt(input.getText().trim());
            if (credits >= 0 && credits <= 255) {
                return null;
            }
        } catch (NumberFormatException ignored) {
            // Return the field message below.
        }
        return "Nhập số nguyên từ 0 đến 255.";
    }

    private static String validDecimal(JTextField input, double maximum, String error) {
        try {
            double value = decimal(input);
            return Double.isFinite(value) && value >= 0 && value <= maximum ? null : error;
        } catch (NumberFormatException failure) {
            return error;
        }
    }

    private static double decimal(JTextField input) {
        return Double.parseDouble(input.getText().trim().replace(',', '.'));
    }

    private static DefaultTableModel readOnly(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
    }

    private static JPanel bar(Component... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        for (Component component : components) {
            panel.add(component);
        }
        return panel;
    }
}
