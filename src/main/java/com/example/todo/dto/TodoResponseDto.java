package com.example.todo.dto;

import com.example.todo.entity.Todo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@Schema(description = "TODO 응답 DTO")
public class TodoResponseDto {
    
    @Schema(description = "TODO ID", example = "1")
    private Long id;
    
    @Schema(description = "TODO 제목", example = "Spring Boot 학습")
    private String title;
    
    @Schema(description = "TODO 설명", example = "Spring Boot 기초부터 심화까지 학습")
    private String description;
    
    @Schema(description = "완료 상태", example = "false")
    private Boolean completed;
    
    @Schema(description = "우선순위", example = "HIGH")
    private Todo.Priority priority;
    
    @Schema(description = "생성일시", example = "2024-01-01T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "수정일시", example = "2024-01-01T15:45:00")
    private LocalDateTime updatedAt;
    
    public static TodoResponseDto from(Todo todo) {
        return TodoResponseDto.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .completed(todo.getCompleted())
                .priority(todo.getPriority())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .build();
    }
}
