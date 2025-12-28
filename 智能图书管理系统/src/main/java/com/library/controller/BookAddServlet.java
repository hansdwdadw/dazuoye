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
 * 添加图书Servlet（管理员）
 */
@WebServlet("/book/add")
public class BookAddServlet extends HttpServlet {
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
        
        // 获取表单参数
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
        
        // 创建图书对象
        Book book = new Book();
        book.setIsbn(isbn);
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublisher(publisher);
        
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
                book.setTotalCount(count);
                book.setAvailableCount(count);
            } catch (NumberFormatException e) {
                // 忽略
            }
        }
        
        book.setDescription(description);
        book.setCoverImage(coverImage);
        
        // 添加图书
        boolean success = bookService.addBook(book);
        
        PrintWriter out = response.getWriter();
        if (success) {
            out.print("{\"success\":true,\"message\":\"图书添加成功\"}");
        } else {
            out.print("{\"success\":false,\"message\":\"图书添加失败\"}");
        }
        out.flush();
    }
}

