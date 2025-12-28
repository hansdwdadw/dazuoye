package com.library.controller;

import com.library.model.BorrowRecord;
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
import java.util.List;

/**
 * 借阅记录查询Servlet
 */
@WebServlet("/borrow/records")
public class BorrowRecordsServlet extends HttpServlet {
    private BorrowService borrowService = new BorrowService();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        String status = request.getParameter("status"); // borrowed/returned/overdue
        
        List<BorrowRecord> records = borrowService.findUserRecords(user.getUserId(), status);
        
        PrintWriter out = response.getWriter();
        out.print("{\"success\":true,\"data\":[");
        for (int i = 0; i < records.size(); i++) {
            BorrowRecord record = records.get(i);
            if (i > 0) out.print(",");
            out.print("{");
            out.print("\"recordId\":" + record.getRecordId() + ",");
            out.print("\"bookId\":" + record.getBookId() + ",");
            out.print("\"bookTitle\":\"" + escapeJson(record.getBookTitle()) + "\",");
            out.print("\"bookIsbn\":\"" + escapeJson(record.getBookIsbn()) + "\",");
            out.print("\"borrowDate\":\"" + (record.getBorrowDate() != null ? record.getBorrowDate().toString() : "") + "\",");
            out.print("\"dueDate\":\"" + (record.getDueDate() != null ? record.getDueDate().toString() : "") + "\",");
            out.print("\"returnDate\":\"" + (record.getReturnDate() != null ? record.getReturnDate().toString() : "") + "\",");
            out.print("\"status\":\"" + escapeJson(record.getStatus()) + "\",");
            out.print("\"renewCount\":" + record.getRenewCount() + ",");
            out.print("\"fineAmount\":" + (record.getFineAmount() != null ? record.getFineAmount() : 0));
            out.print("}");
        }
        out.print("]}");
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

