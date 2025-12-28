package com.library.service;

import com.library.dao.UserDAO;
import com.library.model.User;
import com.library.util.MD5Util;
import com.library.util.StringUtil;

/**
 * 用户业务逻辑类
 */
public class UserService {
    private UserDAO userDAO = new UserDAO();
    
    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码（明文）
     * @return 用户对象，登录失败返回null
     */
    public User login(String username, String password) {
        if (StringUtil.isEmpty(username) || StringUtil.isEmpty(password)) {
            return null;
        }
        
        // 密码加密
        String encryptedPassword = MD5Util.md5(password);
        
        // 查询用户
        return userDAO.login(username, encryptedPassword);
    }
    
    /**
     * 用户注册
     * @param user 用户对象（密码为明文）
     * @return 是否注册成功
     */
    public boolean register(User user) {
        // 验证必填字段
        if (StringUtil.isEmpty(user.getUsername()) || StringUtil.isEmpty(user.getPassword()) 
            || StringUtil.isEmpty(user.getRealName())) {
            return false;
        }
        
        // 检查用户名是否已存在
        if (userDAO.existsByUsername(user.getUsername())) {
            return false;
        }
        
        // 密码加密
        user.setPassword(MD5Util.md5(user.getPassword()));
        
        // 设置默认值
        if (StringUtil.isEmpty(user.getRole())) {
            user.setRole("reader");
        }
        if (StringUtil.isEmpty(user.getStatus())) {
            user.setStatus("active");
        }
        
        // 保存用户
        return userDAO.register(user);
    }
    
    /**
     * 更新用户信息
     * @param user 用户对象
     * @return 是否更新成功
     */
    public boolean updateUser(User user) {
        if (user == null || user.getUserId() == null) {
            return false;
        }
        return userDAO.update(user);
    }
    
    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文）
     * @return 是否修改成功
     */
    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        if (StringUtil.isEmpty(oldPassword) || StringUtil.isEmpty(newPassword)) {
            return false;
        }
        
        // 验证旧密码
        User user = userDAO.findById(userId);
        if (user == null || !MD5Util.verify(oldPassword, user.getPassword())) {
            return false;
        }
        
        // 更新密码
        String encryptedPassword = MD5Util.md5(newPassword);
        return userDAO.updatePassword(userId, encryptedPassword);
    }
    
    /**
     * 根据ID查询用户
     * @param userId 用户ID
     * @return 用户对象
     */
    public User findById(Integer userId) {
        return userDAO.findById(userId);
    }
}

