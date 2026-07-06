package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.Member;
import com.kebi.supermarket.entity.User;
import com.kebi.supermarket.service.MemberService;
import com.kebi.supermarket.service.UserService;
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
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public MemberController(MemberService memberService, UserService userService, PasswordEncoder passwordEncoder) {
        this.memberService = memberService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public Result<Map<String, Object>> getAllMembers(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        List<Member> allMembers = memberService.getAll();
        
        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            allMembers = allMembers.stream()
                    .filter(m -> (m.getName() != null && m.getName().toLowerCase().contains(lowerKeyword)) ||
                                 (m.getPhone() != null && m.getPhone().contains(keyword)))
                    .collect(Collectors.toList());
        }
        
        int total = allMembers.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        
        List<Member> pageMembers;
        if (start >= total) {
            pageMembers = new ArrayList<>();
        } else {
            pageMembers = allMembers.subList(start, end);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageMembers);
        result.put("total", total);
        
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Member> getMemberById(@PathVariable Long id) {
        Member member = memberService.getById(id);
        if (member != null) {
            return Result.success(member);
        }
        return Result.error(404, "会员不存在");
    }

    @GetMapping("/card/{cardNo}")
    public Result<Member> getMemberByCardNo(@PathVariable String cardNo) {
        Member member = memberService.getByCardNo(cardNo);
        if (member != null) {
            return Result.success(member);
        }
        return Result.error(404, "会员不存在");
    }

    @GetMapping("/phone/{phone}")
    public Result<Member> getMemberByPhone(@PathVariable String phone) {
        Member member = memberService.getByPhone(phone);
        if (member != null) {
            return Result.success(member);
        }
        return Result.error(404, "会员不存在");
    }

    @GetMapping("/level/{level}")
    public Result<List<Member>> getMembersByLevel(@PathVariable String level) {
        return Result.success(memberService.getByLevel(level));
    }

    @PostMapping
    public Result<Member> createMember(@RequestBody Member member) {
        String cardNoError = ValidationUtil.validateCardNo(member.getCardNo());
        if (cardNoError != null) {
            return Result.error(400, cardNoError);
        }
        
        String phoneError = ValidationUtil.validatePhone(member.getPhone());
        if (phoneError != null) {
            return Result.error(400, phoneError);
        }
        
        String emailError = ValidationUtil.validateEmail(member.getEmail());
        if (emailError != null) {
            return Result.error(400, emailError);
        }
        
        String passwordError = ValidationUtil.validatePassword(member.getPassword());
        if (passwordError != null) {
            return Result.error(400, passwordError);
        }
        
        if (memberService.getByCardNo(member.getCardNo()) != null) {
            return Result.error(400, "会员卡编号已存在");
        }
        if (memberService.getByPhone(member.getPhone()) != null) {
            return Result.error(400, "手机号已注册");
        }
        
        // 检查是否存在对应的用户，如果存在则验证密码是否一致
        User existingUser = userService.getByPhone(member.getPhone());
        if (existingUser != null) {
            // 用户存在，验证密码是否一致
            boolean passwordMatch = false;
            if (existingUser.getPassword() != null) {
                if (existingUser.getPassword().startsWith("$2a$") || 
                    existingUser.getPassword().startsWith("$2b$") || 
                    existingUser.getPassword().startsWith("$2y$")) {
                    // 加密过的密码，使用PasswordEncoder匹配
                    passwordMatch = passwordEncoder.matches(member.getPassword(), existingUser.getPassword());
                } else {
                    // 未加密的密码，直接比较
                    passwordMatch = member.getPassword().equals(existingUser.getPassword());
                }
            }
            
            if (!passwordMatch) {
                return Result.error(400, "会员密码与用户密码不一致，请使用相同密码注册！");
            }
            
            // 同时更新 User 表中的 realName，使用会员注册时输入的名字
            existingUser.setRealName(member.getName());
            userService.update(existingUser);
        }
        
        member.setPoints(0);
        member.setLevel("BRONZE");
        member.setStatus("ACTIVE");
        Member savedMember = memberService.save(member);
        return Result.success("创建成功", savedMember);
    }

    @PutMapping("/{id}")
    public Result<Member> updateMember(@PathVariable Long id, @RequestBody Member member) {
        member.setId(id);
        Member updatedMember = memberService.update(member);
        return Result.success("更新成功", updatedMember);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteMember(@PathVariable Long id) {
        memberService.delete(id);
        return Result.successWithMessage("删除成功");
    }

    @PutMapping("/{id}/points")
    public Result<Void> updateMemberPoints(@PathVariable Long id, @RequestParam Integer points) {
        memberService.updatePoints(id, points);
        return Result.successWithMessage("积分更新成功");
    }

    @PostMapping("/{id}/recharge")
    public Result<Member> recharge(@PathVariable Long id, @RequestParam Integer amount) {
        if (amount <= 0) {
            return Result.error(400, "充值金额必须大于0");
        }
        Member member = memberService.getById(id);
        if (member == null) {
            return Result.error(404, "会员不存在");
        }
        memberService.updatePoints(id, amount);
        Member updatedMember = memberService.getById(id);
        return Result.success("充值成功", updatedMember);
    }

    @PostMapping("/login")
    public Result<Member> login(@RequestBody Member member) {
        Member found = memberService.getByPhone(member.getPhone());
        if (found != null && "ACTIVE".equals(found.getStatus())) {
            if (found.getPassword() != null && found.getPassword().equals(member.getPassword())) {
                return Result.success(found);
            } else if (found.getPassword() == null) {
                return Result.error(401, "请先设置密码");
            }
            return Result.error(401, "密码错误");
        }
        return Result.error(401, "会员不存在或状态异常");
    }

    @PutMapping("/{id}/password")
    public Result<Void> updatePassword(@PathVariable("id") Long id, @RequestParam("password") String password) {
        Member member = memberService.getById(id);
        if (member != null) {
            member.setPassword(password);
            memberService.update(member);
            return Result.successWithMessage("密码设置成功");
        }
        return Result.error(404, "会员不存在");
    }
}