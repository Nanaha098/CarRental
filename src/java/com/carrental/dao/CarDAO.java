package com.carrental.dao;

import com.carrental.model.Car;
import com.carrental.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarDAO {

    public List<Car> getAllAvailableCars() {
        List<Car> list = new ArrayList<>();
        String sql = "SELECT * FROM cars WHERE status = 'available' ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapCar(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Car> getAllCars() {
        List<Car> list = new ArrayList<>();
        String sql = "SELECT * FROM cars ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapCar(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 1. Đếm tổng số xe khả dụng khớp từ khóa và loại xe (dùng cho phân trang)
    public int countSearchCars(String keyword, String type) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM cars WHERE status = 'available'");

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (name LIKE ? OR brand LIKE ?)");
        }
        if (type != null && !type.trim().isEmpty() && !"all".equalsIgnoreCase(type.trim())) {
            sql.append(" AND type = ?");
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String like = "%" + keyword.trim() + "%";
                ps.setString(index++, like);
                ps.setString(index++, like);
            }
            if (type != null && !type.trim().isEmpty() && !"all".equalsIgnoreCase(type.trim())) {
                ps.setString(index, type.trim());
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 2. Lấy danh sách xe khả dụng theo từ khóa, loại xe và trang hiện tại (LIMIT)
    public List<Car> searchCarsByPage(String keyword, String type, int offset, int limit) {
        List<Car> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM cars WHERE status = 'available'");

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (name LIKE ? OR brand LIKE ?)");
        }
        if (type != null && !type.trim().isEmpty() && !"all".equalsIgnoreCase(type.trim())) {
            sql.append(" AND type = ?");
        }

        sql.append(" ORDER BY id DESC LIMIT ?, ?");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String like = "%" + keyword.trim() + "%";
                ps.setString(index++, like);
                ps.setString(index++, like);
            }
            if (type != null && !type.trim().isEmpty() && !"all".equalsIgnoreCase(type.trim())) {
                ps.setString(index++, type.trim());
            }

            ps.setInt(index++, offset);
            ps.setInt(index, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapCar(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Car getCarById(int id) {
        String sql = "SELECT * FROM cars WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapCar(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Car> searchCars(String keyword, String type) {
        List<Car> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM cars WHERE status = 'available'");

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (name LIKE ? OR brand LIKE ?)");
        }
        if (type != null && !type.trim().isEmpty() && !type.equals("all")) {
            sql.append(" AND type = ?");
        }
        sql.append(" ORDER BY price_per_day ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String like = "%" + keyword.trim() + "%";
                ps.setString(index++, like);
                ps.setString(index++, like);
            }
            if (type != null && !type.trim().isEmpty() && !type.equals("all")) {
                ps.setString(index, type);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapCar(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addCar(Car car) {
        String sql = "INSERT INTO cars (name, brand, type, seats, price_per_day, description, image, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, car.getName());
            ps.setString(2, car.getBrand());
            ps.setString(3, car.getType());
            ps.setInt(4, car.getSeats());
            ps.setLong(5, car.getPricePerDay());
            ps.setString(6, car.getDescription());
            ps.setString(7, car.getImage() != null ? car.getImage() : "default-car.jpg");
            ps.setString(8, car.getStatus() != null ? car.getStatus() : "available");

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateCar(Car car) {
        String sql = "UPDATE cars SET name=?, brand=?, type=?, seats=?, price_per_day=?, description=?, image=?, status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, car.getName());
            ps.setString(2, car.getBrand());
            ps.setString(3, car.getType());
            ps.setInt(4, car.getSeats());
            ps.setLong(5, car.getPricePerDay());
            ps.setString(6, car.getDescription());
            ps.setString(7, car.getImage());
            ps.setString(8, car.getStatus());
            ps.setInt(9, car.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteCar(int id) {
        String sql = "DELETE FROM cars WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int countCars() {
        String sql = "SELECT COUNT(*) FROM cars";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Car mapCar(ResultSet rs) throws SQLException {
        Car car = new Car();
        car.setId(rs.getInt("id"));
        car.setName(rs.getString("name"));
        car.setBrand(rs.getString("brand"));
        car.setType(rs.getString("type"));
        car.setSeats(rs.getInt("seats"));
        car.setPricePerDay(rs.getLong("price_per_day"));
        car.setDescription(rs.getString("description"));
        car.setImage(rs.getString("image"));
        car.setStatus(rs.getString("status"));
        car.setCreatedAt(rs.getTimestamp("created_at"));
        return car;
    }
}