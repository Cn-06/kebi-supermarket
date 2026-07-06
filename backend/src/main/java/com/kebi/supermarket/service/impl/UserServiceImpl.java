package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.User;
import com.kebi.supermarket.mapper.UserMapper;
import com.kebi.supermarket.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public UserServiceImpl() {
    }
    
    @Override
    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user != null && password != null) {
            String storedPassword = user.getPassword();
            if (storedPassword != null) {
                if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
                    boolean matches = passwordEncoder.matches(password, storedPassword);
                    if (matches) {
                        return user;
                    }
                } else {
                    if (password.equals(storedPassword)) {
                        return user;
                    }
                }
            }
        }
        return null;
    }
    
    @Override
    public User getById(Long id) {
        return userMapper.selectById(id);
    }
    
    @Override
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
    
    @Override
    public User getByPhone(String phone) {
        return userMapper.selectByPhone(phone);
    }
    
    @Override
    public List<User> getAll() {
        return userMapper.selectAll();
    }
    
    @Override
    public User save(User user) {
        if (user.getId() == null) {
            userMapper.insert(user);
        } else {
            userMapper.update(user);
        }
        return user;
    }
    
    @Override
    public User update(User user) {
        User existingUser = userMapper.selectById(user.getId());
        if (existingUser != null && user.getPassword() == null) {
            user.setPassword(existingUser.getPassword());
        }
        userMapper.update(user);
        return userMapper.selectById(user.getId());
    }
    
    @Override
    public void delete(Long id) {
        userMapper.delete(id);
    }
    
    @Override
    public List<User> getByRole(String role) {
        return userMapper.selectByRole(role);
    }
}