
package com.carrental.dao;

import com.carrental.model.CartItem;
import com.carrental.model.Car;
import com.carrental.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    public boolean addItem(int userId, int carId,
                           Date startDate, Date endDate) {

        String sql = "INSERT INTO cart_items "
                   + "(user_id, car_id, start_date, end_date) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, carId);
            ps.setDate(3, startDate);
            ps.setDate(4, endDate);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public List<CartItem> getCartByUser(int userId) {

        List<CartItem> list = new ArrayList<>();

        String sql = "SELECT ci.*, "
                   + "c.name, c.brand, c.image, "
                   + "c.price_per_day, c.status "
                   + "FROM cart_items ci "
                   + "JOIN cars c ON ci.car_id = c.id "
                   + "WHERE ci.user_id = ? "
                   + "ORDER BY ci.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    CartItem item = new CartItem();

                    item.setId(rs.getInt("id"));
                    item.setUserId(rs.getInt("user_id"));
                    item.setCarId(rs.getInt("car_id"));
                    item.setStartDate(
                        rs.getDate("start_date").toLocalDate()
                    );
                    item.setEndDate(
                        rs.getDate("end_date").toLocalDate()
                    );

                    Car car = new Car();
                    car.setId(item.getCarId());
                    car.setName(rs.getString("name"));
                    car.setBrand(rs.getString("brand"));
                    car.setImage(rs.getString("image"));
                    car.setPricePerDay(
                        rs.getLong("price_per_day")
                    );
                    car.setStatus(rs.getString("status"));

                    item.setCar(car);
                    list.add(item);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean removeItem(int itemId, int userId) {

        String sql = "DELETE FROM cart_items "
                   + "WHERE id = ? AND user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, itemId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean belongsToUser(int itemId, int userId) {

        String sql = "SELECT id FROM cart_items "
                   + "WHERE id = ? AND user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, itemId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
