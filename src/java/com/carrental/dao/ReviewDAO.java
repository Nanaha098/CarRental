
package com.carrental.dao;

import com.carrental.model.Review;
import com.carrental.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    public List<Review> getReviewsByCarId(int carId) {

        List<Review> list = new ArrayList<>();

        String sql = "SELECT r.*, u.fullname "
                   + "FROM car_reviews r "
                   + "JOIN users u ON r.user_id = u.id "
                   + "WHERE r.car_id = ? "
                   + "ORDER BY r.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, carId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Review review = new Review();

                    review.setId(rs.getInt("id"));
                    review.setCarId(rs.getInt("car_id"));
                    review.setUserId(rs.getInt("user_id"));
                    review.setRentalId(rs.getInt("rental_id"));
                    review.setRating(rs.getInt("rating"));
                    review.setComment(rs.getString("comment"));
                    review.setFullname(rs.getString("fullname"));
                    review.setCreatedAt(
                        rs.getTimestamp("created_at")
                    );

                    list.add(review);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public double getAverageRating(int carId) {

        String sql = "SELECT COALESCE(AVG(rating), 0) "
                   + "FROM car_reviews WHERE car_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, carId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int countReviews(int carId) {

        String sql = "SELECT COUNT(*) FROM car_reviews "
                   + "WHERE car_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, carId);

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

    public boolean canReview(int rentalId, int userId, int carId) {

        String sql = "SELECT id FROM rentals "
                   + "WHERE id = ? "
                   + "AND user_id = ? "
                   + "AND car_id = ? "
                   + "AND status = 'completed' "
                   + "AND NOT EXISTS ("
                   + "SELECT 1 FROM car_reviews "
                   + "WHERE rental_id = rentals.id)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, rentalId);
            ps.setInt(2, userId);
            ps.setInt(3, carId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean addReview(Review review) {

        String sql = "INSERT INTO car_reviews "
                   + "(car_id, user_id, rental_id, rating, comment) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, review.getCarId());
            ps.setInt(2, review.getUserId());
            ps.setInt(3, review.getRentalId());
            ps.setInt(4, review.getRating());
            ps.setString(5, review.getComment());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
