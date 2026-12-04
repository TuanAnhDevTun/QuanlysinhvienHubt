/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package manager.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import manager.UserType;
import manager.control.LoginControl;
import manager.ui.admin.AdminMenu;
import manager.ui.teacher.TeacherMenu;

/**
 *
 * @author Dell
 */
public class LoginUI extends javax.swing.JFrame {

    private final LoginControl loginControl;
    private char defaultEchoChar;

    public LoginUI() {
        this.loginControl = new LoginControl(this);
        initComponents();
        applyModernStyle();
    }

    public static String getHash(String data, String hash_type) {
        if (data == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        try {
            MessageDigest md = MessageDigest.getInstance(hash_type);
            md.update(data.getBytes());
            byte byteData[] = md.digest();

            for (int i = 0; i < byteData.length; i++) {
                sb.append(Integer.toString((byteData[i] & 0xff) + 0x100, 16).substring(1));
            }
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

    private void applyModernStyle() {
        UITheme.makeDraggable(titlePanel, this);
        UITheme.styleField(userTextField);
        UITheme.styleField(jPasswordField);
        UITheme.styleButton(loginButton, UITheme.PRIMARY, UITheme.PRIMARY_HOVER);
        UITheme.styleButton(cancelButton, UITheme.NEUTRAL_BTN, UITheme.NEUTRAL_BTN_HOVER);
        defaultEchoChar = jPasswordField.getEchoChar();
    }

    private void initComponents() {
        titlePanel = new JPanel();
        titleLabel = new JLabel();
        subtitleLabel = new JLabel();
        minimizeLabel = new ButtonLabel(UITheme.SIDEBAR_HOVER, Color.WHITE);
        exitLabel = new ButtonLabel(UITheme.DANGER, Color.WHITE);
        bodyPanel = new JPanel();
        userLabel = new JLabel();
        userTextField = new JTextField();
        passLabel = new JLabel();
        jPasswordField = new JPasswordField();
        showPassCheckBox = new JCheckBox();
        loginButton = new JButton();
        cancelButton = new JButton();
        hintLabel = new JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        setContentPane(root);

        // Top header bar
        titlePanel.setBackground(UITheme.SIDEBAR_BG);
        titlePanel.setLayout(new BorderLayout());
        titlePanel.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 10));

        JPanel brandBox = new JPanel(new GridBagLayout());
        brandBox.setOpaque(false);
        GridBagConstraints bgc = new GridBagConstraints();
        bgc.gridx = 0;
        bgc.gridy = 0;
        bgc.anchor = GridBagConstraints.WEST;

        titleLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setText("QUẢN LÝ SINH VIÊN HUBT");
        brandBox.add(titleLabel, bgc);

        bgc.gridy = 1;
        bgc.insets = new Insets(2, 0, 0, 0);
        subtitleLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 12));
        subtitleLabel.setForeground(UITheme.TEXT_ON_DARK);
        subtitleLabel.setText("Đăng nhập hệ thống sinh viên HUBT");
        brandBox.add(subtitleLabel, bgc);

        JPanel winControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        winControls.setOpaque(false);

        minimizeLabel.setBackground(UITheme.SIDEBAR_BG);
        minimizeLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 16));
        minimizeLabel.setForeground(UITheme.TEXT_ON_DARK);
        minimizeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        minimizeLabel.setText("—");
        minimizeLabel.setToolTipText("Thu nhỏ");
        minimizeLabel.setPreferredSize(new Dimension(32, 30));
        minimizeLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                minimizeLabelMouseClicked(evt);
            }
        });
        winControls.add(minimizeLabel);

        exitLabel.setBackground(UITheme.SIDEBAR_BG);
        exitLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 15));
        exitLabel.setForeground(UITheme.TEXT_ON_DARK);
        exitLabel.setHorizontalAlignment(SwingConstants.CENTER);
        exitLabel.setText("✕");
        exitLabel.setToolTipText("Thoát");
        exitLabel.setPreferredSize(new Dimension(32, 30));
        exitLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                exitLabelMouseClicked(evt);
            }
        });
        winControls.add(exitLabel);

        titlePanel.add(brandBox, BorderLayout.CENTER);
        titlePanel.add(winControls, BorderLayout.EAST);
        root.add(titlePanel, BorderLayout.NORTH);

        // Form body
        bodyPanel.setBackground(Color.WHITE);
        bodyPanel.setLayout(new GridBagLayout());
        bodyPanel.setBorder(BorderFactory.createEmptyBorder(22, 32, 26, 32));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        hintLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 12));
        hintLabel.setForeground(UITheme.ERROR);
        hintLabel.setPreferredSize(new Dimension(340, 32));
        bodyPanel.add(hintLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 6, 0);
        userLabel.setFont(UITheme.FONT_LABEL);
        userLabel.setForeground(UITheme.TEXT_PRIMARY);
        userLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/login/Username.png")));
        userLabel.setIconTextGap(8);
        userLabel.setText("Tên đăng nhập");
        bodyPanel.add(userLabel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 14, 0);
        userTextField.setPreferredSize(new Dimension(340, 38));
        userTextField.setToolTipText("Nhập tên đăng nhập (5-25 ký tự)");
        userTextField.addActionListener(evt -> jPasswordField.requestFocusInWindow());
        bodyPanel.add(userTextField, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 6, 0);
        passLabel.setFont(UITheme.FONT_LABEL);
        passLabel.setForeground(UITheme.TEXT_PRIMARY);
        passLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/login/Password.png")));
        passLabel.setIconTextGap(8);
        passLabel.setText("Mật khẩu");
        bodyPanel.add(passLabel, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 8, 0);
        jPasswordField.setPreferredSize(new Dimension(340, 38));
        jPasswordField.setToolTipText("Nhập mật khẩu");
        jPasswordField.addActionListener(evt -> loginButtonActionPerformed(evt));
        bodyPanel.add(jPasswordField, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 18, 0);
        showPassCheckBox.setBackground(Color.WHITE);
        showPassCheckBox.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 12));
        showPassCheckBox.setForeground(UITheme.TEXT_SECONDARY);
        showPassCheckBox.setText("Hiện mật khẩu");
        showPassCheckBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        showPassCheckBox.setFocusPainted(false);
        showPassCheckBox.addActionListener(evt -> {
            if (showPassCheckBox.isSelected()) {
                jPasswordField.setEchoChar((char) 0);
            } else {
                jPasswordField.setEchoChar(defaultEchoChar);
            }
        });
        bodyPanel.add(showPassCheckBox, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(4, 0, 0, 0);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);

        cancelButton.setText("Thoát");
        cancelButton.setPreferredSize(new Dimension(96, 38));
        cancelButton.addActionListener(evt -> cancelButtonActionPerformed(evt));
        btnPanel.add(cancelButton);

        loginButton.setText("Đăng nhập");
        loginButton.setPreferredSize(new Dimension(126, 38));
        loginButton.addActionListener(evt -> loginButtonActionPerformed(evt));
        btnPanel.add(loginButton);

        bodyPanel.add(btnPanel, gbc);
        root.add(bodyPanel, BorderLayout.CENTER);

        setSize(new Dimension(420, 420));
        setLocationRelativeTo(null);
    }

    private void loginButtonActionPerformed(java.awt.event.ActionEvent evt) {
        String userName = userTextField.getText().trim();
        String rawPass = new String(jPasswordField.getPassword());
        if (rawPass.isEmpty()) {
            hintLabel.setText("<html>Vui lòng nhập mật khẩu.</html>");
            jPasswordField.requestFocusInWindow();
            return;
        }
        String passWord = getHash(getHash(rawPass, "MD5"), "SHA-256");

        if (userName.matches("\\w{5,25}")) {
            loginControl.setLoginParameter(userName, passWord);
            UserType userType = loginControl.check_login();
            if (userType != null) {
                dispose();
                switch (userType) {
                    case STUDENT:
                        StudentMenu.main(userName);
                        break;
                    case ADMIN:
                        AdminMenu.main(userName);
                        break;
                    case TEACHER:
                        TeacherMenu.main(userName);
                        break;
                }
            } else {
                hintLabel.setText("<html>Tên đăng nhập hoặc mật khẩu không đúng.</html>");
            }
        } else {
            hintLabel.setText("<html>Tên đăng nhập 5–25 ký tự (chữ cái, số và dấu _).</html>");
            userTextField.requestFocusInWindow();
        }
    }

    private void cancelButtonActionPerformed(java.awt.event.ActionEvent evt) {
        super.dispose();
        System.exit(0);
    }

    private void minimizeLabelMouseClicked(java.awt.event.MouseEvent evt) {
        this.setState(JFrame.ICONIFIED);
    }

    private void exitLabelMouseClicked(java.awt.event.MouseEvent evt) {
        super.dispose();
        System.exit(0);
    }

    public static void main(String args[]) {
        UITheme.applySystemLookAndFeel();
        java.awt.EventQueue.invokeLater(() -> {
            new LoginUI().setVisible(true);
        });
    }

    private JPanel bodyPanel;
    private JButton cancelButton;
    private JLabel exitLabel;
    private JLabel hintLabel;
    private JPasswordField jPasswordField;
    private JButton loginButton;
    private JLabel minimizeLabel;
    private JLabel passLabel;
    private JCheckBox showPassCheckBox;
    private JLabel subtitleLabel;
    private JLabel titleLabel;
    private JPanel titlePanel;
    private JLabel userLabel;
    private JTextField userTextField;
}
