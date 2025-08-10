package com.example.todo;

import com.example.todo.entity.Todo;
import com.example.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final TodoRepository todoRepository;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("Initializing sample data...");
        
        if (todoRepository.count() == 0) {
            createSampleTodos();
            log.info("Sample data initialized successfully");
        } else {
            log.info("Sample data already exists, skipping initialization");
        }
    }
    
    private void createSampleTodos() {
        Todo todo1 = Todo.builder()
                .title("Spring Boot 프로젝트 설정")
                .description("TODO CRUD API 서버 개발을 위한 기본 설정")
                .priority(Todo.Priority.HIGH)
                .completed(true)
                .build();
        
        Todo todo2 = Todo.builder()
                .title("데이터베이스 설계")
                .description("H2 데이터베이스를 사용하여 Todo 엔티티 설계")
                .priority(Todo.Priority.MEDIUM)
                .completed(true)
                .build();
        
        Todo todo3 = Todo.builder()
                .title("REST API 구현")
                .description("CRUD 기능을 위한 RESTful API 엔드포인트 구현")
                .priority(Todo.Priority.HIGH)
                .completed(false)
                .build();
        
        Todo todo4 = Todo.builder()
                .title("테스트 코드 작성")
                .description("단위 테스트 및 통합 테스트 코드 작성")
                .priority(Todo.Priority.MEDIUM)
                .completed(false)
                .build();
        
        Todo todo5 = Todo.builder()
                .title("API 문서화")
                .description("Swagger를 사용한 API 문서 작성")
                .priority(Todo.Priority.LOW)
                .completed(false)
                .build();
        
        todoRepository.save(todo1);
        todoRepository.save(todo2);
        todoRepository.save(todo3);
        todoRepository.save(todo4);
        todoRepository.save(todo5);
        
        log.info("Created {} sample todos", 5);
    }
}
