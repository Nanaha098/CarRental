package com.carrental.controller;

import com.carrental.dao.CarDAO;
import com.carrental.model.Car;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/home", ""})
public class HomeServlet extends HttpServlet {

    private final CarDAO carDAO = new CarDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        // 1. Lấy tham số tìm kiếm từ form trên index.jsp
        String keyword = request.getParameter("keyword");
        String type = request.getParameter("type");
        if (type == null || type.trim().isEmpty()) {
            type = "all";
        }

        // 2. Xử lý số trang hiện tại (mặc định trang 1, mỗi trang 5 xe)
        int pageSize = 5;
        int currentPage = 1;
        String pageParam = request.getParameter("page");
        if (pageParam != null && !pageParam.trim().isEmpty()) {
            try {
                currentPage = Integer.parseInt(pageParam.trim());
                if (currentPage < 1) {
                    currentPage = 1;
                }
            } catch (NumberFormatException e) {
                currentPage = 1;
            }
        }

        // 3. Đếm tổng số xe khớp điều kiện và tính tổng số trang
        int totalCars = carDAO.countSearchCars(keyword, type);
        int totalPages = (int) Math.ceil((double) totalCars / pageSize);

        if (totalPages > 0 && currentPage > totalPages) {
            currentPage = totalPages;
        }

        // 4. Lấy danh sách xe của trang hiện tại
        int offset = (currentPage - 1) * pageSize;
        List<Car> cars = carDAO.searchCarsByPage(keyword, type, offset, pageSize);

        // 5. Gửi dữ liệu và giữ lại giá trị lọc sang index.jsp
        request.setAttribute("cars", cars);
        request.setAttribute("totalCars", totalCars);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("keyword", keyword);
        request.setAttribute("type", type);

        request.getRequestDispatcher("index.jsp").forward(request, response);
    }
}