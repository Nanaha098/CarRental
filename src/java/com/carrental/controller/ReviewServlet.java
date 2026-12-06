
package com.carrental.controller;

import com.carrental.dao.ReviewDAO;
import com.carrental.model.Review;
import com.carrental.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/review")
public class ReviewServlet extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        User user = session == null
                ? null
                : (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        try {

            int carId = Integer.parseInt(
                request.getParameter("carId")
            );

            int rentalId = Integer.parseInt(
                request.getParameter("rentalId")
            );

            int rating = Integer.parseInt(
                request.getParameter("rating")
            );

            String comment = request.getParameter("comment");

            if (rating < 1 || rating > 5
                    || comment == null
                    || comment.trim().isEmpty()
                    || comment.length() > 2000) {

                response.sendError(400, "Đánh giá không hợp lệ");
                return;
            }

            if (!reviewDAO.canReview(
                    rentalId, user.getId(), carId)) {

                response.sendError(
                    403, "Bạn không đủ điều kiện đánh giá xe này"
                );
                return;
            }

            Review review = new Review();

            review.setCarId(carId);
            review.setUserId(user.getId());
            review.setRentalId(rentalId);
            review.setRating(rating);
            review.setComment(comment.trim());

            if (reviewDAO.addReview(review)) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/car-detail?id=" + carId
                );

            } else {

                response.sendError(
                    500, "Không thể gửi đánh giá"
                );
            }

        } catch (NumberFormatException e) {

            response.sendError(400, "Dữ liệu không hợp lệ");

        }
    }
}
