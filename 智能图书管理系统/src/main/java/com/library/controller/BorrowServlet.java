package com.library.controller;

import com.library.model.User;
import com.library.service.BorrowService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 借阅图书Servlet
 */
@WebServlet("/borrow/borrow")
public class BorrowServlet extends HttpServlet {
    private BorrowService borrowService = new BorrowService();
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        String bookIdStr = request.getParameter("bookId");
        if (bookIdStr == null || bookIdStr.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        
        try {
            Integer bookId = Integer.parseInt(bookIdStr);
            boolean success = borrowService.borrowBook(user.getUserId(), bookId);
            
            PrintWriter out = response.getWriter();
            if (success) {
                out.print("{\"success\":true,\"message\":\"借阅成功\"}");
            } else {
                out.print("{\"success\":false,\"message\":\"借阅失败，可能库存不足\"}");
            }
            out.flush();
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}

