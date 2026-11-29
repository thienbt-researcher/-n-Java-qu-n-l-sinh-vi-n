package com.quanlysinhvien.dao;

import com.quanlysinhvien.database.DatabaseConnection;
import com.quanlysinhvien.model.MonHoc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MonHocDAO {
    public boolean them(MonHoc monHoc) throws SQLException {
        String sql = "INSERT INTO MonHoc (MaMonHoc, TenMonHoc, SoTinChi) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, monHoc.getMaMonHoc());
            statement.setString(2, monHoc.getTenMonHoc());
            statement.setInt(3, monHoc.getSoTinChi());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean sua(MonHoc monHoc) throws SQLException {
        String sql = "UPDATE MonHoc SET TenMonHoc = ?, SoTinChi = ? WHERE MaMonHoc = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, monHoc.getTenMonHoc());
            statement.setInt(2, monHoc.getSoTinChi());
            statement.setString(3, monHoc.getMaMonHoc());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maMonHoc) throws SQLException {
        String sql = "DELETE FROM MonHoc WHERE MaMonHoc = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maMonHoc);
            return statement.executeUpdate() > 0;
        }
    }

    public List<MonHoc> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT MaMonHoc, TenMonHoc, SoTinChi FROM MonHoc "
                + "WHERE MaMonHoc LIKE ? OR TenMonHoc LIKE ? ORDER BY MaMonHoc";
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

    public List<MonHoc> layTatCa() throws SQLException {
        String sql = "SELECT MaMonHoc, TenMonHoc, SoTinChi FROM MonHoc ORDER BY MaMonHoc";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return docDanhSach(resultSet);
        }
    }

    private List<MonHoc> docDanhSach(ResultSet resultSet) throws SQLException {
        List<MonHoc> danhSach = new ArrayList<>();

        while (resultSet.next()) {
            danhSach.add(new MonHoc(
                    resultSet.getString("MaMonHoc"),
                    resultSet.getString("TenMonHoc"),
                    resultSet.getInt("SoTinChi")
            ));
        }

        return danhSach;
    }
}
