package com.carrental.controller;
import com.carrental.dao.PaymentDAO;import com.carrental.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;import java.io.IOException;
@WebServlet("/payment-history")
public class PaymentHistoryServlet extends HttpServlet{
 protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
  User u=(User)req.getSession().getAttribute("user");if(u==null){resp.sendRedirect(req.getContextPath()+"/login");return;}
  req.setAttribute("payments",new PaymentDAO().getByUser(u.getId()));req.getRequestDispatcher("/payment-history.jsp").forward(req,resp);
 }
}
