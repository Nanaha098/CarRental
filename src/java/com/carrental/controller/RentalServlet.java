package com.carrental.controller;

import com.carrental.dao.CarDAO;
import com.carrental.dao.RentalDAO;
import com.carrental.model.Car;
import com.carrental.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@WebServlet("/rental")
public class RentalServlet extends HttpServlet {

    private CarDAO carDAO = new CarDAO();
    private RentalDAO rentalDAO = new RentalDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String idStr = request.getParameter("carId");
        if (idStr == null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        try {
            int carId = Integer.parseInt(idStr);
            Car car = carDAO.getCarById(carId);

            if (car == null || !"available".equalsIgnoreCase(car.getStatus())) {
                request.setAttribute("error", "Xe không khả dụng!");
                response.sendRedirect(request.getContextPath() + "/home");
                return;
            }

            int remaining = rentalDAO.getCurrentRemainingUnits(carId);
            car.setAvailableCount(remaining);
            if (remaining <= 0) {
                request.setAttribute("error", "Loại xe này đã hết chỗ (tối đa " + Car.MAX_UNITS + " xe).");
            }

            request.setAttribute("car", car);
            request.setAttribute("maxUnits", Car.MAX_UNITS);
            request.getRequestDispatcher("rental.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/home");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            int carId = Integer.parseInt(request.getParameter("carId"));
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");
            int quantity = 1;
            try {
                quantity = Integer.parseInt(request.getParameter("quantity"));
            } catch (Exception ignored) {
                quantity = 1;
            }
            if (quantity < 1) quantity = 1;
            if (quantity > Car.MAX_UNITS) quantity = Car.MAX_UNITS;

            Car car = carDAO.getCarById(carId);
            if (car == null || !"available".equalsIgnoreCase(car.getStatus())) {
                request.setAttribute("error", "Xe không khả dụng!");
                request.setAttribute("car", car);
                request.setAttribute("maxUnits", Car.MAX_UNITS);
                request.getRequestDispatcher("rental.jsp").forward(request, response);
                return;
            }

            LocalDate startDate = LocalDate.parse(startDateStr);
            LocalDate endDate = LocalDate.parse(endDateStr);

            long days = ChronoUnit.DAYS.between(startDate, endDate);
            if (days < 1) {
                car.setAvailableCount(rentalDAO.getCurrentRemainingUnits(carId));
                request.setAttribute("error", "Ngày trả phải sau ngày nhận ít nhất 1 ngày!");
                request.setAttribute("car", car);
                request.setAttribute("maxUnits", Car.MAX_UNITS);
                request.getRequestDispatcher("rental.jsp").forward(request, response);
                return;
            }

            if (startDate.isBefore(LocalDate.now())) {
                car.setAvailableCount(rentalDAO.getCurrentRemainingUnits(carId));
                request.setAttribute("error", "Ngày nhận xe không được ở quá khứ!");
                request.setAttribute("car", car);
                request.setAttribute("maxUnits", Car.MAX_UNITS);
                request.getRequestDispatcher("rental.jsp").forward(request, response);
                return;
            }

            Date sqlStart = Date.valueOf(startDate);
            Date sqlEnd = Date.valueOf(endDate);
            int remaining = rentalDAO.getRemainingUnits(carId, sqlStart, sqlEnd);
            car.setAvailableCount(remaining);

            if (remaining < quantity) {
                request.setAttribute("error",
                        "Không đủ xe trong khoảng thời gian bạn chọn. "
                        + "Còn lại " + remaining + "/" + Car.MAX_UNITS + " xe. "
                        + "Vui lòng giảm số lượng hoặc chọn ngày khác.");
                request.setAttribute("car", car);
                request.setAttribute("maxUnits", Car.MAX_UNITS);
                request.getRequestDispatcher("rental.jsp").forward(request, response);
                return;
            }

            long totalPrice = days * car.getPricePerDay() * quantity;

            session.setAttribute("rental_carId", carId);
            session.setAttribute("rental_startDate", startDateStr);
            session.setAttribute("rental_endDate", endDateStr);
            session.setAttribute("rental_totalPrice", totalPrice);
            session.setAttribute("rental_days", days);
            session.setAttribute("rental_car", car);
            session.setAttribute("rental_quantity", quantity);

            response.sendRedirect(request.getContextPath() + "/checkout");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/home");
        }
    }
}
