package com.library.dao;

import com.library.model.Book;
import com.library.util.DBUtil;
import com.library.util.StringUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书数据访问对象
 */
public class BookDAO {
    
    /**
     * 添加图书
     * @param book 图书对象
     * @return 是否添加成功
     */
    public boolean add(Book book) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO books (isbn, title, author, publisher, publish_date, category_id, price, " +
                        "total_count, available_count, description, cover_image) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, book.getTitle());
            pstmt.setString(3, book.getAuthor());
            pstmt.setString(4, book.getPublisher());
            pstmt.setDate(5, book.getPublishDate() != null ? Date.valueOf(book.getPublishDate()) : null);
            pstmt.setObject(6, book.getCategoryId());
            pstmt.setBigDecimal(7, book.getPrice());
            pstmt.setInt(8, book.getTotalCount());
            pstmt.setInt(9, book.getAvailableCount());
            pstmt.setString(10, book.getDescription());
            pstmt.setString(11, book.getCoverImage());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 根据ID查询图书
     * @param bookId 图书ID
     * @return 图书对象
     */
    public Book findById(Integer bookId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT b.*, c.category_name FROM books b " +
                        "LEFT JOIN categories c ON b.category_id = c.category_id " +
                        "WHERE b.book_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, bookId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return resultSetToBook(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        
        return null;
    }
    
    /**
     * 分页查询图书列表
     * @param keyword 搜索关键词（书名、作者、ISBN）
     * @param categoryId 分类ID
     * @param sortBy 排序方式
     * @param page 页码（从1开始）
     * @param pageSize 每页数量
     * @return 图书列表
     */
    public List<Book> findList(String keyword, Integer categoryId, String sortBy, int page, int pageSize) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT b.*, c.category_name FROM books b " +
                "LEFT JOIN categories c ON b.category_id = c.category_id WHERE 1=1"
            );
            List<Object> params = new ArrayList<>();
            
            if (StringUtil.isNotEmpty(keyword)) {
                sql.append(" AND (b.title LIKE ? OR b.author LIKE ? OR b.isbn LIKE ?)");
                String likeKeyword = "%" + keyword + "%";
                params.add(likeKeyword);
                params.add(likeKeyword);
                params.add(likeKeyword);
            }
            if (categoryId != null) {
                sql.append(" AND b.category_id = ?");
                params.add(categoryId);
            }
            
            // 排序
            if ("borrow_count".equals(sortBy)) {
                sql.append(" ORDER BY (b.total_count - b.available_count) DESC");
            } else if ("create_time".equals(sortBy)) {
                sql.append(" ORDER BY b.create_time DESC");
            } else {
                sql.append(" ORDER BY b.title");
            }
            
            // 分页
            sql.append(" LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((page - 1) * pageSize);
            
            pstmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            rs = pstmt.executeQuery();
            while (rs.next()) {
                books.add(resultSetToBook(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        
        return books;
    }
    
    /**
     * 查询图书总数
     * @param keyword 搜索关键词
     * @param categoryId 分类ID
     * @return 总数
     */
    public int count(String keyword, Integer categoryId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM books WHERE 1=1");
            List<Object> params = new ArrayList<>();
            
            if (StringUtil.isNotEmpty(keyword)) {
                sql.append(" AND (title LIKE ? OR author LIKE ? OR isbn LIKE ?)");
                String likeKeyword = "%" + keyword + "%";
                params.add(likeKeyword);
                params.add(likeKeyword);
                params.add(likeKeyword);
            }
            if (categoryId != null) {
                sql.append(" AND category_id = ?");
                params.add(categoryId);
            }
            
            pstmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        
        return 0;
    }
    
    /**
     * 更新图书信息
     * @param book 图书对象
     * @return 是否更新成功
     */
    public boolean update(Book book) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE books SET isbn = ?, title = ?, author = ?, publisher = ?, publish_date = ?, " +
                        "category_id = ?, price = ?, total_count = ?, available_count = ?, description = ?, " +
                        "cover_image = ? WHERE book_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, book.getTitle());
            pstmt.setString(3, book.getAuthor());
            pstmt.setString(4, book.getPublisher());
            pstmt.setDate(5, book.getPublishDate() != null ? Date.valueOf(book.getPublishDate()) : null);
            pstmt.setObject(6, book.getCategoryId());
            pstmt.setBigDecimal(7, book.getPrice());
            pstmt.setInt(8, book.getTotalCount());
            pstmt.setInt(9, book.getAvailableCount());
            pstmt.setString(10, book.getDescription());
            pstmt.setString(11, book.getCoverImage());
            pstmt.setInt(12, book.getBookId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 删除图书
     * @param bookId 图书ID
     * @return 是否删除成功
     */
    public boolean delete(Integer bookId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM books WHERE book_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, bookId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 更新图书库存
     * @param bookId 图书ID
     * @param count 变化数量（正数表示增加，负数表示减少）
     * @return 是否更新成功
     */
    public boolean updateStock(Integer bookId, int count) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE books SET available_count = available_count + ? WHERE book_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, count);
            pstmt.setInt(2, bookId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 查询热门图书（按借阅量）
     * @param limit 返回数量
     * @return 图书列表
     */
    public List<Book> findPopularBooks(int limit) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT b.*, c.category_name FROM books b " +
                        "LEFT JOIN categories c ON b.category_id = c.category_id " +
                        "ORDER BY (b.total_count - b.available_count) DESC LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                books.add(resultSetToBook(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        
        return books;
    }
    
    /**
     * 将ResultSet转换为Book对象
     */
    private Book resultSetToBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setBookId(rs.getInt("book_id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setPublisher(rs.getString("publisher"));
        
        Date publishDate = rs.getDate("publish_date");
        if (publishDate != null) {
            book.setPublishDate(publishDate.toLocalDate());
        }
        
        book.setCategoryId(rs.getObject("category_id") != null ? rs.getInt("category_id") : null);
        book.setCategoryName(rs.getString("category_name"));
        
        BigDecimal price = rs.getBigDecimal("price");
        if (price != null) {
            book.setPrice(price);
        }
        
        book.setTotalCount(rs.getInt("total_count"));
        book.setAvailableCount(rs.getInt("available_count"));
        book.setDescription(rs.getString("description"));
        book.setCoverImage(rs.getString("cover_image"));
        
        Timestamp createTime = rs.getTimestamp("create_time");
        if (createTime != null) {
            book.setCreateTime(createTime.toLocalDateTime());
        }
        
        Timestamp updateTime = rs.getTimestamp("update_time");
        if (updateTime != null) {
            book.setUpdateTime(updateTime.toLocalDateTime());
        }
        
        return book;
    }
}

