package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.service.CaptchaService;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;

@Service
public class CaptchaServiceImpl implements CaptchaService {

    private static final String CAPTCHA_SESSION_KEY = "captcha";
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final int CODE_LENGTH = 4;
    private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";

    @Override
    public String generateCaptcha(HttpSession session) {
        String captchaCode = generateCode();
        session.setAttribute(CAPTCHA_SESSION_KEY, captchaCode);
        return captchaCode;
    }

    @Override
    public boolean validateCaptcha(HttpSession session, String captcha) {
        if (captcha == null || captcha.isEmpty()) {
            return false;
        }
        String storedCaptcha = (String) session.getAttribute(CAPTCHA_SESSION_KEY);
        if (storedCaptcha == null) {
            return false;
        }
        return storedCaptcha.equalsIgnoreCase(captcha);
    }

    private String generateCode() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }
}