package com.example.todo.controller;

import com.example.todo.service.WebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
@Slf4j
public class WebhookController {
    
    private final WebhookService webhookService;
    
    /**
     * 웹훅 상태 조회
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getWebhookStatus() {
        log.info("Webhook status requested");
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", webhookService.getWebhookStatus());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 웹훅 URL 등록
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerWebhook(@RequestBody Map<String, String> request) {
        String webhookUrl = request.get("url");
        
        if (webhookUrl == null || webhookUrl.trim().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "웹훅 URL이 필요합니다.");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        log.info("Registering webhook: {}", webhookUrl);
        webhookService.registerWebhook(webhookUrl);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "웹훅이 등록되었습니다.");
        response.put("url", webhookUrl);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 웹훅 URL 해제
     */
    @DeleteMapping("/unregister")
    public ResponseEntity<Map<String, Object>> unregisterWebhook(@RequestBody Map<String, String> request) {
        String webhookUrl = request.get("url");
        
        if (webhookUrl == null || webhookUrl.trim().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "웹훅 URL이 필요합니다.");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        log.info("Unregistering webhook: {}", webhookUrl);
        webhookService.unregisterWebhook(webhookUrl);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "웹훅이 해제되었습니다.");
        response.put("url", webhookUrl);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 전체 동기화 트리거
     */
    @PostMapping("/sync")
    public ResponseEntity<Map<String, Object>> triggerSync() {
        log.info("Manual sync triggered");
        
        webhookService.notifyBulkSync();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "동기화 요청을 전송했습니다.");
        
        return ResponseEntity.ok(response);
    }
}
