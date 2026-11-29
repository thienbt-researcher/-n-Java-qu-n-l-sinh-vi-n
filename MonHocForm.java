package com.quanlysinhvien.ui;

import com.quanlysinhvien.dao.MonHocDAO;
import com.quanlysinhvien.model.MonHoc;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

public class MonHocForm extends JFrame {
    private final MonHocDAO monHocDAO = new MonHocDAO();
    private final JTextField txtMaMonHoc = new JTextField();
    private final JTextField txtTenMonHoc = new JTextField();
    private final JTextField txtSoTinChi = new JTextField();
    private final JTextField txtTimKiem = new JTextField(22);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Mã môn học", "Tên môn học", "Số tín chỉ"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblMonHoc = new JTable(tableModel);

    public MonHocForm() {
        setTitle("Quản lý môn học");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 500);
        setLocationRelativeTo(null);
        taoGiaoDien();
        napDanhSach();
    }

    private void taoGiaoDien() {
        setLayout(new BorderLayout(8, 8));
        JLabel title = new JLabel("QUẢN LÝ MÔN HỌC", JLabel.CENTER);
        title.setFont(title.getFont().deriveFont(20f));
        title.setBorder(BorderFactory.createEmptyBorder(12, 8, 4, 8));
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        content.add(taoPanelNhapLieu(), BorderLayout.NORTH);
        content.add(taoPanelDanhSach(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        tblMonHoc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblMonHoc.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && tblMonHoc.getSelectedRow() >= 0) {
                int row = tblMonHoc.getSelectedRow();
                txtMaMonHoc.setText(tableModel.getValueAt(row, 0).toString());
                txtTenMonHoc.setText(tableModel.getValueAt(row, 1).toString());
                txtSoTinChi.setText(tableModel.getValueAt(row, 2).toString());
                txtMaMonHoc.setEditable(false);
            }
        });
    }

    private JPanel taoPanelNhapLieu() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Thông tin môn học"));
        JPanel fields = new JPanel(new GridLayout(2, 4, 8, 8));
        fields.add(new JLabel("Mã môn học:"));
        fields.add(txtMaMonHoc);
        fields.add(new JLabel("Tên môn học:"));
        fields.add(txtTenMonHoc);
        fields.add(new JLabel("Số tín chỉ:"));
        fields.add(txtSoTinChi);
        fields.add(new JLabel());
        fields.add(new JLabel());
        panel.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Thêm");
        JButton edit = new JButton("Sửa");
        JButton delete = new JButton("Xóa");
        JButton clear = new JButton("Làm mới");
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(clear);
        panel.add(buttons, BorderLayout.SOUTH);
        add.addActionListener(event -> them());
        edit.addActionListener(event -> sua());
        delete.addActionListener(event -> xoa());
        clear.addActionListener(event -> lamMoi());
        return panel;
    }

    private JPanel taoPanelDanhSach() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton find = new JButton("Tìm kiếm");
        JButton all = new JButton("Hiện tất cả");
        search.add(new JLabel("Tìm theo mã hoặc tên môn:"));
        search.add(txtTimKiem);
        search.add(find);
        search.add(all);
        panel.add(search, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblMonHoc), BorderLayout.CENTER);
        find.addActionListener(event -> timKiem());
        txtTimKiem.addActionListener(event -> timKiem());
        all.addActionListener(event -> napDanhSach());
        return panel;
    }

    private MonHoc docForm() {
        String ma = txtMaMonHoc.getText().trim();
        String ten = txtTenMonHoc.getText().trim();
        if (ma.isEmpty() || ten.isEmpty()) {
            throw new IllegalArgumentException("Mã môn học và tên môn học không được để trống.");
        }
        int tinChi = Integer.parseInt(txtSoTinChi.getText().trim());
        if (tinChi <= 0) {
            throw new IllegalArgumentException("Số tín chỉ phải lớn hơn 0.");
        }
        return new MonHoc(ma, ten, tinChi);
    }

    private void them() {
        try {
            if (monHocDAO.them(docForm())) {
                thongBao("Đã thêm môn học.");
                lamMoi();
                napDanhSach();
            }
        } catch (IllegalArgumentException e) {
            loi("Kiểm tra lại thông tin môn học. " + e.getMessage());
        } catch (SQLException e) {
            loi("Không thể thêm môn học. " + e.getMessage());
        }
    }

    private void sua() {
        try {
            if (monHocDAO.sua(docForm())) {
                thongBao("Đã cập nhật môn học.");
                lamMoi();
                napDanhSach();
            } else {
                thongBao("Không tìm thấy môn học để cập nhật.");
            }
        } catch (IllegalArgumentException e) {
            loi("Kiểm tra lại thông tin môn học. " + e.getMessage());
        } catch (SQLException e) {
            loi("Không thể cập nhật môn học. " + e.getMessage());
        }
    }

    private void xoa() {
        String ma = txtMaMonHoc.getText().trim();
        if (ma.isEmpty()) {
            loi("Chọn môn học cần xóa trong bảng trước.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Xóa môn học " + ma + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (monHocDAO.xoa(ma)) {
                thongBao("Đã xóa môn học.");
                lamMoi();
                napDanhSach();
            } else {
                thongBao("Không tìm thấy môn học để xóa.");
            }
        } catch (SQLException e) {
            loi("Không thể xóa môn học. Nếu môn học đã có điểm, hãy xóa điểm liên quan trước. "
                    + e.getMessage());
        }
    }

    private void timKiem() {
        try {
            hienThi(monHocDAO.timKiem(txtTimKiem.getText()));
        } catch (SQLException e) {
            loi("Không thể tìm kiếm môn học. " + e.getMessage());
        }
    }

    private void napDanhSach() {
        try {
            hienThi(monHocDAO.layTatCa());
        } catch (SQLException e) {
            loi("Không thể tải danh sách môn học. " + e.getMessage());
        }
    }

    private void hienThi(List<MonHoc> danhSach) {
        tableModel.setRowCount(0);
        for (MonHoc monHoc : danhSach) {
            tableModel.addRow(new Object[]{monHoc.getMaMonHoc(), monHoc.getTenMonHoc(), monHoc.getSoTinChi()});
        }
    }

    private void lamMoi() {
        txtMaMonHoc.setText("");
        txtTenMonHoc.setText("");
        txtSoTinChi.setText("");
        txtMaMonHoc.setEditable(true);
        tblMonHoc.clearSelection();
        txtMaMonHoc.requestFocusInWindow();
    }

    private void thongBao(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loi(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
