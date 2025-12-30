package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.model.entity.Payment;
import com.matsuzaka.gs_backend.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        Optional<Payment> payment = paymentService.findById(id);
        return payment.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public Payment createPayment(@RequestBody Payment payment) {
        return paymentService.save(payment);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(@PathVariable Long id, @RequestBody Payment paymentDetails) {
        Optional<Payment> paymentOptional = paymentService.findById(id);
        if (paymentOptional.isPresent()) {
            Payment payment = paymentOptional.get();
            // Update fields as needed
            return ResponseEntity.ok(paymentService.save(payment));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long id) {
        if (paymentService.findById(id).isPresent()) {
            paymentService.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 接收綠界回調
     * 注意：MediaType 必須設為 APPLICATION_FORM_URLENCODED
     * 且 SecurityConfig 必須 permitAll 這個路徑
     */
    @PostMapping(value = "/callback", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String handleCallback(@RequestParam Map<String, String> params) {
        System.out.println("===========================================");
        System.out.println("🔔 【重要】收到綠界回調！");
        System.out.println("⏰ 時間：" + java.time.LocalDateTime.now());
        System.out.println("📋 回調參數數量：" + params.size());
        System.out.println("📋 回調參數內容：");
        params.forEach((key, value) -> System.out.println("   " + key + " = " + value));
        System.out.println("===========================================");

        try {
            String result = paymentService.processCallback(params);

            System.out.println("===========================================");
            System.out.println("✅ 【重要】回調處理完成！");
            System.out.println("📤 回傳結果：" + result);
            System.out.println("===========================================");

            return result;
        } catch (Exception e) {
            System.out.println("===========================================");
            System.out.println("❌ 【重要】回調處理發生異常！");
            System.out.println("❌ 異常類型：" + e.getClass().getName());
            System.out.println("❌ 異常訊息：" + e.getMessage());
            System.out.println("===========================================");
            e.printStackTrace();
            return "0|ProcessError";
        }
    }

    /**
     * 處理 0 元訂單的確認 (User 端呼叫)
     */
    @PostMapping("/confirm-zero/{orderId}")
    public ResponseEntity<String> confirmZeroOrder(@PathVariable Long orderId) {
        paymentService.confirmZeroAmountOrder(orderId);
        return ResponseEntity.ok("Success");
    }

    /**
     * 健康檢查端點 - 確認綠界能否訪問此端點
     * 綠界在發送 /callback 前可以先測試此端點
     */
    @GetMapping("/health-check")
    public ResponseEntity<String> healthCheck() {
        String timestamp = java.time.LocalDateTime.now().toString();
        System.out.println("✅ 健康檢查端點被訪問 - " + timestamp);
        return ResponseEntity.ok("Backend is alive at " + timestamp);
    }

    /**
     * 綠界參數測試端點 - 接收 GET 請求用於測試
     * URL: /api/v1/payments/test-callback?MerchantTradeNo=xxx&RtnCode=1&TradeDate=xxx
     */
    @GetMapping("/test-callback")
    public ResponseEntity<String> testCallbackGet(
            @RequestParam(required = false) String MerchantTradeNo,
            @RequestParam(required = false) String RtnCode,
            @RequestParam(required = false) String TradeDate,
            @RequestParam Map<String, String> allParams) {

        System.out.println("===========================================");
        System.out.println("🧪 測試回調（GET）被訪問");
        System.out.println("⏰ 時間：" + java.time.LocalDateTime.now());
        System.out.println("📋 所有參數：" + allParams);
        System.out.println("===========================================");

        return ResponseEntity.ok("Test callback received. Params: " + allParams);
    }
}
