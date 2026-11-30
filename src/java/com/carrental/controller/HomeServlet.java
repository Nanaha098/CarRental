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
import java.util.List;

@WebServlet(urlPatterns = {"/home", ""})
public class HomeServlet extends HttpServlet {
    
    private CarDAO carDAO = new CarDAO();

    @Override
protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    
    int pageSize = 5; // Mỗi trang hiển thị 5 xe
    int currentPage = 1;

    // Lấy tham số ?page= từ URL nếu người dùng bấm chuyển trang
    String pageParam = request.getParameter("page");
    if (pageParam != null && !pageParam.isEmpty()) {
        try {
            currentPage = Integer.parseInt(pageParam);
            if (currentPage < 1) currentPage = 1;
        } catch (NumberFormatException e) {
            currentPage = 1;
        }
    }

    CarDAO carDAO = new CarDAO();
    int totalCars = carDAO.countAvailableCars();
    int totalPages = (int) Math.ceil((double) totalCars / pageSize);
    
    if (totalPages > 0 && currentPage > totalPages) {
        currentPage = totalPages;
    }

    int offset = (currentPage - 1) * pageSize;
    List<Car> cars = carDAO.getAvailableCarsByPage(offset, pageSize);

    // Gửi dữ liệu sang index.jsp
    request.setAttribute("cars", cars); // Đảm bảo tên biến "cars" khớp với biến đang lặp <c:forEach> trong index.jsp
    request.setAttribute("currentPage", currentPage);
    request.setAttribute("totalPages", totalPages);

    request.getRequestDispatcher("index.jsp").forward(request, response);
}}