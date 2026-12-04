package manager.ui;

import java.awt.*;
import java.util.function.Supplier;
import javax.swing.*;

public class FrmTrangChu extends JFrame {
    public interface UnsavedChanges {
        boolean canLeave();
    }

    private final JPanel content = new JPanel(new BorderLayout());
    private final JPanel navigation = new JPanel(new GridLayout(0, 1, 0, 8));
    private final JLabel heading = new JLabel();
    private final ButtonGroup sections = new ButtonGroup();
    private JToggleButton currentSection;

    protected FrmTrangChu(String user, String role) {
        super("Quản lý sinh viên HUBT");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent event) {
                if (canLeave()) {
                    dispose();
                }
            }
        });
        setMinimumSize(new Dimension(1000, 640));
        setSize(1240, 760);
        setLocationRelativeTo(null);

        JPanel sidebar = new JPanel(new BorderLayout(0, 24));
        sidebar.setPreferredSize(new Dimension(226, 0));
        sidebar.setBackground(GiaoDienChung.SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));
        JLabel brand = new JLabel("HUBT");
        brand.setFont(new Font(GiaoDienChung.FONT_FAMILY, Font.BOLD, 31));
        brand.setForeground(Color.WHITE);
        sidebar.add(brand, BorderLayout.NORTH);
        navigation.setOpaque(false);
        JPanel navigationTop = new JPanel(new BorderLayout());
        navigationTop.setOpaque(false);
        navigationTop.add(navigation, BorderLayout.NORTH);
        sidebar.add(navigationTop, BorderLayout.CENTER);
        JButton logout = button("Đăng xuất", () -> {
            if (!canLeave()) {
                return;
            }
            dispose();
            FrmDangNhap.main(null);
        });
        sidebar.add(logout, BorderLayout.SOUTH);

        JPanel workspace = new JPanel(new BorderLayout(0, 16));
        workspace.setBackground(GiaoDienChung.PAGE_BG);
        workspace.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        heading.setFont(GiaoDienChung.FONT_TITLE);
        header.add(heading, BorderLayout.WEST);
        header.add(new JLabel(role + " · " + user), BorderLayout.EAST);
        workspace.add(header, BorderLayout.NORTH);
        content.setOpaque(false);
        workspace.add(content, BorderLayout.CENTER);
        add(sidebar, BorderLayout.WEST);
        add(workspace, BorderLayout.CENTER);
    }

    protected final void section(String title, Supplier<JComponent> view) {
        JToggleButton link = new JToggleButton(title);
        link.setHorizontalAlignment(SwingConstants.LEFT);
        link.setMargin(new Insets(9, 12, 9, 12));
        sections.add(link);
        navigation.add(link);
        link.addActionListener(event -> {
            if (link == currentSection || !canLeave()) {
                currentSection.setSelected(true);
                return;
            }
            currentSection = link;
            showSection(title, view);
        });
        if (navigation.getComponentCount() == 1) {
            currentSection = link;
            link.setSelected(true);
            showSection(title, view);
        }
    }

    private boolean canLeave() {
        return content.getComponentCount() == 0
                || !(content.getComponent(0) instanceof UnsavedChanges)
                || ((UnsavedChanges) content.getComponent(0)).canLeave();
    }

    private void showSection(String title, Supplier<JComponent> view) {
        heading.setText(title);
        content.removeAll();
        try {
            content.add(view.get(), BorderLayout.CENTER);
        } catch (RuntimeException | ExceptionInInitializerError exception) {
            JPanel error = new JPanel(new FlowLayout(FlowLayout.LEFT));
            error.add(new JLabel("Không tải được dữ liệu. Hãy kiểm tra kết nối SQL Server."));
            error.add(button("Thử lại", () -> showSection(title, view)));
            content.add(error, BorderLayout.NORTH);
        }
        content.revalidate();
        content.repaint();
    }

    protected final JComponent moduleCatalog() {
        FrmDanhMucHocPhan catalog = new FrmDanhMucHocPhan();
        catalog.addFacultyComboBox();
        catalog.initTable();
        return catalog;
    }

    public static JButton button(String label, Runnable action) {
        JButton button = new JButton(label);
        GiaoDienChung.styleButton(button, GiaoDienChung.PRIMARY, GiaoDienChung.PRIMARY_HOVER);
        button.addActionListener(event -> action.run());
        return button;
    }
}
