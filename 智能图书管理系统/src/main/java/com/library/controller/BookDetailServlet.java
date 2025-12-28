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

/**
 * 图书详情Servlet
 */
@WebServlet("/book/detail")
public class BookDetailServlet extends HttpServlet {
    private BookService bookService = new BookService();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        String bookIdStr = request.getParameter("id");
        if (bookIdStr == null || bookIdStr.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        
        try {
            Integer bookId = Integer.parseInt(bookIdStr);
            Book book = bookService.findById(bookId);
            
            if (book == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            // 返回JSON
            PrintWriter out = response.getWriter();
            out.print("{");
            out.print("\"success\":true,\"data\":{");
            out.print("\"bookId\":" + book.getBookId() + ",");
            out.print("\"isbn\":\"" + escapeJson(book.getIsbn()) + "\",");
            out.print("\"title\":\"" + escapeJson(book.getTitle()) + "\",");
            out.print("\"author\":\"" + escapeJson(book.getAuthor()) + "\",");
            out.print("\"publisher\":\"" + escapeJson(book.getPublisher()) + "\",");
            out.print("\"publishDate\":\"" + (book.getPublishDate() != null ? book.getPublishDate().toString() : "") + "\",");
            out.print("\"categoryName\":\"" + escapeJson(book.getCategoryName()) + "\",");
            out.print("\"price\":" + (book.getPrice() != null ? book.getPrice() : 0) + ",");
            out.print("\"totalCount\":" + book.getTotalCount() + ",");
            out.print("\"availableCount\":" + book.getAvailableCount() + ",");
            out.print("\"description\":\"" + escapeJson(book.getDescription()) + "\",");
            out.print("\"coverImage\":\"" + escapeJson(book.getCoverImage()) + "\"");
            out.print("}}");
            out.flush();
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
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

