package com.carrental.controller;

import com.carrental.dao.PaymentDAO;
import com.carrental.dao.CarDAO;
import com.carrental.dao.CartDAO;
import com.carrental.dao.RentalDAO;
import com.carrental.model.Car;
import com.carrental.model.CartItem;
import com.carrental.model.Rental;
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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private PaymentDAO paymentDAO = new PaymentDAO();
    private CarDAO carDAO = new CarDAO();
    private RentalDAO rentalDAO = new RentalDAO();
    private CartDAO cartDAO = new CartDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Checkout nhiều xe từ giỏ hàng
        if ("cart".equals(request.getParameter("from"))) {
            List<CartItem> items = cartDAO.getCartByUser(user.getId());
            if (items == null || items.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }
            long grandTotal = 0;
            long totalDays = 0;
            for (CartItem item : items) {
                long days = ChronoUnit.DAYS.between(item.getStartDate(), item.getEndDate());
                if (days < 1) days = 1;
                grandTotal += days * item.getCar().getPricePerDay();
                totalDays += days;
            }
            session.setAttribute("checkout_mode", "cart");
            session.setAttribute("rental_totalPrice", grandTotal);
            session.setAttribute("rental_days", totalDays);
            session.setAttribute("rental_quantity", items.size());
            session.removeAttribute("rental_carId");
            session.removeAttribute("rental_car");
            request.setAttribute("cartItems", items);
            request.getRequestDispatcher("/checkout.jsp").forward(request, response);
            return;
        }

        if (session.getAttribute("rental_carId") == null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        session.setAttribute("checkout_mode", "single");
        request.getRequestDispatcher("/checkout.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        try {
            String method = request.getParameter("paymentMethod");
            if (!("MoMo".equals(method) || "VNPay".equals(method) || "TienMat".equals(method))) {
                request.setAttribute("error", "Phương thức thanh toán không hợp lệ.");
                request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                return;
            }

            String mode = (String) session.getAttribute("checkout_mode");
            if ("cart".equals(mode)) {
                handleCartCheckout(request, response, session, user, method);
                return;
            }

            // ---- Single / multi-quantity of one car ----
            Integer carId = (Integer) session.getAttribute("rental_carId");
            String start = (String) session.getAttribute("rental_startDate");
            String end = (String) session.getAttribute("rental_endDate");
            Integer quantityObj = (Integer) session.getAttribute("rental_quantity");
            int quantity = quantityObj == null ? 1 : quantityObj;
            if (quantity < 1) quantity = 1;
            if (quantity > Car.MAX_UNITS) quantity = Car.MAX_UNITS;

            if (carId == null || start == null || end == null) {
                request.setAttribute("error", "Thông tin đặt xe không hợp lệ.");
                request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                return;
            }
            LocalDate from = LocalDate.parse(start);
            LocalDate to = LocalDate.parse(end);
            long days = ChronoUnit.DAYS.between(from, to);
            Car car = carDAO.getCarById(carId);
            if (car == null || !"available".equalsIgnoreCase(car.getStatus()) || days < 1 || from.isBefore(LocalDate.now())) {
                request.setAttribute("error", "Xe không khả dụng hoặc ngày thuê không hợp lệ.");
                request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                return;
            }

            Date sqlStart = Date.valueOf(from);
            Date sqlEnd = Date.valueOf(to);

            if (rentalDAO.isCarBooked(carId, sqlStart, sqlEnd, quantity)) {
                int remaining = rentalDAO.getRemainingUnits(carId, sqlStart, sqlEnd);
                request.setAttribute("error",
                        "Xin lỗi, không đủ xe trong khoảng thời gian bạn chọn (còn " + remaining + "/" + Car.MAX_UNITS + "). "
                        + "Vui lòng giảm số lượng hoặc chọn ngày khác.");
                request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                return;
            }

            long unitAmount = Math.multiplyExact(days, car.getPricePerDay());
            List<Integer> rentalIds = new ArrayList<>();
            try {
                for (int i = 0; i < quantity; i++) {
                    Rental r = new Rental();
                    r.setUserId(user.getId());
                    r.setCarId(carId);
                    r.setStartDate(sqlStart);
                    r.setEndDate(sqlEnd);
                    r.setTotalPrice(unitAmount);
                    r.setPaymentMethod(method);
                    r.setStatus("pending");
                    int rentalId = paymentDAO.createRentalAndPayment(r, quantity - i);
                    rentalIds.add(rentalId);
                }
            } catch (java.sql.SQLException ex) {
                if ("CAR_ALREADY_BOOKED".equals(ex.getMessage()) || "NOT_ENOUGH_UNITS".equals(ex.getMessage())) {
                    request.setAttribute("error",
                            "Không đủ xe trong khoảng thời gian bạn chọn. Vui lòng chọn lại.");
                    request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                    return;
                }
                throw ex;
            }

            clearRentalSession(session);

            int firstId = rentalIds.get(0);
            if ("TienMat".equals(method)) {
                response.sendRedirect(request.getContextPath() + "/payment-history");
            } else {
                response.sendRedirect(request.getContextPath() + "/mock-payment?rentalId=" + firstId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Không thể tạo giao dịch. Vui lòng thử lại.");
            request.getRequestDispatcher("/checkout.jsp").forward(request, response);
        }
    }

    private void handleCartCheckout(HttpServletRequest request, HttpServletResponse response,
                                    HttpSession session, User user, String method) throws Exception {
        List<CartItem> items = cartDAO.getCartByUser(user.getId());
        if (items == null || items.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        List<Integer> rentalIds = new ArrayList<>();
        for (CartItem item : items) {
            LocalDate from = item.getStartDate();
            LocalDate to = item.getEndDate();
            long days = ChronoUnit.DAYS.between(from, to);
            if (days < 1 || from.isBefore(LocalDate.now())) {
                request.setAttribute("error", "Có mục trong giỏ có ngày thuê không hợp lệ. Vui lòng kiểm tra lại giỏ hàng.");
                request.setAttribute("cartItems", items);
                request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                return;
            }
            Car car = carDAO.getCarById(item.getCarId());
            if (car == null || !"available".equalsIgnoreCase(car.getStatus())) {
                request.setAttribute("error", "Xe \"" + (car != null ? car.getName() : item.getCarId()) + "\" không còn khả dụng.");
                request.setAttribute("cartItems", items);
                request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                return;
            }
            Date sqlStart = Date.valueOf(from);
            Date sqlEnd = Date.valueOf(to);
            if (rentalDAO.isCarBooked(item.getCarId(), sqlStart, sqlEnd, 1)) {
                request.setAttribute("error",
                        "Xe \"" + car.getName() + "\" đã hết chỗ trong khoảng " + from + " → " + to + ".");
                request.setAttribute("cartItems", items);
                request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                return;
            }

            long amount = days * car.getPricePerDay();
            Rental r = new Rental();
            r.setUserId(user.getId());
            r.setCarId(item.getCarId());
            r.setStartDate(sqlStart);
            r.setEndDate(sqlEnd);
            r.setTotalPrice(amount);
            r.setPaymentMethod(method);
            r.setStatus("pending");
            try {
                int rentalId = paymentDAO.createRentalAndPayment(r, 1);
                rentalIds.add(rentalId);
            } catch (java.sql.SQLException ex) {
                if ("CAR_ALREADY_BOOKED".equals(ex.getMessage()) || "NOT_ENOUGH_UNITS".equals(ex.getMessage())) {
                    request.setAttribute("error", "Xe \"" + car.getName() + "\" vừa được đặt hết. Vui lòng thử lại.");
                    request.setAttribute("cartItems", items);
                    request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                    return;
                }
                throw ex;
            }
        }

        // Xóa giỏ sau khi đặt thành công
        for (CartItem item : items) {
            cartDAO.removeItem(item.getId(), user.getId());
        }
        clearRentalSession(session);

        if ("TienMat".equals(method)) {
            response.sendRedirect(request.getContextPath() + "/payment-history");
        } else {
            response.sendRedirect(request.getContextPath() + "/mock-payment?rentalId=" + rentalIds.get(0));
        }
    }

    private void clearRentalSession(HttpSession session) {
        session.removeAttribute("rental_carId");
        session.removeAttribute("rental_startDate");
        session.removeAttribute("rental_endDate");
        session.removeAttribute("rental_totalPrice");
        session.removeAttribute("rental_days");
        session.removeAttribute("rental_car");
        session.removeAttribute("rental_quantity");
        session.removeAttribute("checkout_mode");
    }
}
