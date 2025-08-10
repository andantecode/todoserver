package com.example.todo.dto;

import com.example.todo.entity.Todo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "TODO 수정 요청 DTO")
public class TodoUpdateRequestDto {
    
    @Schema(description = "TODO 제목 (선택사항)", example = "수정된 제목")
    @Size(max = 255, message = "제목은 255자를 초과할 수 없습니다")
    private String title;
    
    @Schema(description = "TODO 설명 (선택사항)", example = "수정된 설명")
    @Size(max = 1000, message = "설명은 1000자를 초과할 수 없습니다")
    private String description;
    
    @Schema(description = "우선순위 (선택사항)", example = "MEDIUM", allowableValues = {"LOW", "MEDIUM", "HIGH"})
    private Todo.Priority priority;
    
    @Schema(description = "완료 상태 (선택사항)", example = "true")
    private Boolean completed;
}
