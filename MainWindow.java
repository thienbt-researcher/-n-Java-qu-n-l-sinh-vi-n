package com.quanlysinhvien.ui;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class MainWindow extends JFrame {
    public MainWindow() {
        setTitle("Phần mềm quản lý sinh viên");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 340);
        setLocationRelativeTo(null);
        taoGiaoDien();
    }

    private void taoGiaoDien() {
        setLayout(new BorderLayout(12, 12));
        JLabel title = new JLabel("PHẦN MỀM QUẢN LÝ SINH VIÊN", JLabel.CENTER);
        title.setFont(title.getFont().deriveFont(20f));
        title.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 8, 8, 8));
        add(title, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(3, 1, 10, 10));
        menu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 70, 24, 70));
        JButton btnSinhVien = new JButton("Quản lý sinh viên");
        JButton btnMonHoc = new JButton("Quản lý môn học");
        JButton btnDiem = new JButton("Quản lý điểm");
        menu.add(btnSinhVien);
        menu.add(btnMonHoc);
        menu.add(btnDiem);
        add(menu, BorderLayout.CENTER);

        btnSinhVien.addActionListener(event -> new SinhVienForm().setVisible(true));
        btnMonHoc.addActionListener(event -> new MonHocForm().setVisible(true));
        btnDiem.addActionListener(event -> new DiemForm().setVisible(true));
    }
}
