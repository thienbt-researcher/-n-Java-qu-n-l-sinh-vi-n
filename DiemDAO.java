package com.quanlysinhvien.dao;

import com.quanlysinhvien.database.DatabaseConnection;
import com.quanlysinhvien.model.Diem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DiemDAO {
    public boolean them(Diem diem) throws SQLException {
        String sql = "INSERT INTO Diem (MaSinhVien, MaMonHoc, DiemSo) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, diem.getMaSinhVien());
            statement.setString(2, diem.getMaMonHoc());
            statement.setBigDecimal(3, diem.getDiemSo());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean sua(Diem diem) throws SQLException {
        String sql = "UPDATE Diem SET DiemSo = ? WHERE MaSinhVien = ? AND MaMonHoc = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, diem.getDiemSo());
            statement.setString(2, diem.getMaSinhVien());
            statement.setString(3, diem.getMaMonHoc());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maSinhVien, String maMonHoc) throws SQLException {
        String sql = "DELETE FROM Diem WHERE MaSinhVien = ? AND MaMonHoc = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maSinhVien);
            statement.setString(2, maMonHoc);
            return statement.executeUpdate() > 0;
        }
    }

    public List<Diem> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT d.MaSinhVien, d.MaMonHoc, d.DiemSo "
                + "FROM Diem d "
                + "JOIN SinhVien sv ON sv.MaSinhVien = d.MaSinhVien "
                + "JOIN MonHoc mh ON mh.MaMonHoc = d.MaMonHoc "
                + "WHERE sv.MaSinhVien LIKE ? OR sv.HoTen LIKE ? OR mh.TenMonHoc LIKE ? "
                + "ORDER BY sv.MaSinhVien, mh.MaMonHoc";
        String mauTimKiem = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, mauTimKiem);
            statement.setString(2, mauTimKiem);
            statement.setString(3, mauTimKiem);

            try (ResultSet resultSet = statement.executeQuery()) {
                return docDanhSach(resultSet);
            }
        }
    }

    public List<Diem> layTatCa() throws SQLException {
        String sql = "SELECT MaSinhVien, MaMonHoc, DiemSo FROM Diem "
                + "ORDER BY MaSinhVien, MaMonHoc";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return docDanhSach(resultSet);
        }
    }

    private List<Diem> docDanhSach(ResultSet resultSet) throws SQLException {
        List<Diem> danhSach = new ArrayList<>();

        while (resultSet.next()) {
            danhSach.add(new Diem(
                    resultSet.getString("MaSinhVien"),
                    resultSet.getString("MaMonHoc"),
                    resultSet.getBigDecimal("DiemSo")
            ));
        }

        return danhSach;
    }
}
