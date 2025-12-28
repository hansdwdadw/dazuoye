package com.library.controller;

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
import java.util.List;

/**
 * 用户管理Servlet（管理员）
 */
@WebServlet("/admin/users")
public class UserManageServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        // 检查管理员权限
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null || !"admin".equals(currentUser.getRole())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        
        String keyword = request.getParameter("keyword");
        String role = request.getParameter("role");
        String status = request.getParameter("status");
        
        List<User> users = userDAO.findAll(keyword, role, status);
        
        PrintWriter out = response.getWriter();
        out.print("{\"success\":true,\"data\":[");
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            if (i > 0) out.print(",");
            out.print("{");
            out.print("\"userId\":" + user.getUserId() + ",");
            out.print("\"username\":\"" + escapeJson(user.getUsername()) + "\",");
            out.print("\"realName\":\"" + escapeJson(user.getRealName()) + "\",");
            out.print("\"gender\":\"" + escapeJson(user.getGender()) + "\",");
            out.print("\"phone\":\"" + escapeJson(user.getPhone()) + "\",");
            out.print("\"email\":\"" + escapeJson(user.getEmail()) + "\",");
            out.print("\"role\":\"" + escapeJson(user.getRole()) + "\",");
            out.print("\"status\":\"" + escapeJson(user.getStatus()) + "\",");
            out.print("\"registerTime\":\"" + (user.getRegisterTime() != null ? user.getRegisterTime().toString() : "") + "\"");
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

