package manager.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Collections;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import manager.control.admin.DieuKhienDaoTao;
import manager.control.DieuKhienDanhSachLop;

public class FrmTraCuuSinhVien extends JPanel {
    private final DieuKhienDaoTao directory = new DieuKhienDaoTao();
    private final JTextField keyword = new JTextField(22);
    private final JComboBox<String> faculties = new JComboBox<>();
    private final JComboBox<String> cohorts = new JComboBox<>();
    private final JComboBox<String> classes = new JComboBox<>();
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Mã sinh viên", "Họ và tên", "Lớp", "Khoa"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JLabel status = new JLabel();
    private final List<?> facultyOptions;
    private List<?> classOptions = Collections.emptyList();
    private boolean loadingClasses;

    public FrmTraCuuSinhVien() {
        super(new BorderLayout(0, 12));
        facultyOptions = directory.findFaculties();
        faculties.addItem("Tất cả khoa");
        for (Object entry : facultyOptions) {
            faculties.addItem((String) ((Object[]) entry)[1]);
        }
        cohorts.addItem("Tất cả khóa");
        List<String> terms = new DieuKhienDanhSachLop().getTermList();
        if (terms != null) {
            for (String term : terms) {
                cohorts.addItem(term);
            }
        }
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        filters.add(new JLabel("Mã hoặc họ tên"));
        filters.add(keyword);
        filters.add(FrmTrangChu.button("Tra cứu", this::search));
        keyword.addActionListener(event -> search());
        JPanel selectors = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        selectors.add(faculties);
        selectors.add(cohorts);
        selectors.add(classes);
        faculties.addActionListener(event -> loadClasses());
        cohorts.addActionListener(event -> loadClasses());
        classes.addActionListener(event -> {
            if (!loadingClasses) {
                search();
            }
        });
        JPanel toolbar = new JPanel(new GridLayout(2, 1));
        toolbar.add(filters);
        toolbar.add(selectors);
        JTable table = new JTable(rows);
        JScrollPane scroll = new JScrollPane(table);
        GiaoDienChung.styleTable(table, scroll);
        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        loadClasses();
    }

    private void loadClasses() {
        loadingClasses = true;
        try {
            classOptions = directory.findClasses(optionCode(faculties, facultyOptions), cohort());
            DefaultComboBoxModel<String> choices = new DefaultComboBoxModel<>();
            choices.addElement("Tất cả lớp");
            for (Object entry : classOptions) {
                choices.addElement((String) ((Object[]) entry)[1]);
            }
            classes.setModel(choices);
        } catch (RuntimeException failure) {
            rows.setRowCount(0);
            status.setText("Không tải được danh sách lớp.");
            return;
        } finally {
            loadingClasses = false;
        }
        search();
    }

    private void search() {
        rows.setRowCount(0);
        try {
            for (Object student : directory.findStudents(keyword.getText().trim(),
                    optionCode(faculties, facultyOptions), cohort(), optionCode(classes, classOptions))) {
                rows.addRow(java.util.Arrays.copyOf((Object[]) student, rows.getColumnCount()));
            }
            status.setText(rows.getRowCount() == 0 ? "Không tìm thấy sinh viên." : rows.getRowCount() + " sinh viên");
        } catch (RuntimeException exception) {
            status.setText("Không tra cứu được. Hãy thử lại.");
        }
    }

    private String cohort() {
        return cohorts.getSelectedIndex() > 0 ? (String) cohorts.getSelectedItem() : "";
    }

    private static String optionCode(JComboBox<String> selector, List<?> entries) {
        int index = selector.getSelectedIndex();
        return index > 0 ? (String) ((Object[]) entries.get(index - 1))[0] : "";
    }
}
