package com.example.todo.dto;

import com.example.todo.entity.Todo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "TODO 생성 요청 DTO")
public class TodoCreateRequestDto {
    
    @Schema(description = "TODO 제목", example = "Spring Boot 학습", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "제목은 필수입니다")
    @Size(max = 255, message = "제목은 255자를 초과할 수 없습니다")
    private String title;
    
    @Schema(description = "TODO 설명", example = "Spring Boot 기초부터 심화까지 학습")
    @Size(max = 1000, message = "설명은 1000자를 초과할 수 없습니다")
    private String description;
    
    @Schema(description = "우선순위", example = "HIGH", allowableValues = {"LOW", "MEDIUM", "HIGH"})
    private Todo.Priority priority = Todo.Priority.MEDIUM;
    
    public Todo toEntity() {
        return Todo.builder()
                .title(this.title)
                .description(this.description)
                .priority(this.priority)
                .completed(false)
                .build();
    }
}
