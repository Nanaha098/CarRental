package com.carrental.controller;

import com.carrental.dao.PaymentDAO;
import com.carrental.model.Payment;
import com.carrental.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/mock-payment")
public class MockPaymentServlet extends HttpServlet {

    private final PaymentDAO paymentDAO = new PaymentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            String rentalIdParam = req.getParameter("rentalId");
            if (rentalIdParam == null || rentalIdParam.trim().isEmpty()) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu mã đơn thuê.");
                return;
            }

            int rentalId = Integer.parseInt(rentalIdParam);
            Payment payment = paymentDAO.getByRentalAndUser(rentalId, user.getId());
            if (payment == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy giao dịch.");
                return;
            }

            String method = payment.getPaymentMethod();
            if (!"MoMo".equalsIgnoreCase(method) && !"VNPay".equalsIgnoreCase(method)) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Phương thức thanh toán không hỗ trợ mô phỏng.");
                return;
            }

            if (!"pending".equalsIgnoreCase(payment.getStatus())) {
                resp.sendRedirect(req.getContextPath() + "/invoice?id=" + payment.getRentalId());
                return;
            }

            req.setAttribute("payment", payment);
            req.getRequestDispatcher("/mock-payment.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã đơn thuê không hợp lệ.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String paymentIdParam = req.getParameter("paymentId");
        String result = req.getParameter("result");
        int paymentId;
        try {
            if (paymentIdParam == null || paymentIdParam.trim().isEmpty()) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu mã giao dịch.");
                return;
            }
            paymentId = Integer.parseInt(paymentIdParam);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã giao dịch không hợp lệ.");
            return;
        }

        Payment payment = paymentDAO.getByIdAndUser(paymentId, user.getId());
        if (payment == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy giao dịch.");
            return;
        }

        if (!"MoMo".equalsIgnoreCase(payment.getPaymentMethod())
                && !"VNPay".equalsIgnoreCase(payment.getPaymentMethod())) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Phương thức thanh toán không hợp lệ.");
            return;
        }

        if (!"success".equalsIgnoreCase(result) && !"failed".equalsIgnoreCase(result)) {
            req.setAttribute("payment", payment);
            req.setAttribute("error", "Kết quả mô phỏng không hợp lệ. Vui lòng chọn một trong hai nút.");
            req.getRequestDispatcher("/mock-payment.jsp").forward(req, resp);
            return;
        }

        try {
            boolean success = "success".equalsIgnoreCase(result);
            boolean updated = paymentDAO.completeMockPayment(paymentId, user.getId(), success);

            // false nghĩa là giao dịch đã được xử lý trước đó; không cập nhật lần hai.
            if (!updated) {
                resp.sendRedirect(req.getContextPath() + "/invoice?id=" + payment.getRentalId());
                return;
            }

            // Cả thành công và thất bại đều xem trang hóa đơn/kết quả.
            resp.sendRedirect(req.getContextPath() + "/invoice?id=" + payment.getRentalId());
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("payment", payment);
            req.setAttribute("error", "Không thể cập nhật giao dịch vào cơ sở dữ liệu. Hãy kiểm tra console và thử lại.");
            req.getRequestDispatcher("/mock-payment.jsp").forward(req, resp);
        }
    }
}
