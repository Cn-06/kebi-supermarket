package com.kebi.supermarket.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final int MAX_REQUESTS_PER_MINUTE = 60;
    private static final int LOCKOUT_DURATION_MINUTES = 5;

    private static class RequestInfo {
        int count;
        long timestamp;
        long lockoutEndTime;
    }

    private final Map<String, RequestInfo> requestCounts = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        
        if (path.contains("/api/auth/login")) {
            return true;
        }

        String clientId = getClientId(request);
        RequestInfo info = requestCounts.computeIfAbsent(clientId, k -> new RequestInfo());

        if (info.lockoutEndTime > System.currentTimeMillis()) {
            response.setStatus(429);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":429,\"message\":\"请求过于频繁，请稍后再试\"}");
            return false;
        }

        long now = System.currentTimeMillis();
        
        if (now - info.timestamp > 60000) {
            info.count = 1;
            info.timestamp = now;
        } else {
            info.count++;
            if (info.count > MAX_REQUESTS_PER_MINUTE) {
                info.lockoutEndTime = now + LOCKOUT_DURATION_MINUTES * 60000;
                response.setStatus(429);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":429,\"message\":\"请求过于频繁，请" + LOCKOUT_DURATION_MINUTES + "分钟后再试\"}");
                return false;
            }
        }

        return true;
    }

    private String getClientId(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}