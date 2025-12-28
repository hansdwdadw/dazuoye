package com.library.service;

import com.library.dao.BorrowRecordDAO;
import com.library.dao.BookDAO;
import com.library.model.BorrowRecord;
import com.library.util.DateUtil;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 借阅业务逻辑类
 */
public class BorrowService {
    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();
    private BookDAO bookDAO = new BookDAO();
    
    // 借阅期限（天）
    private static final int BORROW_DAYS = 30;
    // 续借期限（天）
    private static final int RENEW_DAYS = 15;
    // 最大续借次数
    private static final int MAX_RENEW_COUNT = 1;
    // 逾期罚金（每天）
    private static final double FINE_PER_DAY = 1.0;
    
    /**
     * 借阅图书
     * @param userId 用户ID
     * @param bookId 图书ID
     * @return 是否借阅成功
     */
    public boolean borrowBook(Integer userId, Integer bookId) {
        // 检查图书库存
        com.library.model.Book book = bookDAO.findById(bookId);
        if (book == null || book.getAvailableCount() <= 0) {
            return false;
        }
        
        // 创建借阅记录
        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowDate(LocalDateTime.now());
        record.setDueDate(LocalDateTime.now().plusDays(BORROW_DAYS));
        record.setStatus("borrowed");
        
        // 开启事务
        // 这里简化处理，实际应该使用事务管理
        boolean success = borrowRecordDAO.add(record);
        if (success) {
            // 减少图书库存
            bookDAO.updateStock(bookId, -1);
        }
        
        return success;
    }
    
    /**
     * 归还图书
     * @param recordId 借阅记录ID
     * @return 是否归还成功
     */
    public boolean returnBook(Integer recordId) {
        BorrowRecord record = borrowRecordDAO.findAll().stream()
            .filter(r -> r.getRecordId().equals(recordId))
            .findFirst()
            .orElse(null);
        
        if (record == null) {
            return false;
        }
        
        // 更新借阅记录
        boolean success = borrowRecordDAO.returnBook(recordId);
        if (success) {
            // 增加图书库存
            bookDAO.updateStock(record.getBookId(), 1);
        }
        
        return success;
    }
    
    /**
     * 续借图书
     * @param recordId 借阅记录ID
     * @return 是否续借成功
     */
    public boolean renewBook(Integer recordId) {
        BorrowRecord record = borrowRecordDAO.findAll().stream()
            .filter(r -> r.getRecordId().equals(recordId))
            .findFirst()
            .orElse(null);
        
        if (record == null) {
            return false;
        }
        
        // 检查续借次数
        if (record.getRenewCount() >= MAX_RENEW_COUNT) {
            return false;
        }
        
        // 计算新的应还日期
        LocalDateTime newDueDate = record.getDueDate().plusDays(RENEW_DAYS);
        
        return borrowRecordDAO.renew(recordId, newDueDate);
    }
    
    /**
     * 查询用户的借阅记录
     * @param userId 用户ID
     * @param status 状态筛选
     * @return 借阅记录列表
     */
    public List<BorrowRecord> findUserRecords(Integer userId, String status) {
        return borrowRecordDAO.findByUserId(userId, status);
    }
    
    /**
     * 计算逾期罚金
     * @param record 借阅记录
     * @return 罚金金额
     */
    public double calculateFine(BorrowRecord record) {
        if (!"borrowed".equals(record.getStatus())) {
            return 0.0;
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (record.getDueDate().isBefore(now)) {
            long days = DateUtil.daysBetween(record.getDueDate().toLocalDate(), now.toLocalDate());
            return days * FINE_PER_DAY;
        }
        
        return 0.0;
    }
}

