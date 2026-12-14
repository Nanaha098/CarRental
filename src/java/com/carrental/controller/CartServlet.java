
package com.carrental.controller;

import com.carrental.dao.CartDAO;
import com.carrental.model.CartItem;
import com.carrental.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private final CartDAO cartDAO = new CartDAO();

    @Override
    protected void doGet(HttpServletRequest request,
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

        String action = request.getParameter("action");

        if ("remove".equals(action)) {
            try {
                int id = Integer.parseInt(
                    request.getParameter("id")
                );

                cartDAO.removeItem(id, user.getId());

            } catch (Exception e) {
                e.printStackTrace();
            }

            response.sendRedirect(
                request.getContextPath() + "/cart"
            );
            return;
        }

        List<CartItem> items =
                cartDAO.getCartByUser(user.getId());

        request.setAttribute("cartItems", items);

        request.getRequestDispatcher("/cart.jsp")
               .forward(request, response);
    }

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

            LocalDate start = LocalDate.parse(
                request.getParameter("startDate")
            );

            LocalDate end = LocalDate.parse(
                request.getParameter("endDate")
            );

            if (!end.isAfter(start)
                    || start.isBefore(LocalDate.now())) {

                response.sendError(400, "Ngày thuê không hợp lệ");
                return;
            }

            boolean added = cartDAO.addItem(
                user.getId(),
                carId,
                Date.valueOf(start),
                Date.valueOf(end)
            );

            if (!added) {
                response.sendError(500, "Không thể thêm vào giỏ");
                return;
            }

            response.sendRedirect(
                request.getContextPath() + "/cart"
            );

        } catch (Exception e) {
            response.sendError(400, "Dữ liệu không hợp lệ");
        }
    }
}
