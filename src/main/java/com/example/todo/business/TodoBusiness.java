package com.example.todo.business;

import com.example.todo.dto.TodoCreateRequestDto;
import com.example.todo.dto.TodoResponseDto;
import com.example.todo.dto.TodoUpdateRequestDto;
import com.example.todo.entity.Todo;
import com.example.todo.service.TodoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class TodoBusiness {
    
    private final TodoService todoService;
    
    public TodoResponseDto createTodo(TodoCreateRequestDto requestDto) {
        log.info("Business: Processing todo creation request");
        
        // 비즈니스 규칙: 제목 앞뒤 공백 제거 및 정리
        requestDto.setTitle(requestDto.getTitle().trim());
        
        if (requestDto.getDescription() != null) {
            requestDto.setDescription(requestDto.getDescription().trim());
        }
        
        return todoService.createTodo(requestDto);
    }
    
    public List<TodoResponseDto> getAllTodos() {
        log.info("Business: Processing get all todos request");
        return todoService.getAllTodos();
    }
    
    public TodoResponseDto getTodoById(Long id) {
        log.info("Business: Processing get todo by id request: {}", id);
        validateTodoId(id);
        return todoService.getTodoById(id);
    }
    
    public List<TodoResponseDto> getTodosByStatus(String status) {
        log.info("Business: Processing get todos by status request: {}", status);
        
        Boolean completed = switch (status.toLowerCase()) {
            case "completed", "done" -> true;
            case "pending", "active", "incomplete" -> false;
            default -> throw new IllegalArgumentException("유효하지 않은 상태입니다: " + status + ". 'completed', 'done', 'pending', 'active', 'incomplete' 중 하나를 사용하세요.");
        };
        
        return todoService.getTodosByCompleted(completed);
    }
    
    public List<TodoResponseDto> getTodosByPriority(String priorityStr) {
        log.info("Business: Processing get todos by priority request: {}", priorityStr);
        
        Todo.Priority priority;
        try {
            priority = Todo.Priority.valueOf(priorityStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("유효하지 않은 우선순위입니다: " + priorityStr + ". 'LOW', 'MEDIUM', 'HIGH' 중 하나를 사용하세요.");
        }
        
        return todoService.getTodosByPriority(priority);
    }
    
    public List<TodoResponseDto> searchTodos(String keyword) {
        log.info("Business: Processing search todos request with keyword: {}", keyword);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("검색 키워드는 필수입니다.");
        }
        
        return todoService.searchTodos(keyword.trim());
    }
    
    public TodoResponseDto updateTodo(Long id, TodoUpdateRequestDto requestDto) {
        log.info("Business: Processing update todo request for id: {}", id);
        
        validateTodoId(id);
        
        // 비즈니스 규칙: 제목과 설명 앞뒤 공백 제거
        if (requestDto.getTitle() != null) {
            requestDto.setTitle(requestDto.getTitle().trim());
            if (requestDto.getTitle().isEmpty()) {
                throw new IllegalArgumentException("제목은 빈 문자열일 수 없습니다.");
            }
        }
        
        if (requestDto.getDescription() != null) {
            requestDto.setDescription(requestDto.getDescription().trim());
        }
        
        return todoService.updateTodo(id, requestDto);
    }
    
    public void deleteTodo(Long id) {
        log.info("Business: Processing delete todo request for id: {}", id);
        validateTodoId(id);
        todoService.deleteTodo(id);
    }
    
    public TodoResponseDto toggleTodoCompleted(Long id) {
        log.info("Business: Processing toggle todo completion for id: {}", id);
        validateTodoId(id);
        return todoService.toggleTodoCompleted(id);
    }
    
    public Map<String, Object> getTodoStatistics() {
        log.info("Business: Processing get todo statistics request");
        
        long completedCount = todoService.getCompletedCount();
        long pendingCount = todoService.getPendingCount();
        long totalCount = completedCount + pendingCount;
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCount", totalCount);
        statistics.put("completedCount", completedCount);
        statistics.put("pendingCount", pendingCount);
        
        if (totalCount > 0) {
            double completionRate = (double) completedCount / totalCount * 100;
            statistics.put("completionRate", Math.round(completionRate * 100.0) / 100.0);
        } else {
            statistics.put("completionRate", 0.0);
        }
        
        return statistics;
    }
    
    private void validateTodoId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("유효하지 않은 TODO ID입니다: " + id);
        }
    }
}
