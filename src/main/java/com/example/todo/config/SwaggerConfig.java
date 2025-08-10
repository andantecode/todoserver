package com.example.todo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("로컬 개발 서버"),
                        new Server().url("https://api.example.com").description("운영 서버")
                ))
                .tags(List.of(
                        new Tag().name("Todo API").description("TODO 관리 API"),
                        new Tag().name("Statistics API").description("TODO 통계 API")
                ));
    }
    
    private Info apiInfo() {
        return new Info()
                .title("TODO CRUD API")
                .description("""
                        ### 🚀 TODO 관리 시스템 API
                        
                        Spring Boot 기반의 TODO CRUD API 서버입니다.
                        
                        #### 📋 주요 기능
                        - ✅ TODO 생성, 조회, 수정, 삭제 (CRUD)
                        - ✅ 완료 상태별 TODO 조회
                        - ✅ 우선순위별 TODO 조회
                        - ✅ TODO 검색 기능
                        - ✅ TODO 완료 상태 토글
                        - ✅ TODO 통계 조회
                        
                        #### 🏗️ 아키텍처
                        Controller → Business → Service → Repository → Entity
                        
                        #### 🗄️ 데이터베이스
                        - H2 인메모리 데이터베이스 사용
                        - H2 콘솔: http://localhost:8080/h2-console
                        
                        #### 🔮 향후 계획
                        - VectorDB 연동
                        - AI Agent 연결
                        """)
                .version("v1.0.0")
                .contact(new Contact()
                        .name("TODO API 개발팀")
                        .email("developer@example.com")
                        .url("https://github.com/example/todo-api"))
                .license(new License()
                        .name("MIT License")
                        .url("https://opensource.org/licenses/MIT"));
    }
}
