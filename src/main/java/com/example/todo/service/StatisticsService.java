package com.example.todo.service;

import com.example.todo.entity.Todo;
import com.example.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class StatisticsService {
    
    private final TodoRepository todoRepository;
    
    /**
     * 전체 통계 조회
     */
    public Map<String, Object> getAllStatistics() {
        log.info("Generating comprehensive statistics");
        
        Map<String, Object> stats = new HashMap<>();
        
        // 기본 카운트
        long totalTodos = todoRepository.count();
        long completedTodos = todoRepository.countByCompleted(true);
        long pendingTodos = todoRepository.countByCompleted(false);
        
        stats.put("summary", Map.of(
            "total", totalTodos,
            "completed", completedTodos,
            "pending", pendingTodos,
            "completionRate", totalTodos > 0 ? Math.round((double) completedTodos / totalTodos * 100) : 0
        ));
        
        // 상태별 통계
        stats.put("status", getStatusStatistics());
        
        // 우선순위별 통계
        stats.put("priority", getPriorityStatistics());
        
        // 최근 활동
        stats.put("recentActivity", getRecentActivityStatistics());
        
        return stats;
    }
    
    /**
     * 상태별 통계
     */
    public Map<String, Object> getStatusStatistics() {
        long completed = todoRepository.countByCompleted(true);
        long pending = todoRepository.countByCompleted(false);
        long total = completed + pending;
        
        List<Map<String, Object>> statusData = Arrays.asList(
            Map.of("상태", "완료", "개수", completed, "percentage", total > 0 ? Math.round((double) completed / total * 100) : 0),
            Map.of("상태", "진행중", "개수", pending, "percentage", total > 0 ? Math.round((double) pending / total * 100) : 0)
        );
        
        return Map.of(
            "data", statusData,
            "summary", Map.of(
                "completed", completed,
                "pending", pending,
                "total", total
            )
        );
    }
    
    /**
     * 우선순위별 통계
     */
    public Map<String, Object> getPriorityStatistics() {
        long highPriority = todoRepository.countByPriority(Todo.Priority.HIGH);
        long mediumPriority = todoRepository.countByPriority(Todo.Priority.MEDIUM);
        long lowPriority = todoRepository.countByPriority(Todo.Priority.LOW);
        long total = highPriority + mediumPriority + lowPriority;
        
        List<Map<String, Object>> priorityData = Arrays.asList(
            Map.of("우선순위", "높음", "개수", highPriority, "percentage", total > 0 ? Math.round((double) highPriority / total * 100) : 0),
            Map.of("우선순위", "보통", "개수", mediumPriority, "percentage", total > 0 ? Math.round((double) mediumPriority / total * 100) : 0),
            Map.of("우선순위", "낮음", "개수", lowPriority, "percentage", total > 0 ? Math.round((double) lowPriority / total * 100) : 0)
        );
        
        return Map.of(
            "data", priorityData,
            "summary", Map.of(
                "high", highPriority,
                "medium", mediumPriority,
                "low", lowPriority,
                "total", total
            )
        );
    }
    
    /**
     * 일별 완료율 통계
     */
    public Map<String, Object> getDailyCompletionStatistics(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        List<Todo> recentTodos = todoRepository.findByCreatedAtAfter(startDate);
        
        // 날짜별 그룹화
        Map<String, List<Todo>> todosByDate = recentTodos.stream()
            .collect(Collectors.groupingBy(todo -> 
                todo.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            ));
        
        List<Map<String, Object>> dailyData = new ArrayList<>();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime date = LocalDateTime.now().minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String displayDate = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            
            List<Todo> dayTodos = todosByDate.getOrDefault(dateStr, Collections.emptyList());
            long dayTotal = dayTodos.size();
            long dayCompleted = dayTodos.stream().mapToLong(todo -> todo.getCompleted() ? 1 : 0).sum();
            
            dailyData.add(Map.of(
                "date", displayDate,
                "total", dayTotal,
                "completed", dayCompleted,
                "completionRate", dayTotal > 0 ? Math.round((double) dayCompleted / dayTotal * 100) : 0
            ));
        }
        
        return Map.of(
            "data", dailyData,
            "period", days + "일간",
            "summary", Map.of(
                "totalCreated", recentTodos.size(),
                "totalCompleted", recentTodos.stream().mapToLong(todo -> todo.getCompleted() ? 1 : 0).sum()
            )
        );
    }
    
    /**
     * 월별 생산성 통계
     */
    public Map<String, Object> getMonthlyProductivityStatistics(int months) {
        LocalDateTime startDate = LocalDateTime.now().minusMonths(months);
        List<Todo> todos = todoRepository.findByCreatedAtAfter(startDate);
        
        // 월별 그룹화
        Map<String, List<Todo>> todosByMonth = todos.stream()
            .collect(Collectors.groupingBy(todo -> 
                todo.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM"))
            ));
        
        List<Map<String, Object>> monthlyData = new ArrayList<>();
        
        for (int i = months - 1; i >= 0; i--) {
            LocalDateTime date = LocalDateTime.now().minusMonths(i);
            String monthStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            String displayMonth = date.format(DateTimeFormatter.ofPattern("MM월"));
            
            List<Todo> monthTodos = todosByMonth.getOrDefault(monthStr, Collections.emptyList());
            long monthTotal = monthTodos.size();
            long monthCompleted = monthTodos.stream().mapToLong(todo -> todo.getCompleted() ? 1 : 0).sum();
            
            monthlyData.add(Map.of(
                "month", displayMonth,
                "total", monthTotal,
                "completed", monthCompleted,
                "completionRate", monthTotal > 0 ? Math.round((double) monthCompleted / monthTotal * 100) : 0,
                "productivity", calculateProductivityScore(monthTodos)
            ));
        }
        
        return Map.of(
            "data", monthlyData,
            "period", months + "개월간"
        );
    }
    
    /**
     * 대시보드용 요약 통계
     */
    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // 오늘의 통계
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime tomorrow = today.plusDays(1);
        
        List<Todo> todayTodos = todoRepository.findByCreatedAtBetween(today, tomorrow);
        long todayTotal = todayTodos.size();
        long todayCompleted = todayTodos.stream().mapToLong(todo -> todo.getCompleted() ? 1 : 0).sum();
        
        dashboard.put("today", Map.of(
            "created", todayTotal,
            "completed", todayCompleted,
            "remaining", todayTotal - todayCompleted
        ));
        
        // 이번 주 통계
        LocalDateTime weekStart = LocalDateTime.now().minusDays(7);
        List<Todo> weekTodos = todoRepository.findByCreatedAtAfter(weekStart);
        long weekTotal = weekTodos.size();
        long weekCompleted = weekTodos.stream().mapToLong(todo -> todo.getCompleted() ? 1 : 0).sum();
        
        dashboard.put("thisWeek", Map.of(
            "created", weekTotal,
            "completed", weekCompleted,
            "completionRate", weekTotal > 0 ? Math.round((double) weekCompleted / weekTotal * 100) : 0
        ));
        
        // 급한 할 일
        long urgentTodos = todoRepository.countByPriorityAndCompleted(Todo.Priority.HIGH, false);
        dashboard.put("urgent", Map.of(
            "count", urgentTodos,
            "needsAttention", urgentTodos > 5
        ));
        
        // 전체 현황
        long totalTodos = todoRepository.count();
        long completedTodos = todoRepository.countByCompleted(true);
        
        dashboard.put("overall", Map.of(
            "total", totalTodos,
            "completed", completedTodos,
            "completionRate", totalTodos > 0 ? Math.round((double) completedTodos / totalTodos * 100) : 0,
            "efficiency", calculateOverallEfficiency()
        ));
        
        return dashboard;
    }
    
    /**
     * 최근 활동 통계
     */
    private Map<String, Object> getRecentActivityStatistics() {
        LocalDateTime lastWeek = LocalDateTime.now().minusDays(7);
        
        List<Todo> recentTodos = todoRepository.findByCreatedAtAfterOrUpdatedAtAfter(lastWeek, lastWeek);
        
        long recentCreated = recentTodos.stream()
            .mapToLong(todo -> todo.getCreatedAt().isAfter(lastWeek) ? 1 : 0)
            .sum();
        
        long recentUpdated = recentTodos.stream()
            .mapToLong(todo -> todo.getUpdatedAt().isAfter(lastWeek) && 
                              !todo.getCreatedAt().isAfter(lastWeek) ? 1 : 0)
            .sum();
        
        return Map.of(
            "recentCreated", recentCreated,
            "recentUpdated", recentUpdated,
            "period", "최근 7일간"
        );
    }
    
    /**
     * 생산성 점수 계산
     */
    private int calculateProductivityScore(List<Todo> todos) {
        if (todos.isEmpty()) return 0;
        
        long completed = todos.stream().mapToLong(todo -> todo.getCompleted() ? 1 : 0).sum();
        long high = todos.stream().mapToLong(todo -> todo.getPriority() == Todo.Priority.HIGH ? 1 : 0).sum();
        
        double completionRate = (double) completed / todos.size();
        double priorityWeight = Math.min(1.0, (double) high / todos.size() * 2);
        
        return (int) Math.round((completionRate * 0.7 + priorityWeight * 0.3) * 100);
    }
    
    /**
     * 전체 효율성 계산
     */
    private int calculateOverallEfficiency() {
        long total = todoRepository.count();
        if (total == 0) return 0;
        
        long completed = todoRepository.countByCompleted(true);
        long highPriority = todoRepository.countByPriority(Todo.Priority.HIGH);
        long highCompleted = todoRepository.countByPriorityAndCompleted(Todo.Priority.HIGH, true);
        
        double baseEfficiency = (double) completed / total;
        double priorityBonus = highPriority > 0 ? (double) highCompleted / highPriority * 0.2 : 0;
        
        return (int) Math.round((baseEfficiency + priorityBonus) * 100);
    }
}
