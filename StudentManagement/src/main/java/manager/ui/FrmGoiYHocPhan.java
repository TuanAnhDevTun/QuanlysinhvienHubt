package manager.ui;

import java.awt.*;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import manager.control.DieuKhienDangKyHocPhan.GoiYHocPhan;
import manager.entity.DangKyHocPhan;

final class FrmGoiYHocPhan extends JDialog {
    private final JTextField search = new JTextField(24);
    private final JComboBox<String> filter = new JComboBox<>(
            new String[]{"Tất cả", "Đề xuất", "Còn điều kiện", "Đã đạt hoặc đã chọn"});
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Mã học phần", "Tên học phần", "Tín chỉ", "Trạng thái", "Điều kiện còn thiếu"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(rows);
    private final JButton add = FrmTrangChu.button("Thêm vào đăng ký", this::addCourse);
    private final List<GoiYHocPhan> all;
    private final List<GoiYHocPhan> visible = new ArrayList<>();
    private final Collection<String> draft;
    private final Consumer<DangKyHocPhan> onAdd;

    FrmGoiYHocPhan(Component parent, String program, String semester, List<GoiYHocPhan> suggestions,
            Collection<String> draft, Consumer<DangKyHocPhan> onAdd) {
        super(SwingUtilities.getWindowAncestor(parent), "Gợi ý học phần", Dialog.ModalityType.APPLICATION_MODAL);
        this.all = new ArrayList<>(suggestions);
        this.draft = draft;
        this.onAdd = onAdd;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JLabel programLabel = new JLabel("Chương trình: " + program + "  |  Học kỳ: " + semester);
        programLabel.setBorder(BorderFactory.createEmptyBorder(9, 10, 0, 10));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JLabel searchLabel = new JLabel("Mã hoặc tên học phần");
        searchLabel.setLabelFor(search);
        filters.add(searchLabel);
        filters.add(search);
        filters.add(filter);
        JPanel top = new JPanel(new BorderLayout());
        top.add(programLabel, BorderLayout.NORTH);
        top.add(filters, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(table);
        GiaoDienChung.styleTable(table, scroll);
        GiaoDienChung.setReadableColumnWidths(table, 112, 232, 68, 125, 305);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> updateSelection());
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { refresh(); }
            @Override public void removeUpdate(DocumentEvent event) { refresh(); }
            @Override public void changedUpdate(DocumentEvent event) { refresh(); }
        });
        filter.addActionListener(event -> refresh());

        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        footer.add(status, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttons.add(add);
        JButton close = new JButton("Đóng");
        close.addActionListener(event -> dispose());
        buttons.add(close);
        footer.add(buttons, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        setSize(920, 435);
        setLocationRelativeTo(parent);
        refresh();
    }

    private void refresh() {
        String value = normalize(search.getText().trim());
        int group = filter.getSelectedIndex();
        all.sort(Comparator.comparingInt(this::category).thenComparing(entry -> entry.hocPhan.getMaHp()));
        visible.clear();
        rows.setRowCount(0);
        for (GoiYHocPhan entry : all) {
            int category = category(entry);
            if (!passesFilter(group, category)
                    || !(normalize(entry.hocPhan.getMaHp()).contains(value)
                    || normalize(entry.hocPhan.getTenHp()).contains(value))) {
                continue;
            }
            visible.add(entry);
            rows.addRow(new Object[]{entry.hocPhan.getMaHp(), entry.hocPhan.getTenHp(), entry.hocPhan.getTinChi(),
                state(category), entry.dieuKienConThieu(draft)});
        }
        if (rows.getRowCount() > 0) {
            table.changeSelection(0, 0, false, false);
        }
        updateSelection();
    }

    private static boolean passesFilter(int group, int category) {
        switch (group) {
            case 1: return category == 0;
            case 2: return category == 1 || category == 2;
            case 3: return category == 3 || category == 4;
            default: return true;
        }
    }

    private int category(GoiYHocPhan entry) {
        if (draft.contains(entry.hocPhan.getMaHp())) {
            return 4;
        }
        if (entry.daDat) {
            return 3;
        }
        if (!entry.coTheThem()) {
            return 2;
        }
        return entry.dieuKienConThieu(draft).isEmpty() ? 0 : 1;
    }

    private static String state(int category) {
        switch (category) {
            case 1: return "Cần môn song hành";
            case 2: return "Thiếu điều kiện";
            case 3: return "Đã đạt";
            case 4: return "Đã chọn";
            default: return "Đề xuất";
        }
    }

    private GoiYHocPhan selected() {
        int index = table.getSelectedRow();
        return index >= 0 && index < visible.size() ? visible.get(table.convertRowIndexToModel(index)) : null;
    }

    private void updateSelection() {
        GoiYHocPhan entry = selected();
        add.setEnabled(entry != null && entry.coTheThem() && !draft.contains(entry.hocPhan.getMaHp()));
        if (entry == null) {
            status.setText("Không tìm thấy học phần phù hợp.");
        } else {
            String condition = entry.dieuKienConThieu(draft);
            status.setText(condition.isEmpty() ? "Chọn học phần để thêm vào danh sách đăng ký." : condition);
            status.setToolTipText(condition.isEmpty() ? null : condition);
        }
    }

    private void addCourse() {
        GoiYHocPhan entry = selected();
        if (entry != null && add.isEnabled()) {
            onAdd.accept(entry.hocPhan);
            refresh();
            status.setText("Đã thêm " + entry.hocPhan.getMaHp() + ". Bấm Lưu đăng ký ở màn hình chính.");
        }
    }

    private static String normalize(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd');
    }
}
