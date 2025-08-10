package com.example.todo.controller;

import com.example.todo.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@Slf4j
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    /**
     * 전체 통계 조회
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllStatistics() {
        log.info("Fetching all statistics");
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", statisticsService.getAllStatistics());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 상태별 통계
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatusStatistics() {
        log.info("Fetching status statistics");
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", statisticsService.getStatusStatistics());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 우선순위별 통계
     */
    @GetMapping("/priority")
    public ResponseEntity<Map<String, Object>> getPriorityStatistics() {
        log.info("Fetching priority statistics");
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", statisticsService.getPriorityStatistics());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 일별 완료율 통계
     */
    @GetMapping("/daily-completion")
    public ResponseEntity<Map<String, Object>> getDailyCompletionStatistics(
            @RequestParam(defaultValue = "7") int days) {
        log.info("Fetching daily completion statistics for {} days", days);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", statisticsService.getDailyCompletionStatistics(days));
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 월별 생산성 통계
     */
    @GetMapping("/monthly-productivity")
    public ResponseEntity<Map<String, Object>> getMonthlyProductivityStatistics(
            @RequestParam(defaultValue = "6") int months) {
        log.info("Fetching monthly productivity statistics for {} months", months);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", statisticsService.getMonthlyProductivityStatistics(months));
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 대시보드용 요약 통계
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStatistics() {
        log.info("Fetching dashboard statistics");
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", statisticsService.getDashboardStatistics());
        
        return ResponseEntity.ok(response);
    }
}
