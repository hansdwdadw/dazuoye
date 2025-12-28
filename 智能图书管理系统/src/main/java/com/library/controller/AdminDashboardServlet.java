package com.library.controller;

import com.library.dao.BookDAO;
import com.library.dao.BorrowRecordDAO;
import com.library.dao.UserDAO;
import com.library.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 管理员后台数据Servlet
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        // 检查管理员权限
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null || !"admin".equals(user.getRole())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        
        BookDAO bookDAO = new BookDAO();
        UserDAO userDAO = new UserDAO();
        BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();
        
        // 统计数据
        int totalBooks = bookDAO.count(null, null);
        int totalUsers = userDAO.findAll(null, null, null).size();
        int currentBorrows = borrowRecordDAO.findByUserId(null, "borrowed").size();
        int overdueCount = borrowRecordDAO.findOverdue().size();
        
        // 今日借阅和归还（简化处理，实际应该按日期查询）
        int todayBorrows = 0; // 需要按日期查询
        int todayReturns = 0; // 需要按日期查询
        
        PrintWriter out = response.getWriter();
        out.print("{");
        out.print("\"success\":true,\"data\":{");
        out.print("\"totalBooks\":" + totalBooks + ",");
        out.print("\"totalUsers\":" + totalUsers + ",");
        out.print("\"currentBorrows\":" + currentBorrows + ",");
        out.print("\"overdueCount\":" + overdueCount + ",");
        out.print("\"todayBorrows\":" + todayBorrows + ",");
        out.print("\"todayReturns\":" + todayReturns);
        out.print("}}");
        out.flush();
    }
}

