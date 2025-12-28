package com.library.controller;

import com.library.model.Book;
import com.library.model.User;
import com.library.service.BookService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 更新图书Servlet（管理员）
 */
@WebServlet("/book/update")
public class BookUpdateServlet extends HttpServlet {
    private BookService bookService = new BookService();
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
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
        
        String bookIdStr = request.getParameter("bookId");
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
            
            // 更新图书信息
            String isbn = request.getParameter("isbn");
            String title = request.getParameter("title");
            String author = request.getParameter("author");
            String publisher = request.getParameter("publisher");
            String publishDateStr = request.getParameter("publishDate");
            String categoryIdStr = request.getParameter("category");
            String priceStr = request.getParameter("price");
            String countStr = request.getParameter("count");
            String description = request.getParameter("description");
            String coverImage = request.getParameter("coverImage");
            
            if (isbn != null) book.setIsbn(isbn);
            if (title != null) book.setTitle(title);
            if (author != null) book.setAuthor(author);
            if (publisher != null) book.setPublisher(publisher);
            
            if (publishDateStr != null && !publishDateStr.isEmpty()) {
                book.setPublishDate(LocalDate.parse(publishDateStr));
            }
            
            if (categoryIdStr != null && !categoryIdStr.isEmpty()) {
                try {
                    book.setCategoryId(Integer.parseInt(categoryIdStr));
                } catch (NumberFormatException e) {
                    // 忽略
                }
            }
            
            if (priceStr != null && !priceStr.isEmpty()) {
                try {
                    book.setPrice(new BigDecimal(priceStr));
                } catch (NumberFormatException e) {
                    // 忽略
                }
            }
            
            if (countStr != null && !countStr.isEmpty()) {
                try {
                    int count = Integer.parseInt(countStr);
                    // 调整可借数量
                    int diff = count - book.getTotalCount();
                    book.setTotalCount(count);
                    book.setAvailableCount(book.getAvailableCount() + diff);
                } catch (NumberFormatException e) {
                    // 忽略
                }
            }
            
            if (description != null) book.setDescription(description);
            if (coverImage != null) book.setCoverImage(coverImage);
            
            // 更新图书
            boolean success = bookService.updateBook(book);
            
            PrintWriter out = response.getWriter();
            if (success) {
                out.print("{\"success\":true,\"message\":\"图书更新成功\"}");
            } else {
                out.print("{\"success\":false,\"message\":\"图书更新失败\"}");
            }
            out.flush();
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}

