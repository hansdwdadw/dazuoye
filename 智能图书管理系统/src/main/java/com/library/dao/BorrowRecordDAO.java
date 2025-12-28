package com.library.dao;

import com.library.model.BorrowRecord;
import com.library.util.DBUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 借阅记录数据访问对象
 */
public class BorrowRecordDAO {
    
    /**
     * 添加借阅记录
     * @param record 借阅记录对象
     * @return 是否添加成功
     */
    public boolean add(BorrowRecord record) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO borrow_records (user_id, book_id, borrow_date, due_date, status) " +
                        "VALUES (?, ?, NOW(), ?, 'borrowed')";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, record.getUserId());
            pstmt.setInt(2, record.getBookId());
            pstmt.setTimestamp(3, Timestamp.valueOf(record.getDueDate()));
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 根据用户ID查询借阅记录
     * @param userId 用户ID（如果为null，则查询所有用户的记录，用于管理员）
     * @param status 状态筛选（borrowed/returned/overdue）
     * @return 借阅记录列表
     */
    public List<BorrowRecord> findByUserId(Integer userId, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<BorrowRecord> records = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT br.*, u.username, b.title as book_title, b.isbn as book_isbn " +
                "FROM borrow_records br " +
                "JOIN users u ON br.user_id = u.user_id " +
                "JOIN books b ON br.book_id = b.book_id " +
                "WHERE 1=1"
            );
            
            List<Object> params = new ArrayList<>();
            if (userId != null) {
                sql.append(" AND br.user_id = ?");
                params.add(userId);
            }
            
            if (status != null && !status.isEmpty()) {
                sql.append(" AND br.status = ?");
                params.add(status);
            }
            sql.append(" ORDER BY br.borrow_date DESC");
            
            pstmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            rs = pstmt.executeQuery();
            while (rs.next()) {
                records.add(resultSetToBorrowRecord(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        
        return records;
    }
    
    /**
     * 归还图书
     * @param recordId 记录ID
     * @return 是否归还成功
     */
    public boolean returnBook(Integer recordId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE borrow_records SET return_date = NOW(), status = 'returned' WHERE record_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, recordId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 续借图书
     * @param recordId 记录ID
     * @param newDueDate 新的应还日期
     * @return 是否续借成功
     */
    public boolean renew(Integer recordId, LocalDateTime newDueDate) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE borrow_records SET due_date = ?, renew_count = renew_count + 1 WHERE record_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, Timestamp.valueOf(newDueDate));
            pstmt.setInt(2, recordId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(conn, pstmt, null);
        }
    }
    
    /**
     * 查询所有借阅记录（管理员功能）
     * @return 借阅记录列表
     */
    public List<BorrowRecord> findAll() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<BorrowRecord> records = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT br.*, u.username, b.title as book_title, b.isbn as book_isbn " +
                        "FROM borrow_records br " +
                        "JOIN users u ON br.user_id = u.user_id " +
                        "JOIN books b ON br.book_id = b.book_id " +
                        "ORDER BY br.borrow_date DESC LIMIT 50";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                records.add(resultSetToBorrowRecord(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        
        return records;
    }
    
    /**
     * 查询逾期记录
     * @return 逾期记录列表
     */
    public List<BorrowRecord> findOverdue() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<BorrowRecord> records = new ArrayList<>();
        
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT br.*, u.username, b.title as book_title, b.isbn as book_isbn " +
                        "FROM borrow_records br " +
                        "JOIN users u ON br.user_id = u.user_id " +
                        "JOIN books b ON br.book_id = b.book_id " +
                        "WHERE br.status = 'borrowed' AND br.due_date < NOW()";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                records.add(resultSetToBorrowRecord(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }
        
        return records;
    }
    
    /**
     * 将ResultSet转换为BorrowRecord对象
     */
    private BorrowRecord resultSetToBorrowRecord(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(rs.getInt("record_id"));
        record.setUserId(rs.getInt("user_id"));
        record.setBookId(rs.getInt("book_id"));
        record.setUsername(rs.getString("username"));
        record.setBookTitle(rs.getString("book_title"));
        record.setBookIsbn(rs.getString("book_isbn"));
        
        Timestamp borrowDate = rs.getTimestamp("borrow_date");
        if (borrowDate != null) {
            record.setBorrowDate(borrowDate.toLocalDateTime());
        }
        
        Timestamp dueDate = rs.getTimestamp("due_date");
        if (dueDate != null) {
            record.setDueDate(dueDate.toLocalDateTime());
        }
        
        Timestamp returnDate = rs.getTimestamp("return_date");
        if (returnDate != null) {
            record.setReturnDate(returnDate.toLocalDateTime());
        }
        
        record.setStatus(rs.getString("status"));
        record.setRenewCount(rs.getInt("renew_count"));
        
        BigDecimal fineAmount = rs.getBigDecimal("fine_amount");
        if (fineAmount != null) {
            record.setFineAmount(fineAmount);
        }
        
        record.setRemarks(rs.getString("remarks"));
        
        return record;
    }
}

