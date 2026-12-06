package com.carrental.dao;

import com.carrental.model.CarImage;
import com.carrental.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CarImageDAO {
    public List<CarImage> getImagesByCarId(int carId) {
        List<CarImage> images = new ArrayList<>();
        String sql = "SELECT id, car_id, image_url, display_order "
                   + "FROM car_images WHERE car_id = ? ORDER BY display_order ASC, id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, carId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CarImage image = new CarImage();
                    image.setId(rs.getInt("id"));
                    image.setCarId(rs.getInt("car_id"));
                    image.setImageUrl(rs.getString("image_url"));
                    image.setDisplayOrder(rs.getInt("display_order"));
                    images.add(image);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return images;
    }
}
