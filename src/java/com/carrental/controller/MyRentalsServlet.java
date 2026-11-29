package com.carrental.controller;

import com.carrental.dao.RentalDAO;
import com.carrental.model.Rental;
import com.carrental.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/my-rentals")
public class MyRentalsServlet extends HttpServlet {
    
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

        List<Rental> rentals = rentalDAO.getRentalsByUserId(user.getId());
        request.setAttribute("rentals", rentals);
        request.getRequestDispatcher("my-rentals.jsp").forward(request, response);
    }
}
