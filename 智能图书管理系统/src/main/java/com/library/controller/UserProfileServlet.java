package com.library.controller;

import com.library.model.User;
import com.library.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 用户信息管理Servlet
 */
@WebServlet("/user/profile")
public class UserProfileServlet extends HttpServlet {
    private UserService userService = new UserService();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");
        
        if (currentUser == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        // 获取最新用户信息
        User user = userService.findById(currentUser.getUserId());
        
        // 返回JSON
        PrintWriter out = response.getWriter();
        out.print("{");
        out.print("\"success\":true,\"data\":{");
        out.print("\"userId\":" + user.getUserId() + ",");
        out.print("\"username\":\"" + escapeJson(user.getUsername()) + "\",");
        out.print("\"realName\":\"" + escapeJson(user.getRealName()) + "\",");
        out.print("\"gender\":\"" + escapeJson(user.getGender()) + "\",");
        out.print("\"phone\":\"" + escapeJson(user.getPhone()) + "\",");
        out.print("\"email\":\"" + escapeJson(user.getEmail()) + "\"");
        out.print("}}");
        out.flush();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");
        
        if (currentUser == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        // 获取表单参数
        String realName = request.getParameter("realName");
        String gender = request.getParameter("gender");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        
        // 更新用户信息
        User user = userService.findById(currentUser.getUserId());
        user.setRealName(realName);
        user.setGender(gender);
        user.setPhone(phone);
        user.setEmail(email);
        
        boolean success = userService.updateUser(user);
        
        PrintWriter out = response.getWriter();
        if (success) {
            // 更新Session中的用户信息
            session.setAttribute("user", user);
            out.print("{\"success\":true,\"message\":\"更新成功\"}");
        } else {
            out.print("{\"success\":false,\"message\":\"更新失败\"}");
        }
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

