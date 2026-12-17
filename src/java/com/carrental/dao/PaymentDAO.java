package com.carrental.dao;

import com.carrental.model.Payment;
import com.carrental.model.Rental;
import com.carrental.util.DBConnection;
import java.sql.*;
import java.util.*;

public class PaymentDAO {

    /**
     * Tạo đơn thuê + giao dịch thanh toán trong cùng 1 transaction.
     * - Chặn đặt trùng xe/ngày (kiểm tra trong transaction + FOR UPDATE).
     * - Chặn tạo đơn thanh toán trùng: nếu đã có payment pending cho cùng rental thì không tạo lại.
     * - Phân biệt rõ:
     *   + Trạng thái đơn thuê (rentals.status): pending | paid | confirmed | completed | cancelled
     *   + Trạng thái thanh toán (payments.status): pending | success | failed
     */
    public int createRentalAndPayment(Rental rental) throws SQLException {
        return createRentalAndPayment(rental, 1);
    }

    /**
     * @param needUnits số chỗ còn cần giữ cho lần gọi này (thường = số xe còn lại trong batch)
     */
    public int createRentalAndPayment(Rental rental, int needUnits) throws SQLException {
        if (needUnits < 1) needUnits = 1;
        String rentalSql = "INSERT INTO rentals(user_id,car_id,start_date,end_date,total_price,payment_method,status) VALUES(?,?,?,?,?,?,?)";
        String paymentSql = "INSERT INTO payments(rental_id,user_id,amount,payment_method,transaction_code,status) VALUES(?,?,?,?,?,'pending')";

        RentalDAO rentalDAO = new RentalDAO();

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                // 1. Khóa và kiểm tra còn đủ chỗ (tối đa Car.MAX_UNITS)
                if (rentalDAO.isCarBooked(c, rental.getCarId(), rental.getStartDate(), rental.getEndDate(), needUnits)) {
                    c.rollback();
                    throw new SQLException("NOT_ENOUGH_UNITS");
                }

                // 2. Tạo đơn thuê
                int rentalId;
                try (PreparedStatement ps = c.prepareStatement(rentalSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, rental.getUserId());
                    ps.setInt(2, rental.getCarId());
                    ps.setDate(3, rental.getStartDate());
                    ps.setDate(4, rental.getEndDate());
                    ps.setLong(5, rental.getTotalPrice());
                    ps.setString(6, rental.getPaymentMethod());
                    ps.setString(7, "pending");
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Khong tao duoc don thue");
                        }
                        rentalId = rs.getInt(1);
                    }
                }

                // 3. Tạo giao dịch thanh toán
                try (PreparedStatement ps = c.prepareStatement(paymentSql)) {
                    ps.setInt(1, rentalId);
                    ps.setInt(2, rental.getUserId());
                    ps.setLong(3, rental.getTotalPrice());
                    ps.setString(4, rental.getPaymentMethod());
                    ps.setString(5, "CR" + rentalId + "-" + System.currentTimeMillis());
                    ps.executeUpdate();
                }

                c.commit();
                return rentalId;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public Payment getByRentalAndUser(int rentalId, int userId) {
        String sql = baseSql() + " WHERE p.rental_id=? AND p.user_id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, rentalId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Payment getByRentalIdAdmin(int rentalId) {
        String sql = baseSql() + " WHERE p.rental_id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, rentalId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Payment getByIdAndUser(int paymentId, int userId) {
        String sql = baseSql() + " WHERE p.id=? AND p.user_id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Payment> getByUser(int userId) {
        return query(baseSql() + " WHERE p.user_id=? ORDER BY p.created_at DESC", userId);
    }

    public List<Payment> getAll() {
        return query(baseSql() + " ORDER BY p.created_at DESC", null);
    }

    private List<Payment> query(String sql, Integer userId) {
        List<Payment> out = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId != null) ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return out;
    }

    /**
     * Chỉ cập nhật giao dịch đang pending.
     * Request lặp lại không thể thanh toán hai lần (chống tạo/đẩy trạng thái thanh toán trùng).
     * Khi thành công: payments.status = success, rentals.status = paid (phân biệt rõ 2 trạng thái).
     */
    public boolean completeMockPayment(int paymentId, int userId, boolean success) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int rentalId;
                String status;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT rental_id, status FROM payments WHERE id=? AND user_id=? FOR UPDATE")) {
                    ps.setInt(1, paymentId);
                    ps.setInt(2, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Khong tim thay giao dich");
                        rentalId = rs.getInt(1);
                        status = rs.getString(2);
                    }
                }
                // Đã xử lý rồi → không cho thanh toán lại
                if (!"pending".equals(status)) {
                    c.rollback();
                    return false;
                }
                String newPaymentStatus = success ? "success" : "failed";
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE payments SET status=?, paid_at=? WHERE id=? AND status='pending'")) {
                    ps.setString(1, newPaymentStatus);
                    if (success) {
                        ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
                    } else {
                        ps.setNull(2, Types.TIMESTAMP);
                    }
                    ps.setInt(3, paymentId);
                    int updated = ps.executeUpdate();
                    if (updated == 0) {
                        // Race: đã bị cập nhật bởi request khác
                        c.rollback();
                        return false;
                    }
                }
                // Cập nhật trạng thái ĐƠN THUÊ (không phải trạng thái thanh toán)
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE rentals SET status=? WHERE id=?")) {
                    // success → paid (đã thanh toán, chờ xác nhận/nhận xe)
                    // failed  → giữ pending để user có thể thử lại hoặc admin xử lý
                    ps.setString(1, success ? "paid" : "pending");
                    ps.setInt(2, rentalId);
                    ps.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    /**
     * Admin xác nhận tiền mặt đã thu tại quầy.
     * Chỉ áp dụng payment_method = TienMat và status = pending.
     */
    public boolean markCashPaid(int paymentId) throws SQLException {
        String sql = "UPDATE payments SET status='success', paid_at=CURRENT_TIMESTAMP "
                + "WHERE id=? AND status='pending' AND payment_method='TienMat'";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, paymentId);
                int n = ps.executeUpdate();
                if (n > 0) {
                    try (PreparedStatement up = c.prepareStatement(
                            "UPDATE rentals SET status='paid' WHERE id=(SELECT rental_id FROM payments WHERE id=?)")) {
                        up.setInt(1, paymentId);
                        up.executeUpdate();
                    }
                }
                c.commit();
                return n > 0;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    private String baseSql() {
        return "SELECT p.*, u.fullname AS customer_name, c.name AS car_name, r.status AS rental_status "
                + "FROM payments p "
                + "JOIN users u ON p.user_id = u.id "
                + "JOIN rentals r ON p.rental_id = r.id "
                + "JOIN cars c ON r.car_id = c.id";
    }

    private Payment map(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setRentalId(rs.getInt("rental_id"));
        p.setUserId(rs.getInt("user_id"));
        p.setAmount(rs.getLong("amount"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setTransactionCode(rs.getString("transaction_code"));
        p.setStatus(rs.getString("status"));
        p.setCustomerName(rs.getString("customer_name"));
        p.setCarName(rs.getString("car_name"));
        p.setRentalStatus(rs.getString("rental_status"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setPaidAt(rs.getTimestamp("paid_at"));
        return p;
    }
}
