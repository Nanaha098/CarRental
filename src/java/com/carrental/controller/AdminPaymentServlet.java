package com.carrental.controller;
import com.carrental.dao.PaymentDAO;import com.carrental.model.User;import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
@WebServlet("/admin/payments")
public class AdminPaymentServlet extends HttpServlet{
 private PaymentDAO dao=new PaymentDAO();
 private boolean admin(HttpServletRequest q,HttpServletResponse p)throws IOException{User u=(User)q.getSession().getAttribute("user");if(u==null||!u.isAdmin()){p.sendRedirect(q.getContextPath()+"/login");return false;}return true;}
 protected void doGet(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{if(!admin(q,p))return;q.setAttribute("payments",dao.getAll());q.getRequestDispatcher("/admin/payments.jsp").forward(q,p);}
 protected void doPost(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{if(!admin(q,p))return;try{int id=Integer.parseInt(q.getParameter("paymentId"));dao.markCashPaid(id);}catch(Exception e){e.printStackTrace();}p.sendRedirect(q.getContextPath()+"/admin/payments");}
}
