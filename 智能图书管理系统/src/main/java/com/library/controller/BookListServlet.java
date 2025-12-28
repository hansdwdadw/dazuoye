package com.library.controller;

import com.library.model.Book;
import com.library.service.BookService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * 图书列表Servlet（返回JSON数据）
 */
@WebServlet("/book/list")
public class BookListServlet extends HttpServlet {
    private BookService bookService = new BookService();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        // 获取参数
        String keyword = request.getParameter("keyword");
        String categoryIdStr = request.getParameter("categoryId");
        String sortBy = request.getParameter("sortBy");
        String pageStr = request.getParameter("page");
        String pageSizeStr = request.getParameter("pageSize");
        
        Integer categoryId = null;
        if (categoryIdStr != null && !categoryIdStr.isEmpty()) {
            try {
                categoryId = Integer.parseInt(categoryIdStr);
            } catch (NumberFormatException e) {
                // 忽略
            }
        }
        
        int page = 1;
        int pageSize = 12;
        try {
            if (pageStr != null && !pageStr.isEmpty()) {
                page = Integer.parseInt(pageStr);
            }
            if (pageSizeStr != null && !pageSizeStr.isEmpty()) {
                pageSize = Integer.parseInt(pageSizeStr);
            }
        } catch (NumberFormatException e) {
            // 使用默认值
        }
        
        // 查询图书列表
        List<Book> books = bookService.findList(keyword, categoryId, sortBy, page, pageSize);
        int total = bookService.count(keyword, categoryId);
        
        // 返回JSON数据
        PrintWriter out = response.getWriter();
        out.print("{\"success\":true,\"data\":[");
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (i > 0) out.print(",");
            out.print("{");
            out.print("\"bookId\":" + book.getBookId() + ",");
            out.print("\"isbn\":\"" + escapeJson(book.getIsbn()) + "\",");
            out.print("\"title\":\"" + escapeJson(book.getTitle()) + "\",");
            out.print("\"author\":\"" + escapeJson(book.getAuthor()) + "\",");
            out.print("\"availableCount\":" + book.getAvailableCount());
            out.print("}");
        }
        out.print("],\"total\":" + total + "}");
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

