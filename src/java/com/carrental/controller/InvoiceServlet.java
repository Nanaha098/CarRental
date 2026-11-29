package com.carrental.controller;
import com.carrental.dao.PaymentDAO;import com.carrental.model.Payment;import com.carrental.model.User;import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
@WebServlet("/invoice")
public class InvoiceServlet extends HttpServlet{
 protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
  User u=(User)req.getSession().getAttribute("user");if(u==null){resp.sendRedirect(req.getContextPath()+"/login");return;}
  try{int id=Integer.parseInt(req.getParameter("id"));Payment p=u.isAdmin()?new PaymentDAO().getByRentalIdAdmin(id):new PaymentDAO().getByRentalAndUser(id,u.getId());if(p==null){resp.sendError(404);return;}req.setAttribute("payment",p);req.getRequestDispatcher("/invoice.jsp").forward(req,resp);}catch(NumberFormatException e){resp.sendError(400);}
 }
}
