package manager.ui;

import java.awt.Point;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.StringJoiner;
import javax.swing.*;

final class SaoChepBang {
    private SaoChepBang() {
    }

    static void caiDat(JTable table) {
        if (Boolean.TRUE.equals(table.getClientProperty(SaoChepBang.class))) {
            return;
        }
        table.putClientProperty(SaoChepBang.class, true);
        table.setCellSelectionEnabled(true);
        table.setToolTipText("Nhấp phải để sao chép. Nhấp đúp vào ô chỉ đọc để sao chép nhanh.");
        table.getAccessibleContext().setAccessibleDescription("Chọn ô rồi dùng Ctrl+C hoặc nhấp phải để sao chép.");

        JPopupMenu menu = new JPopupMenu();
        JMenuItem copyCell = new JMenuItem("Sao chép ô");
        JMenuItem copyRow = new JMenuItem("Sao chép dòng");
        JMenuItem copyTable = new JMenuItem("Sao chép bảng đang xem");
        menu.add(copyCell);
        menu.add(copyRow);
        menu.add(copyTable);
        copyCell.addActionListener(event -> saoChepO(table));
        copyRow.addActionListener(event -> saoChepDong(table));
        copyTable.addActionListener(event -> saoChepBang(table));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                showMenu(event);
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                showMenu(event);
            }

            @Override
            public void mouseClicked(MouseEvent event) {
                int row = table.rowAtPoint(event.getPoint());
                int column = table.columnAtPoint(event.getPoint());
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 2
                        && row >= 0 && column >= 0 && !table.isCellEditable(row, column)) {
                    datVaoClipboard(giaTri(table, row, column));
                }
            }

            private void showMenu(MouseEvent event) {
                if (!event.isPopupTrigger()) {
                    return;
                }
                int row = table.rowAtPoint(event.getPoint());
                int column = table.columnAtPoint(event.getPoint());
                if (row >= 0 && column >= 0) {
                    table.changeSelection(row, column, false, false);
                    menu.show(table, event.getX(), event.getY());
                }
            }
        });

        int menuKey = Toolkit.getDefaultToolkit().getMenuShortcutKeyMask();
        table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_C, menuKey), "saoChepDuLieu");
        table.getActionMap().put("saoChepDuLieu", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { saoChepO(table); }
        });
        table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke("shift F10"), "moMenuSaoChep");
        table.getActionMap().put("moMenuSaoChep", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                if (table.getSelectedRow() >= 0 && table.getSelectedColumn() >= 0) {
                    Point point = table.getCellRect(table.getSelectedRow(), table.getSelectedColumn(), true).getLocation();
                    menu.show(table, point.x, point.y);
                }
            }
        });
    }

    private static void saoChepO(JTable table) {
        int row = table.getSelectedRow();
        int column = table.getSelectedColumn();
        if (row >= 0 && column >= 0) {
            datVaoClipboard(giaTri(table, row, column));
        }
    }

    private static void saoChepDong(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        datVaoClipboard(dongVanBan(table, row));
    }

    private static void saoChepBang(JTable table) {
        StringJoiner result = new StringJoiner("\n");
        result.add(dongVanBan(table, -1));
        for (int row = 0; row < table.getRowCount(); row++) {
            result.add(dongVanBan(table, row));
        }
        datVaoClipboard(result.toString());
    }

    private static String dongVanBan(JTable table, int row) {
        StringJoiner values = new StringJoiner("\t");
        for (int column = 0; column < table.getColumnCount(); column++) {
            String value = row < 0 ? table.getColumnName(column) : giaTri(table, row, column);
            if (value.indexOf('\t') >= 0 || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0 || value.indexOf('"') >= 0) {
                value = "\"" + value.replace("\"", "\"\"") + "\"";
            }
            values.add(value);
        }
        return values.toString();
    }

    private static String giaTri(JTable table, int row, int column) {
        Object value = table.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private static void datVaoClipboard(String text) {
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        } catch (IllegalStateException failure) {
            Toolkit.getDefaultToolkit().beep();
        }
    }
}
