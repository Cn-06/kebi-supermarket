package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.User;
import com.kebi.supermarket.service.UserService;
import com.kebi.supermarket.util.JwtUtil;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final UserService userService;
    private final JwtUtil jwtUtil;
    
    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        
        User user = userService.login(username, password);
        if (user != null) {
            String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);
            return Result.success(data);
        }
        return Result.error(401, "用户名或密码错误");
    }
    
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        if (userService.getByUsername(user.getUsername()) != null) {
            return Result.error(400, "用户名已存在");
        }
        user.setRole("EMPLOYEE");
        user.setStatus("ACTIVE");
        User savedUser = userService.save(user);
        return Result.success("注册成功", savedUser);
    }
    
    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestHeader("Authorization") String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            User user = userService.getById(userId);
            if (user != null) {
                return Result.success(user);
            }
        }
        return Result.error(401, "未授权");
    }
}