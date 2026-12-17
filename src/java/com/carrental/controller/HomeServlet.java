package com.carrental.controller;

import com.carrental.dao.CarDAO;
import com.carrental.dao.RentalDAO;
import com.carrental.model.Car;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = {"/home", ""})
public class HomeServlet extends HttpServlet {

    private final CarDAO carDAO = new CarDAO();
    private final RentalDAO rentalDAO = new RentalDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String keyword = request.getParameter("keyword");
        String type = request.getParameter("type");
        if (type == null || type.trim().isEmpty()) {
            type = "all";
        }

        // Có thể hiện cả xe hết chỗ (với badge) hoặc ẩn: ?showSoldOut=1
        boolean showSoldOut = "1".equals(request.getParameter("showSoldOut"));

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

        // Lấy nhiều hơn rồi lọc theo tồn kho để phân trang đúng
        List<Car> allMatched = carDAO.searchCars(keyword, type);
        List<Car> available = new ArrayList<>();
        List<Car> soldOut = new ArrayList<>();

        for (Car car : allMatched) {
            int remaining = rentalDAO.getCurrentRemainingUnits(car.getId());
            car.setAvailableCount(remaining);
            if (remaining > 0 && "available".equalsIgnoreCase(car.getStatus())) {
                available.add(car);
            } else {
                soldOut.add(car);
            }
        }

        List<Car> displayList = new ArrayList<>(available);
        if (showSoldOut) {
            displayList.addAll(soldOut);
        }

        int totalCars = displayList.size();
        int totalPages = (int) Math.ceil((double) totalCars / pageSize);
        if (totalPages > 0 && currentPage > totalPages) {
            currentPage = totalPages;
        }
        if (totalPages == 0) {
            currentPage = 1;
        }

        int offset = (currentPage - 1) * pageSize;
        int end = Math.min(offset + pageSize, totalCars);
        List<Car> pageCars = offset < totalCars
                ? displayList.subList(offset, end)
                : new ArrayList<>();

        request.setAttribute("cars", pageCars);
        request.setAttribute("soldOutCars", soldOut);
        request.setAttribute("soldOutCount", soldOut.size());
        request.setAttribute("totalCars", totalCars);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("keyword", keyword);
        request.setAttribute("type", type);
        request.setAttribute("showSoldOut", showSoldOut);
        request.setAttribute("maxUnits", Car.MAX_UNITS);

        request.getRequestDispatcher("index.jsp").forward(request, response);
    }
}
