package com.kebi.supermarket.util;

import java.security.SecureRandom;
import java.util.Base64;

public class SecretKeyGenerator {
    
    public static String generateSecretKey(int length) {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[length];
        random.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
    
    public static String generate256BitKey() {
        return generateSecretKey(32);
    }
    
    public static String generate512BitKey() {
        return generateSecretKey(64);
    }
    
    public static void main(String[] args) {
        System.out.println("256-bit Secret Key: " + generate256BitKey());
        System.out.println("512-bit Secret Key: " + generate512BitKey());
    }
}