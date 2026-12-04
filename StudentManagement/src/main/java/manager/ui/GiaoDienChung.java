package manager.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Shared visual theme and styling helpers for the Student Management UI.
 */
public final class GiaoDienChung {

    public static final Color SIDEBAR_BG = new Color(30, 41, 59);       // Slate 800
    public static final Color SIDEBAR_ITEM = new Color(38, 52, 73);     // Slate 750
    public static final Color SIDEBAR_HOVER = new Color(51, 65, 85);    // Slate 700
    public static final Color SIDEBAR_ACTIVE = new Color(79, 70, 229);  // Indigo 600
    public static final Color SUBMENU_BG = new Color(49, 46, 129);      // Indigo 900
    public static final Color SUBMENU_HOVER = new Color(67, 56, 202);   // Indigo 700

    public static final Color PRIMARY = new Color(79, 70, 229);         // Indigo 600
    public static final Color PRIMARY_HOVER = new Color(67, 56, 202);   // Indigo 700
    public static final Color DANGER = new Color(220, 38, 38);          // Red 600
    public static final Color DANGER_HOVER = new Color(185, 28, 28);    // Red 700
    public static final Color NEUTRAL_BTN = new Color(71, 85, 105);     // Slate 600
    public static final Color NEUTRAL_BTN_HOVER = new Color(51, 65, 85);// Slate 700

    public static final Color PAGE_BG = new Color(248, 250, 252);       // Slate 50
    public static final Color CARD_BG = Color.WHITE;
    public static final Color TABLE_HEADER_BG = new Color(49, 46, 129); // Indigo 900
    public static final Color TABLE_ALT_ROW = new Color(248, 250, 252); // Slate 50
    public static final Color TABLE_SEL_BG = new Color(224, 231, 255);  // Indigo 100
    public static final Color TABLE_SEL_FG = new Color(30, 27, 75);     // Indigo 950
    public static final Color GRID_LINE = new Color(226, 232, 240);     // Slate 200
    public static final Color BORDER_COLOR = new Color(203, 213, 225);  // Slate 300

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);     // Slate 900
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);  // Slate 600
    public static final Color TEXT_ON_DARK = new Color(226, 232, 240);  // Slate 200
    public static final Color SUCCESS = new Color(21, 128, 61);         // Emerald 700
    public static final Color ERROR = new Color(220, 38, 38);           // Red 600

    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_LABEL = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_TABLE_HEADER = new Font(FONT_FAMILY, Font.BOLD, 13);

    private GiaoDienChung() {
    }

    public static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    public static void makeDraggable(JComponent handle, Window window) {
        final Point dragOrigin = new Point();
        handle.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragOrigin.setLocation(e.getX(), e.getY());
            }
        });
        handle.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                Point loc = window.getLocation();
                window.setLocation(loc.x + e.getX() - dragOrigin.x, loc.y + e.getY() - dragOrigin.y);
            }
        });
    }

    public static void styleField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setCaretColor(PRIMARY);
        Border line = BorderFactory.createLineBorder(BORDER_COLOR, 1);
        Border pad = BorderFactory.createEmptyBorder(5, 10, 5, 10);
        field.setBorder(BorderFactory.createCompoundBorder(line, pad));
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
    }

    public static void styleActionLabel(JLabel label, Color bg, Color hoverBg) {
        label.setBackground(bg);
        label.setForeground(Color.WHITE);
        label.setFont(FONT_BUTTON);
        label.setOpaque(true);
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        if (label instanceof NhanNutBam) {
            NhanNutBam btn = (NhanNutBam) label;
            btn.setDefaultBackgoundColor(bg);
            btn.setDefaultForegoundColor(Color.WHITE);
            btn.setHoverBackgoundColor(hoverBg);
        } else {
            label.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    label.setBackground(hoverBg);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    label.setBackground(bg);
                }
            });
        }
    }

    public static void styleButton(JButton button, Color bg, Color hoverBg) {
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFont(FONT_BUTTON);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverBg);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });
    }

    public static void styleTable(JTable table, JScrollPane scroll) {
        SaoChepBang.caiDat(table);
        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_TABLE_HEADER);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, false, false, row, column);
                setOpaque(true);
                setBackground(TABLE_HEADER_BG);
                setForeground(Color.WHITE);
                setFont(FONT_TABLE_HEADER);
                setHorizontalAlignment(SwingConstants.LEADING);
                setHorizontalTextPosition(SwingConstants.LEADING);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, GRID_LINE),
                        BorderFactory.createEmptyBorder(0, 8, 0, 8)));
                setToolTipText(value == null ? null : value.toString());
                setIcon(null);
                if (source.getRowSorter() != null && !source.getRowSorter().getSortKeys().isEmpty()) {
                    RowSorter.SortKey key = source.getRowSorter().getSortKeys().get(0);
                    if (key.getColumn() == source.convertColumnIndexToModel(column)) {
                        if (key.getSortOrder() == SortOrder.ASCENDING) {
                            setIcon(UIManager.getIcon("BangPhanTrang.ascendingSortIcon"));
                        } else if (key.getSortOrder() == SortOrder.DESCENDING) {
                            setIcon(UIManager.getIcon("BangPhanTrang.descendingSortIcon"));
                        }
                    }
                }
                return this;
            }
        });

        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(30);
        table.setGridColor(GRID_LINE);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(TABLE_SEL_BG);
        table.setSelectionForeground(TABLE_SEL_FG);
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                    c.setForeground(TEXT_PRIMARY);
                }
                if (c instanceof JComponent) {
                    ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
        table.setDefaultRenderer(String.class, cellRenderer);
        table.setDefaultRenderer(Integer.class, cellRenderer);
        table.setDefaultRenderer(Float.class, cellRenderer);

        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setViewportBorder(BorderFactory.createEmptyBorder());
        scroll.setBorder(BorderFactory.createLineBorder(GRID_LINE, 1));
    }

    public static void setReadableColumnWidths(JTable table, int... widths) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int index = 0; index < widths.length; index++) {
            table.getColumnModel().getColumn(index).setPreferredWidth(widths[index]);
        }
    }

    public static void showHelpDialog(Component parent, String roleTitle, String guideText) {
        JOptionPane.showMessageDialog(
                parent,
                guideText,
                "Hướng dẫn sử dụng - " + roleTitle,
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
