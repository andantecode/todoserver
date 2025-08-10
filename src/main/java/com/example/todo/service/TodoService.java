package com.example.todo.service;

import com.example.todo.entity.Todo;
import com.example.todo.dto.TodoCreateRequestDto;
import com.example.todo.dto.TodoUpdateRequestDto;
import com.example.todo.dto.TodoResponseDto;
import com.example.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class TodoService {
    
    private final TodoRepository todoRepository;
    private final WebhookService webhookService;
    
    @Transactional
    public TodoResponseDto createTodo(TodoCreateRequestDto requestDto) {
        log.info("Creating new todo with title: {}", requestDto.getTitle());
        
        Todo todo = requestDto.toEntity();
        Todo savedTodo = todoRepository.save(todo);
        
        // 웹훅 알림 전송
        webhookService.notifyTodoCreated(
            savedTodo
        );
        
        log.info("Todo created successfully with ID: {}", savedTodo.getId());
        return TodoResponseDto.from(savedTodo);
    }
    
    public List<TodoResponseDto> getAllTodos() {
        log.info("Fetching all todos");
        
        return todoRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(TodoResponseDto::from)
                .collect(Collectors.toList());
    }
    
    public TodoResponseDto getTodoById(Long id) {
        log.info("Fetching todo with ID: {}", id);
        
        Todo todo = findTodoById(id);
        return TodoResponseDto.from(todo);
    }
    
    public List<TodoResponseDto> getTodosByCompleted(Boolean completed) {
        log.info("Fetching todos by completed status: {}", completed);
        
        return todoRepository.findByCompletedOrderByCreatedAtDesc(completed)
                .stream()
                .map(TodoResponseDto::from)
                .collect(Collectors.toList());
    }
    
    public List<TodoResponseDto> getTodosByPriority(Todo.Priority priority) {
        log.info("Fetching todos by priority: {}", priority);
        
        return todoRepository.findByPriorityOrderByCreatedAtDesc(priority)
                .stream()
                .map(TodoResponseDto::from)
                .collect(Collectors.toList());
    }
    
    public List<TodoResponseDto> searchTodos(String keyword) {
        log.info("Searching todos with keyword: {}", keyword);
        
        return todoRepository.findByTitleContainingOrDescriptionContaining(keyword)
                .stream()
                .map(TodoResponseDto::from)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public TodoResponseDto updateTodo(Long id, TodoUpdateRequestDto requestDto) {
        log.info("Updating todo with ID: {}", id);
        
        Todo todo = findTodoById(id);
        
        if (requestDto.getTitle() != null) {
            todo.updateTitle(requestDto.getTitle());
        }
        
        if (requestDto.getDescription() != null) {
            todo.updateDescription(requestDto.getDescription());
        }
        
        if (requestDto.getPriority() != null) {
            todo.updatePriority(requestDto.getPriority());
        }
        
        if (requestDto.getCompleted() != null) {
            todo.setCompleted(requestDto.getCompleted());
        }
        
        // 웹훅 알림 전송
        webhookService.notifyTodoUpdated(
            todo
        );
        
        log.info("Todo updated successfully with ID: {}", id);
        return TodoResponseDto.from(todo);
    }
    
    @Transactional
    public void deleteTodo(Long id) {
        log.info("Deleting todo with ID: {}", id);
        
        Todo todo = findTodoById(id);
        todoRepository.delete(todo);
        
        // 웹훅 알림 전송
        webhookService.notifyTodoDeleted(id);
        
        log.info("Todo deleted successfully with ID: {}", id);
    }
    
    @Transactional
    public TodoResponseDto toggleTodoCompleted(Long id) {
        log.info("Toggling completion status for todo with ID: {}", id);
        
        Todo todo = findTodoById(id);
        todo.toggleCompleted();
        
        // 웹훅 알림 전송
        webhookService.notifyTodoUpdated(
            todo
        );
        
        log.info("Todo completion status toggled successfully for ID: {}", id);
        return TodoResponseDto.from(todo);
    }
    
    public long getCompletedCount() {
        return todoRepository.countByCompleted(true);
    }
    
    public long getPendingCount() {
        return todoRepository.countByCompleted(false);
    }
    
    private Todo findTodoById(Long id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Todo not found with ID: {}", id);
                    return new IllegalArgumentException("해당 ID의 TODO를 찾을 수 없습니다: " + id);
                });
    }
}
