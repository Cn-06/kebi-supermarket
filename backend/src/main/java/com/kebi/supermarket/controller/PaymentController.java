package com.kebi.supermarket.controller;

import com.alipay.easysdk.kernel.util.ResponseChecker;
import com.alipay.easysdk.payment.page.models.AlipayTradePagePayResponse;
import com.alipay.easysdk.payment.wap.models.AlipayTradeWapPayResponse;
import com.kebi.supermarket.config.AlipayConfig;
import com.kebi.supermarket.entity.SalesOrder;
import com.kebi.supermarket.service.SalesOrderService;
import com.kebi.supermarket.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final SalesOrderService salesOrderService;
    private final AlipayConfig alipayConfig;

    public PaymentController(SalesOrderService salesOrderService, AlipayConfig alipayConfig) {
        this.salesOrderService = salesOrderService;
        this.alipayConfig = alipayConfig;
    }

    @PostMapping("/alipay")
    public Result<Map<String, Object>> createAlipayOrder(@RequestBody Map<String, Object> request) {
        try {
            Long orderId = ((Number) request.get("orderId")).longValue();
            String totalAmount = request.get("totalAmount").toString();

            SalesOrder order = salesOrderService.getById(orderId);
            if (order == null) {
                return Result.error(404, "订单不存在");
            }

            if (!"PENDING".equals(order.getStatus())) {
                return Result.error(400, "订单状态不支持支付");
            }

            if (alipayConfig.isConfigured()) {
                return createRealAlipayOrder(order, totalAmount);
            } else {
                return createSimulatedOrder(order, totalAmount);
            }
        } catch (Exception e) {
            log.error("创建支付宝订单失败: {}", e.getMessage(), e);
            return Result.error(500, "创建支付订单失败: " + e.getMessage());
        }
    }

    private Result<Map<String, Object>> createRealAlipayOrder(SalesOrder order, String totalAmount) {
        try {
            String outTradeNo = "SO" + order.getId() + System.currentTimeMillis();
            String subject = "克比超市订单-" + order.getOrderNo();
            String body = "订单号:" + order.getOrderNo() + ", 金额:" + totalAmount + "元";

            log.info("创建真实支付宝订单: outTradeNo={}, amount={}, subject={}", outTradeNo, totalAmount, subject);

            AlipayTradePagePayResponse response = com.alipay.easysdk.factory.Factory.Payment
                    .Page()
                    .pay(subject, outTradeNo, totalAmount, body);

            Map<String, Object> result = new HashMap<>();
            result.put("code", "10000");
            result.put("msg", "Success");
            result.put("tradeNo", outTradeNo);
            result.put("orderId", order.getId());
            result.put("totalAmount", totalAmount);
            result.put("qrCode", response.getBody());
            result.put("isRealPayment", true);
            result.put("alipayForm", response.getBody());

            log.info("真实支付宝订单创建成功: outTradeNo={}", outTradeNo);
            return Result.success(result);
        } catch (Exception e) {
            log.error("创建真实支付宝订单失败: {}", e.getMessage(), e);
            return Result.error(500, "创建真实支付订单失败: " + e.getMessage());
        }
    }

    private Result<Map<String, Object>> createSimulatedOrder(SalesOrder order, String totalAmount) {
        String tradeNo = UUID.randomUUID().toString().replace("-", "").substring(0, 24);

        Map<String, Object> result = new HashMap<>();
        result.put("code", "10000");
        result.put("msg", "Success");
        result.put("tradeNo", tradeNo);
        result.put("orderId", order.getId());
        result.put("totalAmount", totalAmount);
        result.put("qrCode", "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=" + tradeNo);
        result.put("isRealPayment", false);
        result.put("message", "沙箱环境：使用模拟支付");

        return Result.success(result);
    }

    @PostMapping("/alipay/callback")
    public Result<Map<String, Object>> alipayCallback(@RequestBody Map<String, Object> request) {
        try {
            Long orderId = ((Number) request.get("orderId")).longValue();
            String tradeStatus = (String) request.get("tradeStatus");

            SalesOrder order = salesOrderService.getById(orderId);
            if (order == null) {
                return Result.error(404, "订单不存在");
            }

            Map<String, Object> result = new HashMap<>();

            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                order.setStatus("PAID");
                order.setPayMethod("ALIPAY");
                salesOrderService.update(order);

                result.put("success", true);
                result.put("message", "支付成功");
                result.put("orderId", orderId);
                result.put("tradeStatus", tradeStatus);
                return Result.success(result);
            } else {
                result.put("success", false);
                result.put("message", "支付失败");
                result.put("tradeStatus", tradeStatus);
                return Result.error(400, "支付失败");
            }
        } catch (Exception e) {
            log.error("支付回调处理失败: {}", e.getMessage(), e);
            return Result.error(500, "处理失败: " + e.getMessage());
        }
    }

    @PostMapping("/alipay/simulate")
    public Result<Map<String, Object>> simulatePayment(@RequestBody Map<String, Object> request) {
        try {
            Long orderId = ((Number) request.get("orderId")).longValue();

            SalesOrder order = salesOrderService.getById(orderId);
            if (order == null) {
                return Result.error(404, "订单不存在");
            }

            order.setStatus("PAID");
            order.setPayMethod("ALIPAY");
            salesOrderService.update(order);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "支付成功（模拟）");
            result.put("orderId", orderId);
            result.put("tradeNo", "2026" + System.currentTimeMillis());
            result.put("tradeStatus", "TRADE_SUCCESS");

            return Result.success(result);
        } catch (Exception e) {
            log.error("模拟支付失败: {}", e.getMessage(), e);
            return Result.error(500, "模拟支付失败: " + e.getMessage());
        }
    }

    @GetMapping("/status/{orderId}")
    public Result<Map<String, Object>> checkPaymentStatus(@PathVariable("orderId") Long orderId) {
        try {
            SalesOrder order = salesOrderService.getById(orderId);
            if (order == null) {
                return Result.error(404, "订单不存在");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("orderId", orderId);
            result.put("status", order.getStatus());
            result.put("paid", "PAID".equals(order.getStatus()));

            return Result.success(result);
        } catch (Exception e) {
            log.error("查询支付状态失败: {}", e.getMessage(), e);
            return Result.error(500, "查询失败: " + e.getMessage());
        }
    }
}
