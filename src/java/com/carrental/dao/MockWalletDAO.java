
package com.carrental.dao;

import com.carrental.util.DBConnection;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

public class MockWalletDAO {

    /**
     * Kết quả trả về:
     * SUCCESS             : Thanh toán thành công
     * INVALID_ACCOUNT     : Sai số điện thoại hoặc PIN
     * WALLET_LOCKED       : Ví đang bị khóa
     * INSUFFICIENT_BALANCE: Không đủ số dư
     * ALREADY_PROCESSED   : Giao dịch đã được xử lý
     * NOT_FOUND           : Không tìm thấy giao dịch
     * INVALID_PAYMENT     : Phương thức thanh toán không hợp lệ
     * ERROR               : Lỗi hệ thống
     */
    public String pay(
            int paymentId,
            int userId,
            String phone,
            String pin
    ) {

        if (phone == null || pin == null
                || phone.trim().isEmpty()
                || pin.trim().isEmpty()) {
            return "INVALID_ACCOUNT";
        }

        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int rentalId;
            BigDecimal amount;
            String paymentStatus;
            String paymentMethod;

            // 1. Khóa giao dịch thanh toán để tránh xử lý đồng thời.
            String paymentSql =
                    "SELECT rental_id, amount, status, payment_method "
                    + "FROM payments "
                    + "WHERE id = ? AND user_id = ? "
                    + "FOR UPDATE";

            try (PreparedStatement ps =
                    conn.prepareStatement(paymentSql)) {

                ps.setInt(1, paymentId);
                ps.setInt(2, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        conn.rollback();
                        return "NOT_FOUND";
                    }

                    rentalId = rs.getInt("rental_id");
                    amount = rs.getBigDecimal("amount");
                    paymentStatus = rs.getString("status");
                    paymentMethod = rs.getString("payment_method");
                }
            }

            // 2. Chỉ cho phép thanh toán giao dịch pending.
            if (!"pending".equalsIgnoreCase(paymentStatus)) {
                conn.rollback();
                return "ALREADY_PROCESSED";
            }

            // 3. Chỉ áp dụng ví ảo cho MoMo và VNPay.
            if (!"MoMo".equalsIgnoreCase(paymentMethod)
                    && !"VNPay".equalsIgnoreCase(paymentMethod)) {
                conn.rollback();
                return "INVALID_PAYMENT";
            }

            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                conn.rollback();
                return "ERROR";
            }

            // 4. Khóa tài khoản ví.
            int walletId;
            String storedPinHash;
            BigDecimal balance;
            String walletStatus;

            String walletSql =
                    "SELECT id, pin_hash, balance, status "
                    + "FROM mock_wallets "
                    + "WHERE phone = ? "
                    + "FOR UPDATE";

            try (PreparedStatement ps =
                    conn.prepareStatement(walletSql)) {

                ps.setString(1, phone.trim());

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        conn.rollback();
                        return "INVALID_ACCOUNT";
                    }

                    walletId = rs.getInt("id");
                    storedPinHash = rs.getString("pin_hash");
                    balance = rs.getBigDecimal("balance");
                    walletStatus = rs.getString("status");
                }
            }

            // 5. Kiểm tra trạng thái ví.
            if (!"active".equalsIgnoreCase(walletStatus)) {
                conn.rollback();
                return "WALLET_LOCKED";
            }

            // 6. Kiểm tra mã PIN.
            String inputPinHash = sha256(pin.trim());

            if (storedPinHash == null
                    || !constantTimeEquals(storedPinHash, inputPinHash)) {
                conn.rollback();
                return "INVALID_ACCOUNT";
            }

            // 7. Kiểm tra số dư.
            if (balance == null || balance.compareTo(amount) < 0) {
                conn.rollback();
                return "INSUFFICIENT_BALANCE";
            }

            // 8. Trừ tiền trong ví.
            String debitSql =
                    "UPDATE mock_wallets "
                    + "SET balance = balance - ? "
                    + "WHERE id = ? AND status = 'active' "
                    + "AND balance >= ?";

            try (PreparedStatement ps =
                    conn.prepareStatement(debitSql)) {

                ps.setBigDecimal(1, amount);
                ps.setInt(2, walletId);
                ps.setBigDecimal(3, amount);

                if (ps.executeUpdate() != 1) {
                    conn.rollback();
                    return "INSUFFICIENT_BALANCE";
                }
            }

            // 9. Cập nhật trạng thái thanh toán.
            String updatePaymentSql =
                    "UPDATE payments "
                    + "SET status = 'success', paid_at = CURRENT_TIMESTAMP "
                    + "WHERE id = ? AND user_id = ? AND status = 'pending'";

            try (PreparedStatement ps =
                    conn.prepareStatement(updatePaymentSql)) {

                ps.setInt(1, paymentId);
                ps.setInt(2, userId);

                if (ps.executeUpdate() != 1) {
                    conn.rollback();
                    return "ALREADY_PROCESSED";
                }
            }

            // 10. Cập nhật trạng thái đơn thuê.
            String updateRentalSql =
                    "UPDATE rentals SET status = 'paid' WHERE id = ?";

            try (PreparedStatement ps =
                    conn.prepareStatement(updateRentalSql)) {

                ps.setInt(1, rentalId);

                if (ps.executeUpdate() != 1) {
                    throw new SQLException(
                            "Khong cap nhat duoc trang thai don thue."
                    );
                }
            }

            // 11. Lưu lịch sử trừ tiền.
            String transactionSql =
                    "INSERT INTO mock_wallet_transactions "
                    + "(wallet_id, payment_id, amount, transaction_type) "
                    + "VALUES (?, ?, ?, 'debit')";

            try (PreparedStatement ps =
                    conn.prepareStatement(transactionSql)) {

                ps.setInt(1, walletId);
                ps.setInt(2, paymentId);
                ps.setBigDecimal(3, amount);
                ps.executeUpdate();
            }

            // 12. Hoàn tất toàn bộ giao dịch.
            conn.commit();

            return "SUCCESS";

        } catch (SQLException e) {

            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            e.printStackTrace();
            return "ERROR";

        } finally {

            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Mã hóa PIN bằng SHA-256.
     * PIN trong database phải được lưu dưới dạng SHA-256.
     */
    private String sha256(String value) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder hex = new StringBuilder();

            for (byte b : hash) {
                hex.append(String.format("%02x", b & 0xff));
            }

            return hex.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Khong ho tro SHA-256", e
            );
        }
    }

    /**
     * So sánh hash theo cách hạn chế rò rỉ thông tin qua thời gian.
     */
    private boolean constantTimeEquals(String a, String b) {

        if (a == null || b == null) {
            return false;
        }

        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8)
        );
    }
}
