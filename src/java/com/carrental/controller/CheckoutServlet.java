package com.carrental.controller;

import com.carrental.dao.PaymentDAO;
import com.carrental.dao.CarDAO;
import com.carrental.dao.RentalDAO;
import com.carrental.model.Car;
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

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private PaymentDAO paymentDAO = new PaymentDAO();
    private CarDAO carDAO = new CarDAO();
    private RentalDAO rentalDAO = new RentalDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (session.getAttribute("rental_carId") == null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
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
            Integer carId = (Integer) session.getAttribute("rental_carId");
            String start = (String) session.getAttribute("rental_startDate");
            String end = (String) session.getAttribute("rental_endDate");
            String method = request.getParameter("paymentMethod");
            if (carId == null || start == null || end == null
                    || !("MoMo".equals(method) || "VNPay".equals(method) || "TienMat".equals(method))) {
                request.setAttribute("error", "Thông tin đặt xe hoặc phương thức thanh toán không hợp lệ.");
                request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                return;
            }
            LocalDate from = LocalDate.parse(start);
            LocalDate to = LocalDate.parse(end);
            long days = ChronoUnit.DAYS.between(from, to);
            Car car = carDAO.getCarById(carId);
            if (car == null || !car.isAvailable() || days < 1 || from.isBefore(LocalDate.now())) {
                request.setAttribute("error", "Xe không khả dụng hoặc ngày thuê không hợp lệ.");
                request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                return;
            }

            Date sqlStart = Date.valueOf(from);
            Date sqlEnd = Date.valueOf(to);

            // Kiểm tra lại trước khi tạo đơn (tránh race condition khi 2 người cùng lúc)
            if (rentalDAO.isCarBooked(carId, sqlStart, sqlEnd)) {
                request.setAttribute("error",
                        "Xin lỗi, xe này vừa được người khác đặt trong khoảng thời gian bạn chọn. "
                        + "Vui lòng chọn ngày khác hoặc chọn xe khác.");
                request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                return;
            }

            long amount = Math.multiplyExact(days, car.getPricePerDay());
            Rental r = new Rental();
            r.setUserId(user.getId());
            r.setCarId(carId);
            r.setStartDate(sqlStart);
            r.setEndDate(sqlEnd);
            r.setTotalPrice(amount);
            r.setPaymentMethod(method);
            r.setStatus("pending"); // trạng thái ĐƠN THUÊ ban đầu

            int rentalId;
            try {
                rentalId = paymentDAO.createRentalAndPayment(r);
            } catch (java.sql.SQLException ex) {
                if ("CAR_ALREADY_BOOKED".equals(ex.getMessage())) {
                    request.setAttribute("error",
                            "Xe này đã được đặt trong khoảng thời gian bạn chọn. "
                            + "Vui lòng chọn ngày khác.");
                    request.getRequestDispatcher("/checkout.jsp").forward(request, response);
                    return;
                }
                throw ex;
            }

            // Xóa dữ liệu tạm trong session
            session.removeAttribute("rental_carId");
            session.removeAttribute("rental_startDate");
            session.removeAttribute("rental_endDate");
            session.removeAttribute("rental_totalPrice");
            session.removeAttribute("rental_days");
            session.removeAttribute("rental_car");

            if ("TienMat".equals(method)) {
                // Tiền mặt: đơn thuê = pending, thanh toán = pending (chờ admin xác nhận)
                response.sendRedirect(request.getContextPath() + "/payment-history");
            } else {
                // MoMo / VNPay: chuyển sang trang mock payment
                response.sendRedirect(request.getContextPath() + "/mock-payment?rentalId=" + rentalId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Không thể tạo giao dịch. Vui lòng thử lại.");
            request.getRequestDispatcher("/checkout.jsp").forward(request, response);
        }
    }
}
