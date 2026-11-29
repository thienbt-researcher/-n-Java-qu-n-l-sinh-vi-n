package com.quanlysinhvien.dao;

import com.quanlysinhvien.database.DatabaseConnection;
import com.quanlysinhvien.model.SinhVien;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SinhVienDAO {
    public boolean them(SinhVien sinhVien) throws SQLException {
        String sql = "INSERT INTO SinhVien "
                + "(MaSinhVien, HoTen, NgaySinh, GioiTinh, Email, SoDienThoai) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, sinhVien.getMaSinhVien());
            statement.setString(2, sinhVien.getHoTen());

            if (sinhVien.getNgaySinh() == null) {
                statement.setNull(3, java.sql.Types.DATE);
            } else {
                statement.setDate(3, Date.valueOf(sinhVien.getNgaySinh()));
            }

            statement.setString(4, sinhVien.getGioiTinh());
            statement.setString(5, sinhVien.getEmail());
            statement.setString(6, sinhVien.getSoDienThoai());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean sua(SinhVien sinhVien) throws SQLException {
        String sql = "UPDATE SinhVien SET HoTen = ?, NgaySinh = ?, GioiTinh = ?, "
                + "Email = ?, SoDienThoai = ? WHERE MaSinhVien = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, sinhVien.getHoTen());

            if (sinhVien.getNgaySinh() == null) {
                statement.setNull(2, java.sql.Types.DATE);
            } else {
                statement.setDate(2, Date.valueOf(sinhVien.getNgaySinh()));
            }

            statement.setString(3, sinhVien.getGioiTinh());
            statement.setString(4, sinhVien.getEmail());
            statement.setString(5, sinhVien.getSoDienThoai());
            statement.setString(6, sinhVien.getMaSinhVien());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maSinhVien) throws SQLException {
        String sql = "DELETE FROM SinhVien WHERE MaSinhVien = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maSinhVien);
            return statement.executeUpdate() > 0;
        }
    }

    public List<SinhVien> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT MaSinhVien, HoTen, NgaySinh, GioiTinh, Email, SoDienThoai "
                + "FROM SinhVien "
                + "WHERE MaSinhVien LIKE ? OR HoTen LIKE ? "
                + "ORDER BY MaSinhVien";
        String mauTimKiem = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, mauTimKiem);
            statement.setString(2, mauTimKiem);

            try (ResultSet resultSet = statement.executeQuery()) {
                return docDanhSach(resultSet);
            }
        }
    }

    public List<SinhVien> layTatCa() throws SQLException {
        String sql = "SELECT MaSinhVien, HoTen, NgaySinh, GioiTinh, Email, SoDienThoai "
                + "FROM SinhVien ORDER BY MaSinhVien";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return docDanhSach(resultSet);
        }
    }

    private List<SinhVien> docDanhSach(ResultSet resultSet) throws SQLException {
        List<SinhVien> danhSach = new ArrayList<>();

        while (resultSet.next()) {
            Date ngaySinhSql = resultSet.getDate("NgaySinh");
            SinhVien sinhVien = new SinhVien(
                    resultSet.getString("MaSinhVien"),
                    resultSet.getString("HoTen"),
                    ngaySinhSql == null ? null : ngaySinhSql.toLocalDate(),
                    resultSet.getString("GioiTinh"),
                    resultSet.getString("Email"),
                    resultSet.getString("SoDienThoai")
            );
            danhSach.add(sinhVien);
        }

        return danhSach;
    }
}
