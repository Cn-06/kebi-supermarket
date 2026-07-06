package com.kebi.supermarket.service;

import javax.servlet.http.HttpSession;

public interface CaptchaService {
    String generateCaptcha(HttpSession session);
    boolean validateCaptcha(HttpSession session, String captcha);
}