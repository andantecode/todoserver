package com.example.todo.controller;

import com.example.todo.business.TodoBusiness;
import com.example.todo.dto.TodoCreateRequestDto;
import com.example.todo.dto.TodoResponseDto;
import com.example.todo.dto.TodoUpdateRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
@Tag(name = "Todo API", description = "TODO 관리 API")
public class TodoController {
    
    private final TodoBusiness todoBusiness;
    
    @PostMapping
    @Operation(
            summary = "TODO 생성",
            description = "새로운 TODO를 생성합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "생성할 TODO 정보",
                    content = @Content(
                            schema = @Schema(implementation = TodoCreateRequestDto.class),
                            examples = @ExampleObject(
                                    name = "TODO 생성 예시",
                                    value = """
                                            {
                                            "title": "Spring Boot 학습",
                                            "description": "Spring Boot 기초부터 심화까지 학습",
                                            "priority": "HIGH"
                                    }"""
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "TODO 생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 입력 값")
    })
    public ResponseEntity<Map<String, Object>> createTodo(@Valid @RequestBody TodoCreateRequestDto requestDto) {
        log.info("Controller: Received create todo request");
        
        try {
            TodoResponseDto responseDto = todoBusiness.createTodo(requestDto);
            Map<String, Object> response = createSuccessResponse("TODO가 성공적으로 생성되었습니다.", responseDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            log.error("Controller: Invalid input for creating todo", e);
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
            
        } catch (Exception e) {
            log.error("Controller: Error creating todo", e);
            return ResponseEntity.internalServerError().body(createErrorResponse("TODO 생성 중 예상치 못한 오류가 발생했습니다."));
        }
    }
    
    @GetMapping
    @Operation(
            summary = "모든 TODO 조회",
            description = "등록된 모든 TODO를 조회합니다. 생성일 역순으로 정렬됩니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "TODO 목록 조회 성공")
    })
    public ResponseEntity<Map<String, Object>> getAllTodos() {
        log.info("Controller: Received get all todos request");
        
        try {
            List<TodoResponseDto> todos = todoBusiness.getAllTodos();
            Map<String, Object> response = createSuccessResponse("TODO 목록을 성공적으로 조회했습니다.", todos);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Controller: Error getting all todos", e);
            return ResponseEntity.internalServerError().body(createErrorResponse("TODO 목록 조회 중 오류가 발생했습니다."));
        }
    }
    
    @GetMapping("/{id}")
    @Operation(
            summary = "TODO 상세 조회",
            description = "ID로 특정 TODO를 조회합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "TODO 조회 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 ID 형식"),
            @ApiResponse(responseCode = "404", description = "TODO를 찾을 수 없음")
    })
    public ResponseEntity<Map<String, Object>> getTodoById(
            @Parameter(description = "TODO ID", example = "1")
            @PathVariable Long id) {
        log.info("Controller: Received get todo by id request: {}", id);
        
        try {
            TodoResponseDto todo = todoBusiness.getTodoById(id);
            Map<String, Object> response = createSuccessResponse("TODO를 성공적으로 조회했습니다.", todo);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.error("Controller: Invalid request for getting todo with id: {}", id, e);
            
            // ID validation 에러인지 Not Found 에러인지 구분
            if (e.getMessage().contains("찾을 수 없습니다") || e.getMessage().contains("존재하지 않습니다")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse(e.getMessage()));
            } else {
                return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
            }
            
        } catch (Exception e) {
            log.error("Controller: Error getting todo by id: {}", id, e);
            return ResponseEntity.internalServerError().body(createErrorResponse("TODO 조회 중 오류가 발생했습니다."));
        }
    }
    
    @GetMapping("/status/{status}")
    @Operation(
            summary = "상태별 TODO 조회",
            description = "완료 상태에 따라 TODO를 조회합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "상태별 TODO 조회 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 상태 값")
    })
    public ResponseEntity<Map<String, Object>> getTodosByStatus(
            @Parameter(description = "상태 (예: completed, pending, done, active)", example = "completed")
            @PathVariable String status) {
        log.info("Controller: Received get todos by status request: {}", status);
        
        try {
            List<TodoResponseDto> todos = todoBusiness.getTodosByStatus(status);
            Map<String, Object> response = createSuccessResponse("상태별 TODO 목록을 성공적으로 조회했습니다.", todos);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.error("Controller: Invalid status: {}", status, e);
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
            
        } catch (Exception e) {
            log.error("Controller: Error getting todos by status: {}", status, e);
            return ResponseEntity.internalServerError().body(createErrorResponse("상태별 TODO 조회 중 오류가 발생했습니다."));
        }
    }
    
    @GetMapping("/priority/{priority}")
    @Operation(
            summary = "우선순위별 TODO 조회",
            description = "우선순위에 따라 TODO를 조회합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "우선순위별 TODO 조회 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 우선순위 값")
    })
    public ResponseEntity<Map<String, Object>> getTodosByPriority(
            @Parameter(description = "우선순위 (LOW, MEDIUM, HIGH)", example = "HIGH")
            @PathVariable String priority) {
        log.info("Controller: Received get todos by priority request: {}", priority);
        
        try {
            List<TodoResponseDto> todos = todoBusiness.getTodosByPriority(priority);
            Map<String, Object> response = createSuccessResponse("우선순위별 TODO 목록을 성공적으로 조회했습니다.", todos);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.error("Controller: Invalid priority: {}", priority, e);
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
            
        } catch (Exception e) {
            log.error("Controller: Error getting todos by priority: {}", priority, e);
            return ResponseEntity.internalServerError().body(createErrorResponse("우선순위별 TODO 조회 중 오류가 발생했습니다."));
        }
    }
    
    @GetMapping("/search")
    @Operation(
            summary = "TODO 검색",
            description = "제목이나 설명에서 키워드를 검색합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "TODO 검색 성공"),
            @ApiResponse(responseCode = "400", description = "검색 키워드 필수")
    })
    public ResponseEntity<Map<String, Object>> searchTodos(
            @Parameter(description = "검색 키워드", example = "Spring")
            @RequestParam String keyword) {
        log.info("Controller: Received search todos request with keyword: {}", keyword);
        
        try {
            List<TodoResponseDto> todos = todoBusiness.searchTodos(keyword);
            Map<String, Object> response = createSuccessResponse("TODO 검색을 성공적으로 완료했습니다.", todos);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.error("Controller: Invalid search keyword: {}", keyword, e);
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
            
        } catch (Exception e) {
            log.error("Controller: Error searching todos with keyword: {}", keyword, e);
            return ResponseEntity.internalServerError().body(createErrorResponse("TODO 검색 중 오류가 발생했습니다."));
        }
    }
    
    @PutMapping("/{id}")
    @Operation(
            summary = "TODO 수정",
            description = "TODO 정보를 수정합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "수정할 TODO 정보",
                    content = @Content(
                            schema = @Schema(implementation = TodoUpdateRequestDto.class),
                            examples = @ExampleObject(
                                    name = "TODO 수정 예시",
                                    value = """
                                            {
                                            "title": "수정된 제목",
                                            "description": "수정된 설명",
                                            "priority": "MEDIUM",
                                            "completed": true
                                    }"""
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "TODO 수정 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 입력 값"),
            @ApiResponse(responseCode = "404", description = "TODO를 찾을 수 없음")
    })
    public ResponseEntity<Map<String, Object>> updateTodo(
            @Parameter(description = "TODO ID", example = "1")
            @PathVariable Long id, 
            @Valid @RequestBody TodoUpdateRequestDto requestDto) {
        log.info("Controller: Received update todo request for id: {}", id);
        
        try {
            TodoResponseDto responseDto = todoBusiness.updateTodo(id, requestDto);
            Map<String, Object> response = createSuccessResponse("TODO가 성공적으로 수정되었습니다.", responseDto);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.error("Controller: Invalid request for updating todo with id: {}", id, e);
            
            // ID validation 에러인지 Not Found 에러인지 구분
            if (e.getMessage().contains("찾을 수 없습니다") || e.getMessage().contains("존재하지 않습니다")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse(e.getMessage()));
            } else {
                return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
            }
            
        } catch (Exception e) {
            log.error("Controller: Error updating todo with id: {}", id, e);
            return ResponseEntity.internalServerError().body(createErrorResponse("TODO 수정 중 오류가 발생했습니다."));
        }
    }
    
    @DeleteMapping("/{id}")
    @Operation(
            summary = "TODO 삭제",
            description = "TODO를 삭제합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "TODO 삭제 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 ID 형식"),
            @ApiResponse(responseCode = "404", description = "TODO를 찾을 수 없음")
    })
    public ResponseEntity<Map<String, Object>> deleteTodo(
            @Parameter(description = "TODO ID", example = "1")
            @PathVariable Long id) {
        log.info("Controller: Received delete todo request for id: {}", id);
        
        try {
            todoBusiness.deleteTodo(id);
            Map<String, Object> response = createSuccessResponse("TODO가 성공적으로 삭제되었습니다.", null);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.error("Controller: Invalid request for deleting todo with id: {}", id, e);
            
            // ID validation 에러인지 Not Found 에러인지 구분
            if (e.getMessage().contains("찾을 수 없습니다") || e.getMessage().contains("존재하지 않습니다")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse(e.getMessage()));
            } else {
                return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
            }
            
        } catch (Exception e) {
            log.error("Controller: Error deleting todo with id: {}", id, e);
            return ResponseEntity.internalServerError().body(createErrorResponse("TODO 삭제 중 오류가 발생했습니다."));
        }
    }
    
    @PatchMapping("/{id}/toggle")
    @Operation(
            summary = "TODO 완료 상태 토글",
            description = "TODO의 완료 상태를 반대로 변경합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "TODO 완료 상태 변경 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 ID 형식"),
            @ApiResponse(responseCode = "404", description = "TODO를 찾을 수 없음")
    })
    public ResponseEntity<Map<String, Object>> toggleTodoCompleted(
            @Parameter(description = "TODO ID", example = "1")
            @PathVariable Long id) {
        log.info("Controller: Received toggle todo completion request for id: {}", id);
        
        try {
            TodoResponseDto responseDto = todoBusiness.toggleTodoCompleted(id);
            Map<String, Object> response = createSuccessResponse("TODO 완료 상태가 성공적으로 변경되었습니다.", responseDto);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.error("Controller: Invalid request for toggling todo with id: {}", id, e);
            
            // ID validation 에러인지 Not Found 에러인지 구분
            if (e.getMessage().contains("찾을 수 없습니다") || e.getMessage().contains("존재하지 않습니다")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse(e.getMessage()));
            } else {
                return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
            }
            
        } catch (Exception e) {
            log.error("Controller: Error toggling todo completion with id: {}", id, e);
            return ResponseEntity.internalServerError().body(createErrorResponse("TODO 완료 상태 변경 중 오류가 발생했습니다."));
        }
    }
    
    @GetMapping("/statistics")
    @Operation(
            summary = "TODO 통계",
            description = "TODO 통계 정보를 조회합니다. (전체, 완료, 미완료 개수 및 완료율)",
            tags = {"Statistics API"}
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "TODO 통계 조회 성공")
    })
    public ResponseEntity<Map<String, Object>> getTodoStatistics() {
        log.info("Controller: Received get todo statistics request");
        
        try {
            Map<String, Object> statistics = todoBusiness.getTodoStatistics();
            Map<String, Object> response = createSuccessResponse("TODO 통계를 성공적으로 조회했습니다.", statistics);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Controller: Error getting todo statistics", e);
            return ResponseEntity.internalServerError().body(createErrorResponse("TODO 통계 조회 중 오류가 발생했습니다."));
        }
    }
    
    private Map<String, Object> createSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        response.put("timestamp", java.time.LocalDateTime.now());
        return response;
    }
    
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("data", null);
        response.put("timestamp", java.time.LocalDateTime.now());
        return response;
    }
}
