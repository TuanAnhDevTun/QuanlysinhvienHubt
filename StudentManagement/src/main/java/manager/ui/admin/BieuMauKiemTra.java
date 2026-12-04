package manager.ui.admin;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import manager.ui.FrmTrangChu;
import manager.ui.GiaoDienChung;

public final class BieuMauKiemTra extends JPanel {
    private final List<Field> fields = new ArrayList<>();
    private final JLabel status = new JLabel(" ");

    public BieuMauKiemTra() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        status.setForeground(GiaoDienChung.ERROR);
    }

    public Field field(String title, JComponent input, Supplier<String> validate) {
        return field(title, input, null, validate);
    }

    public Field field(String title, JComponent input, JComponent option, Supplier<String> validate) {
        JLabel label = new JLabel(title);
        label.setLabelFor(input);
        JLabel error = new JLabel(" ");
        error.setForeground(GiaoDienChung.ERROR);
        GridBagConstraints layout = new GridBagConstraints();
        layout.gridy = fields.size();
        layout.anchor = GridBagConstraints.NORTHWEST;
        layout.insets = new Insets(4, 4, 4, 10);
        add(label, layout);
        layout.gridx = 1;
        layout.fill = GridBagConstraints.HORIZONTAL;
        layout.weightx = 1;
        JPanel area = new JPanel(new BorderLayout(0, 2));
        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.add(input, BorderLayout.CENTER);
        if (option != null) {
            inputRow.add(option, BorderLayout.EAST);
        }
        area.add(inputRow, BorderLayout.NORTH);
        area.add(error, BorderLayout.SOUTH);
        add(area, layout);
        Field field = new Field(input, error, validate);
        fields.add(field);
        return field;
    }

    public void showDialog(Component parent, String title, Runnable submit) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), title,
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(0, 14, 12, 14));
        footer.add(status, BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(new JButton(new AbstractAction("Hủy") {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                dialog.dispose();
            }
        }));
        JButton save = FrmTrangChu.button("Lưu", () -> {
            status.setText(" ");
            Field first = null;
            for (Field field : fields) {
                if (!field.check() && first == null) {
                    first = field;
                }
            }
            if (first != null) {
                first.input.requestFocusInWindow();
                return;
            }
            try {
                submit.run();
                dialog.dispose();
            } catch (RejectedField failure) {
                // The field already shows the error and has focus.
            } catch (RuntimeException failure) {
                status.setText("Không lưu được. Kiểm tra dữ liệu và kết nối rồi thử lại.");
            }
        });
        actions.add(save);
        footer.add(actions, BorderLayout.SOUTH);
        dialog.add(this, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(save);
        dialog.pack();
        dialog.setSize(Math.max(550, dialog.getWidth()), dialog.getHeight());
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    public static String required(JTextComponent input, int limit) {
        String text = input.getText().trim();
        if (text.isEmpty()) {
            return "Không được để trống.";
        }
        return text.length() > limit ? "Nhập tối đa " + limit + " ký tự." : null;
    }

    public static final class Field {
        private final JComponent input;
        private final JLabel error;
        private final Border border;
        private final Supplier<String> validate;
        private boolean invalid;

        Field(JComponent input, JLabel error, Supplier<String> validate) {
            this.input = input;
            this.error = error;
            this.validate = validate;
            this.border = input.getBorder();
            if (input instanceof JTextComponent) {
                ((JTextComponent) input).getDocument().addDocumentListener(new DocumentListener() {
                    @Override public void insertUpdate(DocumentEvent event) { edited(); }
                    @Override public void removeUpdate(DocumentEvent event) { edited(); }
                    @Override public void changedUpdate(DocumentEvent event) { edited(); }
                });
            } else if (input instanceof JComboBox<?>) {
                ((JComboBox<?>) input).addActionListener(event -> edited());
            }
        }

        private void edited() {
            if (invalid) {
                check();
            }
        }

        private boolean check() {
            String message = validate.get();
            mark(message);
            return message == null;
        }

        public void reject(String message) {
            showError(message);
            throw new RejectedField();
        }

        void showError(String message) {
            mark(message);
            input.requestFocusInWindow();
        }

        private void mark(String message) {
            invalid = message != null;
            error.setText(invalid ? message : " ");
            input.setBorder(invalid ? BorderFactory.createLineBorder(GiaoDienChung.ERROR) : border);
        }
    }

    static final class RejectedField extends RuntimeException {
    }
}
