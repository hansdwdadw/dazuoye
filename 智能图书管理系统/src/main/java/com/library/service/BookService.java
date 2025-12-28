package com.library.service;

import com.library.dao.BookDAO;
import com.library.model.Book;

import java.util.List;

/**
 * 图书业务逻辑类
 */
public class BookService {
    private BookDAO bookDAO = new BookDAO();
    
    /**
     * 添加图书
     * @param book 图书对象
     * @return 是否添加成功
     */
    public boolean addBook(Book book) {
        // 初始化库存
        if (book.getTotalCount() == null || book.getTotalCount() < 0) {
            book.setTotalCount(0);
        }
        if (book.getAvailableCount() == null) {
            book.setAvailableCount(book.getTotalCount());
        }
        
        return bookDAO.add(book);
    }
    
    /**
     * 根据ID查询图书
     * @param bookId 图书ID
     * @return 图书对象
     */
    public Book findById(Integer bookId) {
        return bookDAO.findById(bookId);
    }
    
    /**
     * 分页查询图书列表
     * @param keyword 搜索关键词
     * @param categoryId 分类ID
     * @param sortBy 排序方式
     * @param page 页码
     * @param pageSize 每页数量
     * @return 图书列表
     */
    public List<Book> findList(String keyword, Integer categoryId, String sortBy, int page, int pageSize) {
        return bookDAO.findList(keyword, categoryId, sortBy, page, pageSize);
    }
    
    /**
     * 查询图书总数
     * @param keyword 搜索关键词
     * @param categoryId 分类ID
     * @return 总数
     */
    public int count(String keyword, Integer categoryId) {
        return bookDAO.count(keyword, categoryId);
    }
    
    /**
     * 更新图书信息
     * @param book 图书对象
     * @return 是否更新成功
     */
    public boolean updateBook(Book book) {
        return bookDAO.update(book);
    }
    
    /**
     * 删除图书
     * @param bookId 图书ID
     * @return 是否删除成功
     */
    public boolean deleteBook(Integer bookId) {
        // 检查是否还有未归还的借阅记录
        // 这里可以添加业务逻辑检查
        return bookDAO.delete(bookId);
    }
    
    /**
     * 借阅图书（减少库存）
     * @param bookId 图书ID
     * @return 是否成功
     */
    public boolean borrowBook(Integer bookId) {
        return bookDAO.updateStock(bookId, -1);
    }
    
    /**
     * 归还图书（增加库存）
     * @param bookId 图书ID
     * @return 是否成功
     */
    public boolean returnBook(Integer bookId) {
        return bookDAO.updateStock(bookId, 1);
    }
    
    /**
     * 查询热门图书
     * @param limit 返回数量
     * @return 图书列表
     */
    public List<Book> findPopularBooks(int limit) {
        return bookDAO.findPopularBooks(limit);
    }
}

