package com.carrental.dao;

import com.carrental.model.Car;
import com.carrental.model.Rental;
import com.carrental.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RentalDAO {

    /**
     * Đếm số đơn thuê đang chiếm chỗ (không cancelled) giao nhau khoảng ngày.
     * Mỗi loại xe tối đa Car.MAX_UNITS = 5 chỗ.
     */
    public int countActiveBookings(int carId, Date startDate, Date endDate) {
        String sql = "SELECT COUNT(*) FROM rentals "
                + "WHERE car_id = ? "
                + "AND status <> 'cancelled' "
                + "AND start_date < ? AND end_date > ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, carId);
            ps.setDate(2, endDate);
            ps.setDate(3, startDate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Car.MAX_UNITS; // an toàn: coi như hết chỗ
        }
        return 0;
    }

    public int countActiveBookings(Connection conn, int carId, Date startDate, Date endDate) throws SQLException {
        String sql = "SELECT COUNT(*) FROM rentals "
                + "WHERE car_id = ? "
                + "AND status <> 'cancelled' "
                + "AND start_date < ? AND end_date > ? "
                + "FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, carId);
            ps.setDate(2, endDate);
            ps.setDate(3, startDate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    /** Số chỗ còn lại trong khoảng ngày (0..MAX_UNITS). */
    public int getRemainingUnits(int carId, Date startDate, Date endDate) {
        int used = countActiveBookings(carId, startDate, endDate);
        int remaining = Car.MAX_UNITS - used;
        return Math.max(0, remaining);
    }

    public int getRemainingUnits(Connection conn, int carId, Date startDate, Date endDate) throws SQLException {
        int used = countActiveBookings(conn, carId, startDate, endDate);
        return Math.max(0, Car.MAX_UNITS - used);
    }

    /**
     * Số chỗ còn lại "hiện tại" (đơn đang chiếm tới tương lai: end_date > hôm nay).
     * Dùng hiển thị trang chủ / chi tiết xe.
     */
    public int getCurrentRemainingUnits(int carId) {
        String sql = "SELECT COUNT(*) FROM rentals "
                + "WHERE car_id = ? "
                + "AND status <> 'cancelled' "
                + "AND end_date > CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, carId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Math.max(0, Car.MAX_UNITS - rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Car.MAX_UNITS;
    }

    /**
     * Xe "hết chỗ" nếu số đơn đang chiếm >= MAX_UNITS trong khoảng ngày.
     * quantity: số xe muốn đặt thêm.
     */
    public boolean isCarBooked(int carId, Date startDate, Date endDate) {
        return isCarBooked(carId, startDate, endDate, 1);
    }

    public boolean isCarBooked(int carId, Date startDate, Date endDate, int quantity) {
        if (quantity < 1) quantity = 1;
        return getRemainingUnits(carId, startDate, endDate) < quantity;
    }

    public boolean isCarBooked(Connection conn, int carId, Date startDate, Date endDate) throws SQLException {
        return isCarBooked(conn, carId, startDate, endDate, 1);
    }

    public boolean isCarBooked(Connection conn, int carId, Date startDate, Date endDate, int quantity) throws SQLException {
        if (quantity < 1) quantity = 1;
        return getRemainingUnits(conn, carId, startDate, endDate) < quantity;
    }

    public boolean createRental(Rental rental) {
        String sql = "INSERT INTO rentals (user_id, car_id, start_date, end_date, total_price, payment_method, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, rental.getUserId());
            ps.setInt(2, rental.getCarId());
            ps.setDate(3, rental.getStartDate());
            ps.setDate(4, rental.getEndDate());
            ps.setLong(5, rental.getTotalPrice());
            ps.setString(6, rental.getPaymentMethod());
            ps.setString(7, rental.getStatus() != null ? rental.getStatus() : "pending");
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Rental> getRentalsByUserId(int userId) {
        List<Rental> list = new ArrayList<>();
        String sql = "SELECT r.*, c.name AS car_name, c.image AS car_image " +
                     "FROM rentals r JOIN cars c ON r.car_id = c.id " +
                     "WHERE r.user_id = ? ORDER BY r.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRental(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Rental> getAllRentals() {
        List<Rental> list = new ArrayList<>();
        String sql = "SELECT r.*, u.fullname AS user_fullname, c.name AS car_name, c.image AS car_image " +
                     "FROM rentals r " +
                     "JOIN users u ON r.user_id = u.id " +
                     "JOIN cars c ON r.car_id = c.id " +
                     "ORDER BY r.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Rental rental = mapRental(rs);
                rental.setUserFullname(rs.getString("user_fullname"));
                list.add(rental);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateStatus(int rentalId, String status) {
        String sql = "UPDATE rentals SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, status);
            ps.setInt(2, rentalId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int countRentals() {
        String sql = "SELECT COUNT(*) FROM rentals";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public long getTotalRevenue() {
        // Doanh thu chỉ tính đơn thuê đã thanh toán / hoàn thành (trạng thái đơn thuê)
        String sql = "SELECT COALESCE(SUM(total_price), 0) FROM rentals WHERE status IN ('paid', 'confirmed', 'completed')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Rental mapRental(ResultSet rs) throws SQLException {
        Rental rental = new Rental();
        rental.setId(rs.getInt("id"));
        rental.setUserId(rs.getInt("user_id"));
        rental.setCarId(rs.getInt("car_id"));
        rental.setStartDate(rs.getDate("start_date"));
        rental.setEndDate(rs.getDate("end_date"));
        rental.setTotalPrice(rs.getLong("total_price"));
        rental.setPaymentMethod(rs.getString("payment_method"));
        rental.setStatus(rs.getString("status"));
        rental.setCreatedAt(rs.getTimestamp("created_at"));
        
        // Các trường join (có thể null)
        try {
            rental.setCarName(rs.getString("car_name"));
            rental.setCarImage(rs.getString("car_image"));
        } catch (SQLException ignored) {}
        
        return rental;
    }
}
