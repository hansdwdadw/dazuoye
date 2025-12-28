package com.library.controller;

import com.library.dao.BookDAO;
import com.library.dao.BorrowRecordDAO;
import com.library.model.Book;
import com.library.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * 统计数据Servlet（管理员）
 */
@WebServlet("/admin/statistics")
public class StatisticsServlet extends HttpServlet {
    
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
        BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();
        
        // 热门图书TOP10
        List<Book> popularBooks = bookDAO.findPopularBooks(10);
        
        PrintWriter out = response.getWriter();
        out.print("{");
        out.print("\"success\":true,\"data\":{");
        out.print("\"popularBooks\":[");
        for (int i = 0; i < popularBooks.size(); i++) {
            Book book = popularBooks.get(i);
            if (i > 0) out.print(",");
            out.print("{");
            out.print("\"bookId\":" + book.getBookId() + ",");
            out.print("\"title\":\"" + escapeJson(book.getTitle()) + "\",");
            out.print("\"author\":\"" + escapeJson(book.getAuthor()) + "\",");
            out.print("\"borrowCount\":" + (book.getTotalCount() - book.getAvailableCount()));
            out.print("}");
        }
        out.print("]");
        out.print("}}");
        out.flush();
    }
    
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}

