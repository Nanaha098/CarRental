package com.carrental.controller;

import com.carrental.dao.CarDAO;
import com.carrental.model.Car;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Danh sách xe lưu tạm theo phiên truy cập.
 * Không ghi vào cart_items và không tham gia quy trình thanh toán.
 */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private static final String SESSION_CART_KEY = "savedCarIds";
    private final CarDAO carDAO = new CarDAO();

    @SuppressWarnings("unchecked")
    private Set<Integer> getSavedCarIds(HttpSession session) {
        Object value = session.getAttribute(SESSION_CART_KEY);
        if (value instanceof Set<?>) {
            return (Set<Integer>) value;
        }
        Set<Integer> ids = new LinkedHashSet<>();
        session.setAttribute(SESSION_CART_KEY, ids);
        return ids;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Set<Integer> savedIds = getSavedCarIds(session);
        List<Car> savedCars = new ArrayList<>();

        // Nạp lại thông tin mới nhất từ database theo ID đã lưu trong session.
        for (Integer id : new ArrayList<>(savedIds)) {
            Car car = carDAO.getCarById(id);
            if (car == null) {
                savedIds.remove(id); // Xe đã bị xóa khỏi hệ thống.
            } else {
                savedCars.add(car);
            }
        }

        request.setAttribute("savedCars", savedCars);
        request.setAttribute("savedCarCount", savedIds.size());
        request.getRequestDispatcher("/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        Set<Integer> savedIds = getSavedCarIds(session);
        String action = request.getParameter("action");

        if ("add".equals(action)) {
            try {
                int carId = Integer.parseInt(request.getParameter("carId"));
                if (carId <= 0) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã xe không hợp lệ.");
                    return;
                }

                Car car = carDAO.getCarById(carId);
                if (car == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy xe.");
                    return;
                }

                // Set bảo đảm một xe chỉ xuất hiện một lần trong danh sách lưu tạm.
                savedIds.add(carId);
                session.setAttribute("cartNotice", "Đã thêm " + car.getName() + " vào danh sách xe đã lưu.");
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã xe không hợp lệ.");
                return;
            }
        } else if ("remove".equals(action)) {
            try {
                int carId = Integer.parseInt(request.getParameter("carId"));
                savedIds.remove(carId);
                session.setAttribute("cartNotice", "Đã xóa xe khỏi danh sách đã lưu.");
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã xe không hợp lệ.");
                return;
            }
        } else if ("clear".equals(action)) {
            savedIds.clear();
            session.setAttribute("cartNotice", "Đã xóa toàn bộ danh sách xe đã lưu.");
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thao tác không hợp lệ.");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/cart");
    }
}
