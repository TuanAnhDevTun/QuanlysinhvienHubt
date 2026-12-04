package manager.ui.teacher;

import java.awt.*;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import manager.ui.FrmTrangChu;
import manager.ui.GiaoDienChung;

final class FrmChonDuLieu extends JDialog {
    private final DefaultTableModel model;
    private final JTable table;
    private final List<Object[]> visible = new ArrayList<>();
    private Object[] selected;

    private FrmChonDuLieu(Component parent, String title, String hint, String[] columns,
            List<Object[]> options, Predicate<Object[]> related) {
        super(SwingUtilities.getWindowAncestor(parent), title, Dialog.ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        JTextField keyword = new JTextField(23);
        JCheckBox showAll = new JCheckBox("Hiện tất cả lớp");
        JLabel count = new JLabel(" ");
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JLabel label = new JLabel(hint);
        label.setLabelFor(keyword);
        tools.add(label);
        tools.add(keyword);
        if (related != null) {
            showAll.setSelected(options.stream().noneMatch(related));
            tools.add(showAll);
        }
        JScrollPane scroll = new JScrollPane(table);
        GiaoDienChung.styleTable(table, scroll);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        for (int index = 0; index < columns.length; index++) {
            table.getColumnModel().getColumn(index).setPreferredWidth(index == 0 ? 95 : 170);
        }

        JButton select = FrmTrangChu.button("Chọn", this::select);
        JButton close = new JButton("Đóng");
        close.addActionListener(event -> dispose());
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        footer.add(count, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.add(select);
        buttons.add(close);
        footer.add(buttons, BorderLayout.EAST);
        table.getSelectionModel().addListSelectionListener(event -> select.setEnabled(table.getSelectedRow() >= 0));
        Runnable update = () -> {
            String search = normalize(keyword.getText().trim());
            visible.clear();
            model.setRowCount(0);
            for (Object[] option : options) {
                if ((related == null || showAll.isSelected() || related.test(option)) && matches(option, search)) {
                    visible.add(option);
                    model.addRow(option);
                }
            }
            if (model.getRowCount() > 0) {
                table.changeSelection(0, 0, false, false);
            }
            select.setEnabled(model.getRowCount() > 0);
            count.setText(model.getRowCount() == 0
                    ? "Không có mục phù hợp. Thử đổi từ khóa hoặc bỏ lọc."
                    : model.getRowCount() + " kết quả");
        };
        keyword.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { update.run(); }
            @Override public void removeUpdate(DocumentEvent event) { update.run(); }
            @Override public void changedUpdate(DocumentEvent event) { update.run(); }
        });
        showAll.addActionListener(event -> update.run());
        update.run();
        getRootPane().setDefaultButton(select);
        add(tools, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        setSize(810, 430);
        setLocationRelativeTo(parent);
    }

    static Object[] choose(Component parent, String title, String hint, String[] columns,
            List<Object[]> options, Predicate<Object[]> related) {
        FrmChonDuLieu dialog = new FrmChonDuLieu(parent, title, hint, columns, options, related);
        dialog.setVisible(true);
        return dialog.selected;
    }

    private void select() {
        int index = table.getSelectedRow();
        if (index >= 0) {
            selected = visible.get(table.convertRowIndexToModel(index));
            dispose();
        }
    }

    private static boolean matches(Object[] option, String search) {
        if (search.isEmpty()) {
            return true;
        }
        for (Object value : option) {
            if (value != null && normalize(value.toString()).contains(search)) {
                return true;
            }
        }
        return false;
    }

    private static String normalize(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd');
    }
}
