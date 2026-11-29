package com.quanlysinhvien.ui;

import com.quanlysinhvien.dao.DiemDAO;
import com.quanlysinhvien.dao.MonHocDAO;
import com.quanlysinhvien.dao.SinhVienDAO;
import com.quanlysinhvien.model.Diem;
import com.quanlysinhvien.model.MonHoc;
import com.quanlysinhvien.model.SinhVien;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class DiemForm extends JFrame {
    private final DiemDAO diemDAO = new DiemDAO();
    private final SinhVienDAO sinhVienDAO = new SinhVienDAO();
    private final MonHocDAO monHocDAO = new MonHocDAO();
    private final JComboBox<SinhVien> cboSinhVien = new JComboBox<>();
    private final JComboBox<MonHoc> cboMonHoc = new JComboBox<>();
    private final JTextField txtDiem = new JTextField();
    private final JTextField txtTimKiem = new JTextField(24);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Mã sinh viên", "Mã môn học", "Điểm"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblDiem = new JTable(tableModel);

    public DiemForm() {
        setTitle("Quản lý điểm");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 520);
        setLocationRelativeTo(null);
        taoGiaoDien();
        caiDatRenderer();
        napDanhSachChon();
        napDiem();
    }

    private void taoGiaoDien() {
        setLayout(new BorderLayout(8, 8));
        JLabel title = new JLabel("QUẢN LÝ ĐIỂM", JLabel.CENTER);
        title.setFont(title.getFont().deriveFont(20f));
        title.setBorder(BorderFactory.createEmptyBorder(12, 8, 4, 8));
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        content.add(taoPanelNhapLieu(), BorderLayout.NORTH);
        content.add(taoPanelDanhSach(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        tblDiem.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDiem.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && tblDiem.getSelectedRow() >= 0) {
                int row = tblDiem.getSelectedRow();
                chonSinhVien(tableModel.getValueAt(row, 0).toString());
                chonMonHoc(tableModel.getValueAt(row, 1).toString());
                txtDiem.setText(tableModel.getValueAt(row, 2).toString());
            }
        });
    }

    private JPanel taoPanelNhapLieu() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Thông tin điểm"));
        JPanel fields = new JPanel(new GridLayout(2, 3, 8, 8));
        fields.add(new JLabel("Sinh viên:"));
        fields.add(new JLabel("Môn học:"));
        fields.add(new JLabel("Điểm (0–10):"));
        fields.add(cboSinhVien);
        fields.add(cboMonHoc);
        fields.add(txtDiem);
        panel.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Thêm");
        JButton edit = new JButton("Sửa điểm");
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
        search.add(new JLabel("Tìm theo mã/tên sinh viên hoặc tên môn:"));
        search.add(txtTimKiem);
        search.add(find);
        search.add(all);
        panel.add(search, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblDiem), BorderLayout.CENTER);
        find.addActionListener(event -> timKiem());
        txtTimKiem.addActionListener(event -> timKiem());
        all.addActionListener(event -> napDiem());
        return panel;
    }

    private void caiDatRenderer() {
        cboSinhVien.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof SinhVien sinhVien) {
                    setText(sinhVien.getMaSinhVien() + " - " + sinhVien.getHoTen());
                }
                return this;
            }
        });
        cboMonHoc.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof MonHoc monHoc) {
                    setText(monHoc.getMaMonHoc() + " - " + monHoc.getTenMonHoc());
                }
                return this;
            }
        });
    }

    private void napDanhSachChon() {
        try {
            cboSinhVien.removeAllItems();
            for (SinhVien sinhVien : sinhVienDAO.layTatCa()) {
                cboSinhVien.addItem(sinhVien);
            }
            cboMonHoc.removeAllItems();
            for (MonHoc monHoc : monHocDAO.layTatCa()) {
                cboMonHoc.addItem(monHoc);
            }
        } catch (SQLException e) {
            loi("Không thể tải danh sách sinh viên/môn học. " + e.getMessage());
        }
    }

    private Diem docForm() {
        SinhVien sinhVien = (SinhVien) cboSinhVien.getSelectedItem();
        MonHoc monHoc = (MonHoc) cboMonHoc.getSelectedItem();
        if (sinhVien == null || monHoc == null) {
            throw new IllegalArgumentException("Cần có ít nhất một sinh viên và một môn học trước khi nhập điểm.");
        }
        BigDecimal diemSo = new BigDecimal(txtDiem.getText().trim());
        if (diemSo.compareTo(BigDecimal.ZERO) < 0 || diemSo.compareTo(BigDecimal.TEN) > 0) {
            throw new IllegalArgumentException("Điểm phải nằm trong khoảng 0 đến 10.");
        }
        return new Diem(sinhVien.getMaSinhVien(), monHoc.getMaMonHoc(), diemSo);
    }

    private void them() {
        try {
            if (diemDAO.them(docForm())) {
                thongBao("Đã thêm điểm.");
                lamMoi();
                napDiem();
            }
        } catch (IllegalArgumentException e) {
            loi("Kiểm tra lại thông tin điểm. " + e.getMessage());
        } catch (SQLException e) {
            loi("Không thể thêm điểm. Có thể sinh viên đã có điểm môn này. " + e.getMessage());
        }
    }

    private void sua() {
        try {
            if (diemDAO.sua(docForm())) {
                thongBao("Đã cập nhật điểm.");
                lamMoi();
                napDiem();
            } else {
                thongBao("Không tìm thấy điểm để cập nhật.");
            }
        } catch (IllegalArgumentException e) {
            loi("Kiểm tra lại thông tin điểm. " + e.getMessage());
        } catch (SQLException e) {
            loi("Không thể cập nhật điểm. " + e.getMessage());
        }
    }

    private void xoa() {
        int row = tblDiem.getSelectedRow();
        if (row < 0) {
            loi("Chọn điểm cần xóa trong bảng trước.");
            return;
        }
        String maSinhVien = tableModel.getValueAt(row, 0).toString();
        String maMonHoc = tableModel.getValueAt(row, 1).toString();
        int answer = JOptionPane.showConfirmDialog(this,
                "Xóa điểm của sinh viên " + maSinhVien + " ở môn " + maMonHoc + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (diemDAO.xoa(maSinhVien, maMonHoc)) {
                thongBao("Đã xóa điểm.");
                lamMoi();
                napDiem();
            } else {
                thongBao("Không tìm thấy điểm để xóa.");
            }
        } catch (SQLException e) {
            loi("Không thể xóa điểm. " + e.getMessage());
        }
    }

    private void timKiem() {
        try {
            hienThi(diemDAO.timKiem(txtTimKiem.getText()));
        } catch (SQLException e) {
            loi("Không thể tìm kiếm điểm. " + e.getMessage());
        }
    }

    private void napDiem() {
        try {
            hienThi(diemDAO.layTatCa());
        } catch (SQLException e) {
            loi("Không thể tải danh sách điểm. " + e.getMessage());
        }
    }

    private void hienThi(List<Diem> danhSach) {
        tableModel.setRowCount(0);
        for (Diem diem : danhSach) {
            tableModel.addRow(new Object[]{diem.getMaSinhVien(), diem.getMaMonHoc(), diem.getDiemSo()});
        }
    }

    private void chonSinhVien(String maSinhVien) {
        for (int i = 0; i < cboSinhVien.getItemCount(); i++) {
            if (cboSinhVien.getItemAt(i).getMaSinhVien().equals(maSinhVien)) {
                cboSinhVien.setSelectedIndex(i);
                return;
            }
        }
    }

    private void chonMonHoc(String maMonHoc) {
        for (int i = 0; i < cboMonHoc.getItemCount(); i++) {
            if (cboMonHoc.getItemAt(i).getMaMonHoc().equals(maMonHoc)) {
                cboMonHoc.setSelectedIndex(i);
                return;
            }
        }
    }

    private void lamMoi() {
        txtDiem.setText("");
        tblDiem.clearSelection();
    }

    private void thongBao(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loi(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
