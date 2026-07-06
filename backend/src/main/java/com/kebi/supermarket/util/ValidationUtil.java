package com.kebi.supermarket.util;

import java.util.regex.Pattern;

public class ValidationUtil {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z\\d]{6,20}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Pattern CARD_NO_PATTERN = Pattern.compile("^[A-Za-z0-9]{8,20}$");

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return true;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    public static boolean isValidCardNo(String cardNo) {
        return cardNo != null && CARD_NO_PATTERN.matcher(cardNo).matches();
    }

    public static String validatePhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return "手机号不能为空";
        }
        if (!isValidPhone(phone)) {
            return "请输入有效的手机号";
        }
        return null;
    }

    public static String validateEmail(String email) {
        if (email != null && !email.isEmpty() && !isValidEmail(email)) {
            return "请输入有效的邮箱地址";
        }
        return null;
    }

    public static String validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return "密码不能为空";
        }
        if (password.length() < 6) {
            return "密码长度不能少于6位";
        }
        if (password.length() > 20) {
            return "密码长度不能超过20位";
        }
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            return "密码必须包含字母和数字";
        }
        return null;
    }

    public static String validateUsername(String username) {
        if (username == null || username.isEmpty()) {
            return "用户名不能为空";
        }
        if (!isValidUsername(username)) {
            return "用户名只能包含字母、数字和下划线，长度3-20位";
        }
        return null;
    }

    public static String validateCardNo(String cardNo) {
        if (cardNo == null || cardNo.isEmpty()) {
            return "会员卡编号不能为空";
        }
        if (!isValidCardNo(cardNo)) {
            return "会员卡编号只能包含字母和数字，长度8-20位";
        }
        return null;
    }
}