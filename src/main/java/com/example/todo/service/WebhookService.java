package com.example.todo.service;

import com.example.todo.entity.Todo;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Value;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class WebhookService {

    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);

    @Value("${app.webhook.rag-agent.url:http://localhost:5000}")
    private String ragAgentUrl;

    @Value("${app.webhook.enabled:true}")
    private boolean webhookEnabled;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final List<String> registeredWebhooks;

    public WebhookService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
        this.registeredWebhooks = new ArrayList<>();

        // 기본 RAG Agent 웹훅 등록
        this.registeredWebhooks.add("http://localhost:5000/webhook/todo-update");
    }

    /**
     * TODO 생성 시 웹훅 호출
     */
    public void notifyTodoCreated(Todo todo) {
        if (!webhookEnabled) {
            logger.debug("웹훅이 비활성화되어 있습니다.");
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("event", "todo.created");
        payload.put("id", todo.getId());
        payload.put("title", todo.getTitle());
        payload.put("description", todo.getDescription());
        payload.put("completed", todo.getCompleted());
        payload.put("priority", todo.getPriority().name());
        payload.put("createdAt", todo.getCreatedAt() != null ? todo.getCreatedAt().toString() : null);
        payload.put("updatedAt", todo.getUpdatedAt() != null ? todo.getUpdatedAt().toString() : null);
        payload.put("timestamp", System.currentTimeMillis());

        sendWebhookNotification(payload);
    }

    /**
     * TODO 업데이트 시 웹훅 호출
     */
    public void notifyTodoUpdated(Todo todo) {
        if (!webhookEnabled) {
            logger.debug("웹훅이 비활성화되어 있습니다.");
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("event", "todo.updated");
        payload.put("id", todo.getId());
        payload.put("title", todo.getTitle());
        payload.put("description", todo.getDescription());
        payload.put("completed", todo.getCompleted());
        payload.put("priority", todo.getPriority().name());
        payload.put("createdAt", todo.getCreatedAt() != null ? todo.getCreatedAt().toString() : null);
        payload.put("updatedAt", todo.getUpdatedAt() != null ? todo.getUpdatedAt().toString() : null);
        payload.put("timestamp", System.currentTimeMillis());

        sendWebhookNotification(payload);
    }

    /**
     * TODO 삭제 시 웹훅 호출
     */
    public void notifyTodoDeleted(Long todoId) {
        if (!webhookEnabled) {
            logger.debug("웹훅이 비활성화되어 있습니다.");
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("event", "todo.deleted");
        payload.put("todoId", todoId);
        payload.put("timestamp", System.currentTimeMillis());

        sendWebhookNotification(payload);
    }

    /**
     * 벌크 업데이트 시 전체 동기화 요청
     */
    public void notifyBulkSync() {
        if (!webhookEnabled) {
            logger.debug("웹훅이 비활성화되어 있습니다.");
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("event", "todo.bulk_sync");
        payload.put("timestamp", System.currentTimeMillis());

        sendWebhookNotification(payload);
    }

    /**
     * 웹훅 알림 전송
     */
    private void sendWebhookNotification(Map<String, Object> payload) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        for (String webhookUrl : registeredWebhooks) {
            try {
                HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
                restTemplate.postForEntity(webhookUrl, request, String.class);

                logger.info("웹훅 전송 성공: {} -> {}", payload.get("event"), webhookUrl);

            } catch (Exception e) {
                logger.warn("웹훅 전송 실패: {} -> {} (오류: {})",
                        payload.get("event"), webhookUrl, e.getMessage());
            }
        }
    }

    /**
     * 웹훅 URL 등록
     */
    public void registerWebhook(String webhookUrl) {
        if (!registeredWebhooks.contains(webhookUrl)) {
            registeredWebhooks.add(webhookUrl);
            logger.info("웹훅 등록: {}", webhookUrl);
        }
    }

    /**
     * 웹훅 URL 해제
     */
    public void unregisterWebhook(String webhookUrl) {
        registeredWebhooks.remove(webhookUrl);
        logger.info("웹훅 해제: {}", webhookUrl);
    }

    /**
     * 등록된 웹훅 목록 조회
     */
    public List<String> getRegisteredWebhooks() {
        return new ArrayList<>(registeredWebhooks);
    }

    /**
     * 웹훅 상태 확인
     */
    public Map<String, Object> getWebhookStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("enabled", webhookEnabled);
        status.put("registeredWebhooks", registeredWebhooks);
        status.put("ragAgentUrl", ragAgentUrl);
        return status;
    }
}