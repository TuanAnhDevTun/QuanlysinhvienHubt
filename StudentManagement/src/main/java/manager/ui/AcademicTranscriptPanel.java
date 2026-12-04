package manager.ui;

import java.awt.BorderLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import manager.control.AcademicTranscriptControl;
import manager.entity.AcademicTranscriptEntity;
import manager.entity.StudyResultEntity;

public class AcademicTranscriptPanel extends JPanel {
    private final AcademicTranscriptControl control = new AcademicTranscriptControl();
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel grades = readOnly("Học kỳ", "Mã HP", "Tên học phần",
            "Tín chỉ", "Lớp HP", "Quá trình", "Thi cuối kỳ", "Điểm chữ", "Chuyên cần", "Kiểm tra");
    private final DefaultTableModel totals = readOnly("Học kỳ", "GPA", "CPA", "Tín chỉ qua",
            "Tích lũy", "Tín chỉ nợ", "Đã đăng ký", "Trình độ", "Thiếu điểm");
    private final String student;

    public AcademicTranscriptPanel(String student) {
        super(new BorderLayout(0, 12));
        this.student = student;
        JTabbedPane views = new JTabbedPane();
        views.addTab("Bảng điểm môn học", scroll(grades, 82, 98, 210, 72, 78, 96, 102, 82, 94, 82));
        views.addTab("Tổng hợp học kỳ", scroll(totals, 82, 70, 70, 105, 86, 96, 115, 118, 170));
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.add(new JLabel("Mã sinh viên: " + student), BorderLayout.WEST);
        toolbar.add(HubtWindow.button("Làm mới", this::load), BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);
        add(views, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setPreferredSize(new java.awt.Dimension(860, 460));
        load();
    }

    private void load() {
        grades.setRowCount(0);
        totals.setRowCount(0);
        try {
            for (AcademicTranscriptEntity entry : control.getTranscriptByStudentCode(student)) {
                grades.addRow(new Object[]{entry.getHocKy(), entry.getMaHp(), entry.getTenHp(), entry.getTc(),
                    entry.getMaLopDK(), entry.getDiemQt(), entry.getDiemCk(), entry.getDiemChu(),
                    entry.getDiemChuyenCan(), entry.getDiemKiemTra()});
            }
            for (StudyResultEntity entry : control.getStudyResult(student)) {
                totals.addRow(new Object[]{entry.getHocKy(), entry.getGpa(), entry.getCpa(), entry.getTcQua(),
                    entry.getTcTichLuy(), entry.getTcNoDk(), entry.getTcDk(), entry.getTrinhDo(), entry.getThieuDiem()});
            }
            status.setForeground(UITheme.TEXT_SECONDARY);
            status.setText(grades.getRowCount() == 0 && totals.getRowCount() == 0
                    ? "Chưa có kết quả học tập." : " ");
        } catch (RuntimeException failure) {
            status.setForeground(UITheme.ERROR);
            status.setText("Không tải được đầy đủ kết quả. Hãy thử lại.");
        }
    }

    private static JScrollPane scroll(DefaultTableModel model, int... widths) {
        JTable table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleTable(table, scroll);
        UITheme.setReadableColumnWidths(table, widths);
        return scroll;
    }

    private static DefaultTableModel readOnly(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
