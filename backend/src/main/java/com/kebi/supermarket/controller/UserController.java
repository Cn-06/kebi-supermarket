package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.Member;
import com.kebi.supermarket.entity.User;
import com.kebi.supermarket.service.MemberService;
import com.kebi.supermarket.service.UserService;
import com.kebi.supermarket.util.JwtUtil;
import com.kebi.supermarket.util.Result;
import com.kebi.supermarket.util.ValidationUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final MemberService memberService;
    
    public UserController(UserService userService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, MemberService memberService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.memberService = memberService;
    }
    
    @GetMapping
    public Result<Map<String, Object>> getAllUsers(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        List<User> allUsers = userService.getAll();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            String searchKeyword = keyword.trim();
            allUsers = allUsers.stream()
                    .filter(u -> (u.getUsername() != null && u.getUsername().toLowerCase().contains(searchKeyword.toLowerCase())) ||
                                 (u.getRealName() != null && u.getRealName().contains(searchKeyword)))
                    .collect(Collectors.toList());
        }
        
        int total = allUsers.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        
        List<User> pageUsers;
        if (start >= total) {
            pageUsers = new ArrayList<>();
        } else {
            pageUsers = allUsers.subList(start, end);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageUsers);
        result.put("total", total);
        
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error(404, "用户不存在");
    }
    
    @PostMapping
    public Result<User> createUser(@RequestBody User user) {
        if (userService.getByUsername(user.getUsername()) != null) {
            return Result.error(400, "用户名已存在");
        }
        user.setStatus("ACTIVE");
        User savedUser = userService.save(user);
        return Result.success("创建成功", savedUser);
    }
    
    @PutMapping("/{id}")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        User updatedUser = userService.update(user);
        return Result.success("更新成功", updatedUser);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return Result.successWithMessage("删除成功");
    }
    
    @GetMapping("/role/{role}")
    public Result<List<User>> getUsersByRole(@PathVariable String role) {
        return Result.success(userService.getByRole(role));
    }
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody User user) {
        User found = userService.getByUsername(user.getUsername());
        if (found != null && "ACTIVE".equals(found.getStatus())) {
            String storedPassword = found.getPassword();
            if (storedPassword != null) {
                boolean passwordMatch = false;
                if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
                    passwordMatch = passwordEncoder.matches(user.getPassword(), storedPassword);
                } else {
                    passwordMatch = user.getPassword().equals(storedPassword);
                }
                if (passwordMatch) {
                    String token = jwtUtil.generateToken(found.getId(), found.getUsername(), found.getRole());
                    Map<String, Object> data = new HashMap<>();
                    data.put("token", token);
                    
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("id", found.getId());
                    userMap.put("username", found.getUsername());
                    userMap.put("realName", found.getRealName());
                    userMap.put("email", found.getEmail());
                    userMap.put("phone", found.getPhone());
                    userMap.put("role", found.getRole());
                    userMap.put("status", found.getStatus());
                    userMap.put("createdAt", found.getCreatedAt());
                    userMap.put("updatedAt", found.getUpdatedAt());
                    
                    if (found.getPhone() != null) {
                        Member member = memberService.getByPhone(found.getPhone());
                        if (member != null && "ACTIVE".equals(member.getStatus())) {
                            userMap.put("cardNo", member.getCardNo());
                            userMap.put("memberId", member.getId());
                            userMap.put("memberLevel", member.getLevel());
                            userMap.put("memberPoints", member.getPoints());
                        }
                    }
                    
                    data.put("user", userMap);
                    return Result.success(data);
                }
            }
            return Result.error(401, "密码错误");
        }
        return Result.error(401, "用户不存在或状态异常");
    }
    
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        String usernameError = ValidationUtil.validateUsername(user.getUsername());
        if (usernameError != null) {
            return Result.error(400, usernameError);
        }
        
        String passwordError = ValidationUtil.validatePassword(user.getPassword());
        if (passwordError != null) {
            return Result.error(400, passwordError);
        }
        
        String phoneError = ValidationUtil.validatePhone(user.getPhone());
        if (phoneError != null) {
            return Result.error(400, phoneError);
        }
        
        String emailError = ValidationUtil.validateEmail(user.getEmail());
        if (emailError != null) {
            return Result.error(400, emailError);
        }
        
        if (userService.getByUsername(user.getUsername()) != null) {
            return Result.error(400, "用户名已存在");
        }
        if (userService.getByPhone(user.getPhone()) != null) {
            return Result.error(400, "手机号已被注册");
        }
        user.setRole("CUSTOMER");
        user.setStatus("ACTIVE");
        User savedUser = userService.save(user);
        return Result.success("注册成功", savedUser);
    }
    
    @GetMapping("/hash/{password}")
    public Result<Map<String, String>> generateHash(@PathVariable String password) {
        String hash = passwordEncoder.encode(password);
        Map<String, String> result = new HashMap<>();
        result.put("password", password);
        result.put("hash", hash);
        return Result.success(result);
    }
}