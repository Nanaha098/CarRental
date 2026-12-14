package com.carrental.controller;

import com.carrental.dao.MockWalletDAO;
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

@WebServlet("/mock-payment")
public class MockPaymentServlet extends HttpServlet {

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final MockWalletDAO walletDAO = new MockWalletDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = getLoggedInUser(req);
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
            if (!isWalletMethod(payment)) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Phương thức thanh toán không hỗ trợ.");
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
        User user = getLoggedInUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int paymentId;
        try {
            paymentId = Integer.parseInt(req.getParameter("paymentId"));
        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã giao dịch không hợp lệ.");
            return;
        }

        Payment payment = paymentDAO.getByIdAndUser(paymentId, user.getId());
        if (payment == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy giao dịch.");
            return;
        }
        if (!isWalletMethod(payment)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Phương thức thanh toán không hợp lệ.");
            return;
        }
        if (!"pending".equalsIgnoreCase(payment.getStatus())) {
            resp.sendRedirect(req.getContextPath() + "/invoice?id=" + payment.getRentalId());
            return;
        }

        String result = walletDAO.pay(paymentId, user.getId(),
                req.getParameter("phone"), req.getParameter("pin"));

        if ("SUCCESS".equals(result)) {
            resp.sendRedirect(req.getContextPath() + "/invoice?id=" + payment.getRentalId());
            return;
        }

        req.setAttribute("payment", payment);
        req.setAttribute("error", errorMessage(result));
        req.getRequestDispatcher("/mock-payment.jsp").forward(req, resp);
    }

    private User getLoggedInUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("user");
    }

    private boolean isWalletMethod(Payment payment) {
        String method = payment.getPaymentMethod();
        return "MoMo".equalsIgnoreCase(method) || "VNPay".equalsIgnoreCase(method);
    }

    private String errorMessage(String result) {
        switch (result) {
            case "INVALID_ACCOUNT": return "Tài khoản hoặc mã PIN không chính xác. Vui lòng kiểm tra lại.";
            case "WALLET_LOCKED": return "Ví demo này đang bị khóa, không thể thanh toán.";
            case "INSUFFICIENT_BALANCE": return "Số dư ví demo không đủ để thực hiện giao dịch.";
            case "ALREADY_PROCESSED": return "Giao dịch này đã được xử lý trước đó.";
            case "NOT_FOUND": return "Không tìm thấy giao dịch thanh toán.";
            case "INVALID_PAYMENT": return "Phương thức thanh toán không hợp lệ.";
            default: return "Có lỗi xảy ra khi thanh toán. Vui lòng thử lại sau.";
        }
    }
}
