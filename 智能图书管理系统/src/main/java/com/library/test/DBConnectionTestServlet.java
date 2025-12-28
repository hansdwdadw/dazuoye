package com.library.test;

import com.library.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

@WebServlet("/test/db")
public class DBConnectionTestServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html><head><meta charset='UTF-8'><title>数据库连接测试</title>");
        out.println("<style>");
        out.println("body{font-family:Arial;padding:20px;background:#f5f5f5;}");
        out.println(".container{max-width:800px;margin:0 auto;background:white;padding:20px;border-radius:8px;box-shadow:0 2px 4px rgba(0,0,0,0.1);}");
        out.println(".success{color:#28a745;font-weight:bold;}");
        out.println(".error{color:#dc3545;font-weight:bold;}");
        out.println("ul{line-height:1.8;}");
        out.println("</style>");
        out.println("</head><body>");
        out.println("<div class='container'>");
        out.println("<h1>🔍 数据库连接测试</h1>");
        
        Connection conn = null;
        try {
            // 尝试获取数据库连接
            conn = DBUtil.getConnection();
            
            if (conn != null && !conn.isClosed()) {
                out.println("<p class='success'>✅ 数据库连接成功！</p>");
                
                // 获取数据库元信息
                DatabaseMetaData metaData = conn.getMetaData();
                out.println("<h2>📊 连接信息：</h2>");
                out.println("<ul>");
                out.println("<li><strong>数据库URL：</strong>" + metaData.getURL() + "</li>");
                out.println("<li><strong>数据库产品：</strong>" + metaData.getDatabaseProductName() + "</li>");
                out.println("<li><strong>数据库版本：</strong>" + metaData.getDatabaseProductVersion() + "</li>");
                out.println("<li><strong>驱动名称：</strong>" + metaData.getDriverName() + "</li>");
                out.println("<li><strong>驱动版本：</strong>" + metaData.getDriverVersion() + "</li>");
                out.println("</ul>");
                
                // 测试查询
                out.println("<h2>📚 数据库表测试：</h2>");
                try {
                    Statement stmt = conn.createStatement();
                    
                    // 测试用户表
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
                    if (rs.next()) {
                        int userCount = rs.getInt("count");
                        out.println("<p class='success'>✅ 用户表查询成功，共有 " + userCount + " 条用户记录</p>");
                    }
                    rs.close();
                    
                    // 测试图书表
                    rs = stmt.executeQuery("SELECT COUNT(*) as count FROM books");
                    if (rs.next()) {
                        int bookCount = rs.getInt("count");
                        out.println("<p class='success'>✅ 图书表查询成功，共有 " + bookCount +  " 条图书记录</p>");
                    }
                    rs.close();
                    
                    // 测试分类表
                    rs = stmt.executeQuery("SELECT COUNT(*) as count FROM categories");
                    if (rs.next()) {
                        int categoryCount = rs.getInt("count");
                        out.println("<p class='success'>✅ 分类表查询成功，共有 " + categoryCount + " 条分类记录</p>");
                    }
                    rs.close();
                    
                    stmt.close();
                } catch (Exception e) {
                    out.println("<p class='error'>❌ 查询表失败：" + e.getMessage() + "</p>");
                }
                
            } else {
                out.println("<p class='error'>❌ 数据库连接失败：连接对象为null或已关闭</p>");
            }
            
        } catch (Exception e) {
            out.println("<p class='error'>❌ 数据库连接异常</p>");
            out.println("<p class='error'>错误信息：" + e.getMessage() + "</p>");
            out.println("<p class='error'>错误类型：" + e.getClass().getName() + "</p>");
            
            // 常见错误提示
            Throwable cause = e.getCause();
            if (cause != null) {
                out.println("<h3>可能的原因：</h3>");
                out.println("<ul>");
                String message = cause.getMessage();
                if (message != null) {
                    if (message.contains("Access denied")) {
                        out.println("<li>❌ 用户名或密码错误，请检查 db.properties 中的 username 和 password</li>");
                    } else if (message.contains("Unknown database")) {
                        out.println("<li>❌ 数据库不存在，请执行 sql/database.sql 创建数据库</li>");
                    } else if (message.contains("Communications link failure")) {
                        out.println("<li>❌ 无法连接到MySQL服务器，请检查：</li>");
                        out.println("<ul>");
                        out.println("<li>MySQL服务是否已启动</li>");
                        out.println("<li>db.properties 中的 URL 是否正确（主机地址和端口）</li>");
                        out.println("<li>防火墙是否阻止了3306端口</li>");
                        out.println("</ul>");
                    } else if (message.contains("ClassNotFoundException") || message.contains("No suitable driver")) {
                        out.println("<li>❌ JDBC驱动未找到，请确保 mysql-connector-j-8.0.x.jar 在 WEB-INF/lib/ 目录下</li>");
                    }
                }
                out.println("</ul>");
            }
            
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    DBUtil.closeConnection(conn);
                    out.println("<p class='success'>✅ 数据库连接已关闭</p>");
                } catch (Exception e) {
                    out.println("<p class='error'>关闭连接时出错：" + e.getMessage() + "</p>");
                }
            }
        }
        
        out.println("<hr>");
        out.println("<p><a href='javascript:location.reload()'>🔄 重新测试</a> | <a href='/'>返回首页</a></p>");
        out.println("</div>");
        out.println("</body></html>");
    }
}

