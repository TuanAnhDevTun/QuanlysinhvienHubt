package manager.ui.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import manager.control.admin.HubtDirectoryControl;
import manager.ui.AcademicTranscriptPanel;
import manager.ui.UITheme;

final class HubtDirectoryPanel extends JTabbedPane {
    private final HubtDirectoryControl directory = new HubtDirectoryControl();
    private final JTextField keyword = new JTextField(19);
    private final JComboBox<String> facultyFilter = new JComboBox<>();
    private final JTable facultyTable = new JTable();
    private final JTable studentTable = new JTable();
    private List<?> faculties = Collections.emptyList();
    private List<?> students = Collections.emptyList();

    HubtDirectoryPanel() {
        JButton reload = button("Làm mới", this::reload);
        JPanel facultyBar = toolbar(reload, button("Thêm khoa", () -> editFaculty(null)),
                button("Sửa khoa", () -> { Object[] row = selected(facultyTable, faculties); if (row != null) editFaculty(row); }));
        addTab("Khoa", page(facultyBar, facultyTable));

        JButton search = button("Tra cứu", this::search);
        keyword.addActionListener(event -> search());
        JPanel studentBar = new JPanel(new GridLayout(2, 1));
        studentBar.add(toolbar(new JLabel("Mã hoặc họ tên"), keyword, facultyFilter, search));
        studentBar.add(toolbar(button("Thêm sinh viên", () -> editStudent(null)),
                button("Sửa hồ sơ", this::editSelectedStudent),
                button("Kết quả môn học", this::showResults)));
        facultyFilter.addActionListener(event -> {
            if (facultyFilter.getSelectedIndex() >= 0) {
                search();
            }
        });
        addTab("Sinh viên", page(studentBar, studentTable));
        reload();
    }

    private void editSelectedStudent() {
        Object[] row = selected(studentTable, students);
        if (row != null) {
            editStudent(row);
        }
    }

    private void reload() {
        try {
            faculties = directory.findFaculties();
            setRows(facultyTable, new String[]{"Mã khoa", "Tên khoa"}, faculties);
            int previous = facultyFilter.getSelectedIndex();
            String previousCode = previous > 0 ? facultyFilter.getItemAt(previous) : "";
            facultyFilter.removeAllItems();
            facultyFilter.addItem("Tất cả khoa");
            for (Object entry : faculties) {
                Object[] row = (Object[]) entry;
                facultyFilter.addItem(row[0] + " — " + row[1]);
            }
            facultyFilter.setSelectedItem(previousCode);
            search();
        } catch (RuntimeException exception) {
            showError("Không tải được danh sách khoa.");
        }
    }

    private void search() {
        try {
            int index = facultyFilter.getSelectedIndex();
            String code = index > 0 ? ((Object[]) faculties.get(index - 1))[0].toString() : "";
            students = directory.findStudents(keyword.getText().trim(), code);
            setRows(studentTable, new String[]{"Mã sinh viên", "Họ và tên", "Lớp", "Khoa", "Email"}, students);
        } catch (RuntimeException exception) {
            showError("Không tra cứu được sinh viên.");
        }
    }

    private void editFaculty(Object[] row) {
        boolean editing = row != null;
        JTextField code = field(row, 0);
        code.setEditable(!editing);
        JTextField name = field(row, 1);
        JPanel form = form("Mã khoa", code, "Tên khoa", name);
        if (JOptionPane.showConfirmDialog(this, form, "Thông tin khoa",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            directory.saveFaculty(required(code, 20), required(name, 255), editing);
            reload();
        } catch (IllegalArgumentException exception) {
            showError("Nhập mã khoa tối đa 20 ký tự và tên khoa tối đa 255 ký tự.");
        } catch (RuntimeException exception) {
            showError("Không lưu được khoa. Hãy kiểm tra mã khoa đã tồn tại hay chưa.");
        }
    }

    private void editStudent(Object[] row) {
        boolean editing = row != null;
        JTextField code = field(row, 0);
        code.setEditable(!editing);
        JTextField surname = field(row, 5);
        JTextField middleName = field(row, 6);
        JTextField name = field(row, 7);
        JTextField birth = field(row, 8);
        JTextField classCode = field(row, 9);
        JTextField program = field(row, 10);
        JPanel form = form("Mã sinh viên", code, "Họ", surname, "Tên đệm", middleName,
                "Tên", name, "Ngày sinh (YYYY-MM-DD)", birth, "Mã lớp", classCode, "Mã chương trình", program);
        if (JOptionPane.showConfirmDialog(this, form, "Hồ sơ sinh viên",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String studentCode = required(code, 8);
            String middle = middleName.getText().trim();
            if (!studentCode.matches("[0-9]{8}") || middle.length() > 50) {
                throw new IllegalArgumentException();
            }
            directory.saveStudent(studentCode, required(surname, 50), middle, required(name, 50),
                    Date.valueOf(LocalDate.parse(birth.getText().trim())), required(classCode, 20),
                    Integer.parseInt(program.getText().trim()), editing);
            search();
        } catch (IllegalArgumentException | java.time.DateTimeException exception) {
            showError("Kiểm tra lại mã sinh viên 8 chữ số, họ tên, ngày sinh, mã lớp và mã chương trình.");
        } catch (RuntimeException exception) {
            showError("Không lưu được hồ sơ. Kiểm tra mã sinh viên, tài khoản, lớp và chương trình đào tạo.");
        }
    }

    private void showResults() {
        Object[] row = selected(studentTable, students);
        if (row != null) {
            JOptionPane.showMessageDialog(this, new AcademicTranscriptPanel(row[0].toString()),
                    "Kết quả môn học — " + row[0], JOptionPane.PLAIN_MESSAGE);
        }
    }

    private Object[] selected(JTable table, List<?> rows) {
        int index = table.getSelectedRow();
        if (index < 0) {
            showError("Hãy chọn một dòng trong danh sách.");
            return null;
        }
        return (Object[]) rows.get(table.convertRowIndexToModel(index));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Quản lý đào tạo HUBT", JOptionPane.ERROR_MESSAGE);
    }

    private static JTextField field(Object[] row, int column) {
        return new JTextField(row == null || row[column] == null ? "" : row[column].toString(), 21);
    }

    private static String required(JTextField field, int maxLength) {
        String value = field.getText().trim();
        if (value.isEmpty() || value.length() > maxLength) {
            throw new IllegalArgumentException();
        }
        return value;
    }

    private static JPanel form(Object... fields) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        for (int i = 0; i < fields.length; i += 2) {
            panel.add(new JLabel((String) fields[i]));
            panel.add((JTextField) fields[i + 1]);
        }
        return panel;
    }

    private static JButton button(String title, Runnable action) {
        JButton button = new JButton(title);
        UITheme.styleButton(button, UITheme.PRIMARY, UITheme.PRIMARY_HOVER);
        button.addActionListener(event -> action.run());
        return button;
    }

    private static JPanel toolbar(java.awt.Component... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (java.awt.Component component : components) {
            panel.add(component);
        }
        return panel;
    }

    private static JPanel page(JPanel toolbar, JTable table) {
        JPanel page = new JPanel(new BorderLayout());
        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleTable(table, scroll);
        page.add(toolbar, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private static void setRows(JTable table, String[] columns, List<?> rows) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Object row : rows) {
            model.addRow(java.util.Arrays.copyOf((Object[]) row, columns.length));
        }
        table.setModel(model);
    }
}
