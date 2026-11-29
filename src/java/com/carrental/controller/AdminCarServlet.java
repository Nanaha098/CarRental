package com.carrental.controller;

import com.carrental.dao.CarDAO;
import com.carrental.model.Car;
import com.carrental.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


import java.io.IOException;
import java.util.List;

@WebServlet("/admin/cars")
public class AdminCarServlet extends HttpServlet {
    
    private CarDAO carDAO = new CarDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        if (!isAdmin(request, response)) return;

        String action = request.getParameter("action");
        
        if ("edit".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Car car = carDAO.getCarById(id);
            request.setAttribute("car", car);
            request.getRequestDispatcher("/admin/car-form.jsp").forward(request, response);
        } else if ("add".equals(action)) {
            request.getRequestDispatcher("/admin/car-form.jsp").forward(request, response);
        } else if ("delete".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            carDAO.deleteCar(id);
            response.sendRedirect(request.getContextPath() + "/admin/cars");
        } else {
            List<Car> cars = carDAO.getAllCars();
            request.setAttribute("cars", cars);
            request.getRequestDispatcher("/admin/cars.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        if (!isAdmin(request, response)) return;

        String idStr = request.getParameter("id");
        String name = request.getParameter("name");
        String brand = request.getParameter("brand");
        String type = request.getParameter("type");
        int seats = Integer.parseInt(request.getParameter("seats"));
        long price = Long.parseLong(request.getParameter("pricePerDay"));
        String description = request.getParameter("description");
        String image = request.getParameter("image");
        String status = request.getParameter("status");

        Car car = new Car();
        car.setName(name);
        car.setBrand(brand);
        car.setType(type);
        car.setSeats(seats);
        car.setPricePerDay(price);
        car.setDescription(description);
        car.setImage(image != null && !image.isEmpty() ? image : "default-car.jpg");
        car.setStatus(status);

        if (idStr != null && !idStr.isEmpty()) {
            car.setId(Integer.parseInt(idStr));
            carDAO.updateCar(car);
        } else {
            carDAO.addCar(car);
        }

        response.sendRedirect(request.getContextPath() + "/admin/cars");
    }

    private boolean isAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }
}
