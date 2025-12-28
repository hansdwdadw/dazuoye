-- 智能图书管理系统 - 初始数据脚本（修复版）
-- 在database.sql执行后运行此脚本
-- 注意：请在MySQL命令行中先执行：SET NAMES utf8mb4;

USE library_db;

-- 设置字符编码（重要！）
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 插入图书分类
INSERT INTO categories (category_name, description) VALUES
('计算机', '计算机科学、编程、软件开发等相关图书'),
('文学', '小说、散文、诗歌等文学作品'),
('历史', '历史、传记、考古等相关图书'),
('科学', '自然科学、数学、物理、化学等'),
('艺术', '绘画、音乐、设计等艺术类图书'),
('经济', '经济学、金融、管理等相关图书'),
('教育', '教育理论、教学方法等相关图书'),
('哲学', '哲学、思想、逻辑等相关图书'),
('心理学', '心理学、心理分析、心理健康等相关图书'),
('医学', '医学、临床、护理、保健等相关图书'),
('法律', '法律、法规、案例分析等相关图书'),
('其他', '其他类别图书');

-- 插入管理员账号（密码：admin123，使用MD5加密）
INSERT INTO users (username, password, real_name, gender, phone, email, role, status) VALUES
('admin', '21232f297a57a5a743894a0e4a801fc3', '系统管理员', '男', '13800138000', 'admin@library.com', 'admin', 'active'),
('admin2', '21232f297a57a5a743894a0e4a801fc3', '副管理员', '女', '13800138010', 'admin2@library.com', 'admin', 'active'),
('admin3', '21232f297a57a5a743894a0e4a801fc3', '图书管理员', '男', '13800138011', 'admin3@library.com', 'admin', 'active');

-- 插入测试用户（密码：user123）
INSERT INTO users (username, password, real_name, gender, phone, email, role, status) VALUES
('user001', 'ee11cbb19052e40b07aac0ca060c23ee', '张三', '男', '13800138001', 'user001@example.com', 'reader', 'active'),
('user002', 'ee11cbb19052e40b07aac0ca060c23ee', '李四', '女', '13800138002', 'user002@example.com', 'reader', 'active'),
('user003', 'ee11cbb19052e40b07aac0ca060c23ee', '王五', '男', '13800138003', 'user003@example.com', 'reader', 'active'),
('user004', 'ee11cbb19052e40b07aac0ca060c23ee', '赵六', '女', '13800138004', 'user004@example.com', 'reader', 'active'),
('user005', 'ee11cbb19052e40b07aac0ca060c23ee', '孙七', '男', '13800138005', 'user005@example.com', 'reader', 'active');

-- 插入示例图书（简化版，只插入少量数据用于测试）
INSERT INTO books (isbn, title, author, publisher, publish_date, category_id, price, total_count, available_count, description, cover_image) VALUES
('978-7-111-12345-6', 'Java编程思想', 'Bruce Eckel', '机械工业出版社', '2020-01-01', 1, 128.00, 10, 8, 'Java编程经典教材', 'images/default-book-cover.svg'),
('978-7-111-12346-7', '深入理解计算机系统', 'Randal E. Bryant', '机械工业出版社', '2019-06-01', 1, 139.00, 8, 5, '计算机系统经典教材', 'images/default-book-cover.svg'),
('978-7-02-123456-7', '红楼梦', '曹雪芹', '人民文学出版社', '2018-01-01', 2, 68.00, 15, 12, '中国古典四大名著之一', 'images/default-book-cover.svg'),
('978-7-100-12345-6', '中国通史', '吕思勉', '商务印书馆', '2019-01-01', 3, 88.00, 8, 6, '系统介绍中国历史的经典著作', 'images/default-book-cover.svg');

-- 插入示例借阅记录（简化版）
INSERT INTO borrow_records (user_id, book_id, borrow_date, due_date, return_date, status, renew_count, fine_amount, remarks) VALUES
(4, 1, '2024-01-01 10:00:00', '2024-01-31 23:59:59', NULL, 'borrowed', 0, 0.00, '正常借阅'),
(5, 2, '2024-01-05 14:30:00', '2024-02-04 23:59:59', NULL, 'borrowed', 1, 0.00, '已续借一次'),
(4, 3, '2024-01-08 11:20:00', '2024-01-18 23:59:59', '2024-01-15 16:00:00', 'returned', 0, 0.00, '提前归还');

