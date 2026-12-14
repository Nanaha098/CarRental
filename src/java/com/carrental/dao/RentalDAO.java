package com.carrental.dao;

import com.carrental.model.Rental;
import com.carrental.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RentalDAO {

    /**
     * Kiểm tra xe đã bị đặt trùng khoảng ngày hay chưa.
     * Coi là trùng nếu tồn tại đơn thuê KHÔNG bị hủy (status != 'cancelled')
     * và khoảng ngày giao nhau.
     * Quy ước: end_date là ngày trả xe, xe có thể được đặt lại từ end_date trở đi
     * (overlap: existing.start < newEnd AND existing.end > newStart).
     */
    public boolean isCarBooked(int carId, Date startDate, Date endDate) {
        String sql = "SELECT COUNT(*) FROM rentals "
                + "WHERE car_id = ? "
                + "AND status <> 'cancelled' "
                + "AND start_date < ? AND end_date > ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, carId);
            ps.setDate(2, endDate);   // existing.start < newEnd
            ps.setDate(3, startDate); // existing.end > newStart
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // An toàn: lỗi DB thì coi như đã bị đặt để tránh double-book
            return true;
        }
        return false;
    }

    /**
     * Kiểm tra trong cùng Connection (dùng trong transaction) + FOR UPDATE để chống race condition.
     */
    public boolean isCarBooked(Connection conn, int carId, Date startDate, Date endDate) throws SQLException {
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
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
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
