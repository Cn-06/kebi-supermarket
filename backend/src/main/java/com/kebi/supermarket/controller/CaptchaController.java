package com.kebi.supermarket.controller;

import com.kebi.supermarket.service.CaptchaService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/captcha")
public class CaptchaController {

    private final CaptchaService captchaService;

    public CaptchaController(CaptchaService captchaService) {
        this.captchaService = captchaService;
    }

    @GetMapping
    public Result<String> generateCaptcha(HttpSession session) {
        String captcha = captchaService.generateCaptcha(session);
        return Result.success(captcha);
    }
}