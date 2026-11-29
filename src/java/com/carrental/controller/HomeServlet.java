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
        
        String keyword = request.getParameter("keyword");
        String type = request.getParameter("type");

        List<Car> cars;
        if ((keyword != null && !keyword.trim().isEmpty()) || (type != null && !type.equals("all"))) {
            cars = carDAO.searchCars(keyword, type);
        } else {
            cars = carDAO.getAllAvailableCars();
        }

        request.setAttribute("cars", cars);
        request.setAttribute("keyword", keyword);
        request.setAttribute("type", type);
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }
}
