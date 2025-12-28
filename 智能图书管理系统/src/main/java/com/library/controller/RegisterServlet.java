package com.library.controller;

import com.library.model.User;
import com.library.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 用户注册Servlet
 */
@WebServlet("/user/register")
public class RegisterServlet extends HttpServlet {
    private UserService userService = new UserService();
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        
        // 获取表单参数
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String realName = request.getParameter("realName");
        String gender = request.getParameter("gender");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        
        // 创建用户对象
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRealName(realName);
        user.setGender(gender);
        user.setPhone(phone);
        user.setEmail(email);
        
        // 注册
        boolean success = userService.register(user);
        
        if (success) {
            // 注册成功，跳转到登录页
            response.sendRedirect(request.getContextPath() + "/pages/user/login.html?msg=注册成功，请登录");
        } else {
            // 注册失败
            request.setAttribute("error", "注册失败，用户名可能已存在");
            request.getRequestDispatcher("/pages/user/register.html").forward(request, response);
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        doPost(request, response);
    }
}

