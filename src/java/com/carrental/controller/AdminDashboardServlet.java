package com.carrental.controller;

import com.carrental.dao.CarDAO;
import com.carrental.dao.RentalDAO;
import com.carrental.dao.UserDAO;
import com.carrental.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    
    private CarDAO carDAO = new CarDAO();
    private RentalDAO rentalDAO = new RentalDAO();
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.setAttribute("totalCars", carDAO.countCars());
        request.setAttribute("totalRentals", rentalDAO.countRentals());
        request.setAttribute("totalUsers", userDAO.countUsers());
        request.setAttribute("totalRevenue", rentalDAO.getTotalRevenue());
        
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
}
