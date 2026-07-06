package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.User;

import java.util.List;

public interface UserService {
    User login(String username, String password);
    User getById(Long id);
    User getByUsername(String username);
    User getByPhone(String phone);
    List<User> getAll();
    User save(User user);
    User update(User user);
    void delete(Long id);
    List<User> getByRole(String role);
}