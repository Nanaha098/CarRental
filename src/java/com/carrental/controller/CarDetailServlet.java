package com.carrental.controller;

import com.carrental.dao.CarDAO;
import com.carrental.dao.CarImageDAO;
import com.carrental.dao.RentalDAO;
import com.carrental.model.Car;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/car-detail")
public class CarDetailServlet extends HttpServlet {

    private final CarDAO carDAO = new CarDAO();
    private final CarImageDAO carImageDAO = new CarImageDAO();
    private final RentalDAO rentalDAO = new RentalDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            Car car = carDAO.getCarById(id);
            if (car == null) {
                response.sendRedirect(request.getContextPath() + "/home");
                return;
            }

            int remaining = rentalDAO.getCurrentRemainingUnits(id);
            car.setAvailableCount(remaining);

            request.setAttribute("car", car);
            request.setAttribute("maxUnits", Car.MAX_UNITS);
            request.setAttribute("carImages", carImageDAO.getImagesByCarId(id));
            request.getRequestDispatcher("/car-detail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/home");
        }
    }
}
