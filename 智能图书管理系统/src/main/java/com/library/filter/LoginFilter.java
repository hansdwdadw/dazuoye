package com.library.filter;

import com.library.model.User;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录验证过滤器
 * 保护需要登录才能访问的页面
 */
@WebFilter(filterName = "LoginFilter", urlPatterns = {
    "/pages/borrow/*",
    "/pages/user/profile.html",
    "/pages/admin/*"
})
public class LoginFilter implements Filter {
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 初始化
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        HttpSession session = httpRequest.getSession();
        User user = (User) session.getAttribute("user");
        
        // 检查是否登录
        if (user == null) {
            // 未登录，跳转到登录页
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/pages/user/login.html");
            return;
        }
        
        // 检查管理员权限
        String requestURI = httpRequest.getRequestURI();
        if (requestURI.contains("/pages/admin/") && !"admin".equals(user.getRole())) {
            // 非管理员访问管理员页面，拒绝访问
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "无权限访问");
            return;
        }
        
        // 继续执行
        chain.doFilter(request, response);
    }
    
    @Override
    public void destroy() {
        // 销毁
    }
}

