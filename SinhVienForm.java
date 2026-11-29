package com.quanlysinhvien.ui;

import com.quanlysinhvien.dao.SinhVienDAO;
import com.quanlysinhvien.model.SinhVien;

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
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class SinhVienForm extends JFrame {
    private final SinhVienDAO sinhVienDAO = new SinhVienDAO();

    private final JTextField txtMaSinhVien = new JTextField();
    private final JTextField txtHoTen = new JTextField();
    private final JTextField txtNgaySinh = new JTextField();
    private final JTextField txtGioiTinh = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtSoDienThoai = new JTextField();
    private final JTextField txtTimKiem = new JTextField(24);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Mã sinh viên", "Họ tên", "Ngày sinh", "Giới tính", "Email", "Số điện thoại"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblSinhVien = new JTable(tableModel);

    public SinhVienForm() {
        setTitle("Quản lý sinh viên");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(950, 600);
        setMinimumSize(new java.awt.Dimension(800, 500));
        setLocationRelativeTo(null);

        taoGiaoDien();
        napDanhSach();
    }

    private void taoGiaoDien() {
        setLayout(new BorderLayout(8, 8));

        JLabel lblTieuDe = new JLabel("QUẢN LÝ SINH VIÊN", JLabel.CENTER);
        lblTieuDe.setFont(lblTieuDe.getFont().deriveFont(20f));
        lblTieuDe.setBorder(BorderFactory.createEmptyBorder(12, 8, 4, 8));
        add(lblTieuDe, BorderLayout.NORTH);

        JPanel noiDung = new JPanel(new BorderLayout(8, 8));
        noiDung.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        noiDung.add(taoPanelNhapLieu(), BorderLayout.NORTH);
        noiDung.add(taoPanelBang(), BorderLayout.CENTER);
        add(noiDung, BorderLayout.CENTER);

        tblSinhVien.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblSinhVien.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && tblSinhVien.getSelectedRow() >= 0) {
                hienThiDongDangChon();
            }
        });
    }

    private JPanel taoPanelNhapLieu() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Thông tin sinh viên"));

        JPanel truongNhap = new JPanel(new GridLayout(3, 4, 8, 8));
        truongNhap.add(new JLabel("Mã sinh viên:"));
        truongNhap.add(txtMaSinhVien);
        truongNhap.add(new JLabel("Họ tên:"));
        truongNhap.add(txtHoTen);
        truongNhap.add(new JLabel("Ngày sinh (yyyy-MM-dd):"));
        truongNhap.add(txtNgaySinh);
        truongNhap.add(new JLabel("Giới tính:"));
        truongNhap.add(txtGioiTinh);
        truongNhap.add(new JLabel("Email:"));
        truongNhap.add(txtEmail);
        truongNhap.add(new JLabel("Số điện thoại:"));
        truongNhap.add(txtSoDienThoai);
        panel.add(truongNhap, BorderLayout.CENTER);

        JPanel nutBam = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");
        nutBam.add(btnThem);
        nutBam.add(btnSua);
        nutBam.add(btnXoa);
        nutBam.add(btnLamMoi);
        panel.add(nutBam, BorderLayout.SOUTH);

        btnThem.addActionListener(event -> themSinhVien());
        btnSua.addActionListener(event -> suaSinhVien());
        btnXoa.addActionListener(event -> xoaSinhVien());
        btnLamMoi.addActionListener(event -> lamMoi());

        return panel;
    }

    private JPanel taoPanelBang() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel timKiem = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTimKiem = new JButton("Tìm kiếm");
        JButton btnHienTatCa = new JButton("Hiện tất cả");
        timKiem.add(new JLabel("Tìm theo mã hoặc họ tên:"));
        timKiem.add(txtTimKiem);
        timKiem.add(btnTimKiem);
        timKiem.add(btnHienTatCa);
        panel.add(timKiem, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblSinhVien), BorderLayout.CENTER);

        btnTimKiem.addActionListener(event -> timKiemSinhVien());
        txtTimKiem.addActionListener(event -> timKiemSinhVien());
        btnHienTatCa.addActionListener(event -> napDanhSach());

        return panel;
    }

    private SinhVien docThongTinTuForm() {
        String maSinhVien = txtMaSinhVien.getText().trim();
        String hoTen = txtHoTen.getText().trim();

        if (maSinhVien.isEmpty() || hoTen.isEmpty()) {
            throw new IllegalArgumentException("Mã sinh viên và họ tên không được để trống.");
        }

        String ngaySinhText = txtNgaySinh.getText().trim();
        LocalDate ngaySinh = ngaySinhText.isEmpty() ? null : LocalDate.parse(ngaySinhText);

        return new SinhVien(
                maSinhVien,
                hoTen,
                ngaySinh,
                giaTriHoacNull(txtGioiTinh.getText()),
                giaTriHoacNull(txtEmail.getText()),
                giaTriHoacNull(txtSoDienThoai.getText())
        );
    }

    private String giaTriHoacNull(String value) {
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void themSinhVien() {
        try {
            if (sinhVienDAO.them(docThongTinTuForm())) {
                thongBao("Đã thêm sinh viên.");
                lamMoi();
                napDanhSach();
            }
        } catch (IllegalArgumentException | DateTimeParseException e) {
            thongBaoLoi("Ngày sinh cần theo định dạng yyyy-MM-dd. " + e.getMessage());
        } catch (SQLException e) {
            thongBaoLoi("Không thể thêm sinh viên. " + e.getMessage());
        }
    }

    private void suaSinhVien() {
        try {
            if (sinhVienDAO.sua(docThongTinTuForm())) {
                thongBao("Đã cập nhật sinh viên.");
                lamMoi();
                napDanhSach();
            } else {
                thongBao("Không tìm thấy sinh viên để cập nhật.");
            }
        } catch (IllegalArgumentException | DateTimeParseException e) {
            thongBaoLoi("Ngày sinh cần theo định dạng yyyy-MM-dd. " + e.getMessage());
        } catch (SQLException e) {
            thongBaoLoi("Không thể cập nhật sinh viên. " + e.getMessage());
        }
    }

    private void xoaSinhVien() {
        String maSinhVien = txtMaSinhVien.getText().trim();
        if (maSinhVien.isEmpty()) {
            thongBaoLoi("Chọn sinh viên cần xóa trong bảng trước.");
            return;
        }

        int luaChon = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa sinh viên " + maSinhVien + "?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (luaChon != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (sinhVienDAO.xoa(maSinhVien)) {
                thongBao("Đã xóa sinh viên.");
                lamMoi();
                napDanhSach();
            } else {
                thongBao("Không tìm thấy sinh viên để xóa.");
            }
        } catch (SQLException e) {
            thongBaoLoi("Không thể xóa sinh viên. Nếu sinh viên đã có điểm, hãy xóa điểm liên quan trước. "
                    + e.getMessage());
        }
    }

    private void timKiemSinhVien() {
        try {
            hienThiDanhSach(sinhVienDAO.timKiem(txtTimKiem.getText()));
        } catch (SQLException e) {
            thongBaoLoi("Không thể tìm kiếm sinh viên. " + e.getMessage());
        }
    }

    private void napDanhSach() {
        try {
            hienThiDanhSach(sinhVienDAO.layTatCa());
        } catch (SQLException e) {
            thongBaoLoi("Không thể tải danh sách sinh viên. " + e.getMessage());
        }
    }

    private void hienThiDanhSach(java.util.List<SinhVien> danhSach) {
        tableModel.setRowCount(0);
        for (SinhVien sinhVien : danhSach) {
            tableModel.addRow(new Object[]{
                    sinhVien.getMaSinhVien(),
                    sinhVien.getHoTen(),
                    sinhVien.getNgaySinh() == null ? "" : sinhVien.getNgaySinh().toString(),
                    sinhVien.getGioiTinh() == null ? "" : sinhVien.getGioiTinh(),
                    sinhVien.getEmail() == null ? "" : sinhVien.getEmail(),
                    sinhVien.getSoDienThoai() == null ? "" : sinhVien.getSoDienThoai()
            });
        }
    }

    private void hienThiDongDangChon() {
        int row = tblSinhVien.getSelectedRow();
        if (row < 0) {
            return;
        }

        txtMaSinhVien.setText(giaTriO(row, 0));
        txtHoTen.setText(giaTriO(row, 1));
        txtNgaySinh.setText(giaTriO(row, 2));
        txtGioiTinh.setText(giaTriO(row, 3));
        txtEmail.setText(giaTriO(row, 4));
        txtSoDienThoai.setText(giaTriO(row, 5));
        txtMaSinhVien.setEditable(false);
    }

    private String giaTriO(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void lamMoi() {
        txtMaSinhVien.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        txtGioiTinh.setText("");
        txtEmail.setText("");
        txtSoDienThoai.setText("");
        txtMaSinhVien.setEditable(true);
        tblSinhVien.clearSelection();
        txtMaSinhVien.requestFocusInWindow();
    }

    private void thongBao(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void thongBaoLoi(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SinhVienForm().setVisible(true));
    }
}
