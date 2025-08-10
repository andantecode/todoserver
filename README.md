# TODO CRUD Server

Spring Boot 기반의 TODO 관리 서버입니다. Controller - Business - Service - Repository 아키텍처를 사용합니다.

## 🚀 기능

- ✅ TODO 생성, 조회, 수정, 삭제 (CRUD)
- ✅ 완료 상태별 TODO 조회
- ✅ 우선순위별 TODO 조회  
- ✅ TODO 검색 기능
- ✅ TODO 완료 상태 토글
- ✅ TODO 통계 조회
- ✅ H2 인메모리 데이터베이스
- ✅ 입력 값 검증
- ✅ 글로벌 예외 처리
- ✅ **Swagger UI API 문서화**

## 🏗️ 아키텍처

```
Controller ← Business ← Service ← Repository ← Entity
```

- **Controller**: HTTP 요청/응답 처리
- **Business**: 비즈니스 로직 및 규칙 처리  
- **Service**: 핵심 서비스 로직
- **Repository**: 데이터 액세스 계층

## 📋 API 엔드포인트

### 기본 CRUD
- `POST /api/todos` - TODO 생성
- `GET /api/todos` - 모든 TODO 조회
- `GET /api/todos/{id}` - 특정 TODO 조회
- `PUT /api/todos/{id}` - TODO 수정
- `DELETE /api/todos/{id}` - TODO 삭제

### 추가 기능
- `PATCH /api/todos/{id}/toggle` - 완료 상태 토글
- `GET /api/todos/status/{status}` - 상태별 조회 (completed, pending)
- `GET /api/todos/priority/{priority}` - 우선순위별 조회 (LOW, MEDIUM, HIGH)
- `GET /api/todos/search?keyword={keyword}` - TODO 검색
- `GET /api/todos/statistics` - TODO 통계

## 🗄️ 데이터베이스

### H2 Database 설정
- URL: `jdbc:h2:mem:testdb`
- 콘솔: `http://localhost:8080/h2-console`
- Username: `sa`
- Password: (비어있음)

### Todo Entity 구조
```java
{
  "id": Long,
  "title": String (필수, 최대 255자),
  "description": String (최대 1000자),
  "completed": Boolean (기본값: false),
  "priority": Enum (LOW, MEDIUM, HIGH),
  "createdAt": LocalDateTime,
  "updatedAt": LocalDateTime
}
```

## 🚀 실행 방법

### 1. 프로젝트 빌드
```bash
./gradlew build
```

### 2. 애플리케이션 실행
```bash
./gradlew bootRun
```

## 📚 API 문서

### 인터랙티브 문서
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **API Docs JSON**: `http://localhost:8080/api-docs`

### 상세 문서 파일
- **📋 상세 API 명세서**: [src/main/resources/api-specification.md](src/main/resources/api-specification.md)
- **⚡ 빠른 참조**: [src/main/resources/api-endpoints.md](src/main/resources/api-endpoints.md)
- **📮 Postman Collection**: [src/main/resources/TODO-API-Collection.postman_collection.json](src/main/resources/TODO-API-Collection.postman_collection.json)

### 테스트 스크립트
- **🐧 Linux/Mac**: [src/main/resources/test-api.sh](src/main/resources/test-api.sh)
  ```bash
  chmod +x src/main/resources/test-api.sh
  ./src/main/resources/test-api.sh
  ```
- **🪟 Windows**: [src/main/resources/test-api.bat](src/main/resources/test-api.bat)
  ```cmd
  src\main\resources\test-api.bat
  ```

### 3. 서버 확인
- **서버**: `http://localhost:8080`
- **H2 콘솔**: `http://localhost:8080/h2-console`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`

## 📝 사용 예시

### TODO 생성
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Spring Boot 학습",
    "description": "Spring Boot 기초부터 심화까지",
    "priority": "HIGH"
  }'
```

### 모든 TODO 조회
```bash
curl -X GET http://localhost:8080/api/todos
```

### 완료된 TODO 조회
```bash
curl -X GET http://localhost:8080/api/todos/status/completed
```

### TODO 검색
```bash
curl -X GET "http://localhost:8080/api/todos/search?keyword=Spring"
```

### TODO 수정
```bash
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "수정된 제목",
    "completed": true
  }'
```

### 완료 상태 토글
```bash
curl -X PATCH http://localhost:8080/api/todos/1/toggle
```

## 🔧 기술 스택

- **Framework**: Spring Boot 3.2.0
- **Language**: Java 17
- **Database**: H2 (In-Memory)
- **ORM**: Spring Data JPA
- **Build Tool**: Gradle
- **Validation**: Spring Boot Validation
- **Logging**: SLF4J + Logback
- **API Documentation**: Swagger UI (SpringDoc OpenAPI)

## 📁 프로젝트 구조

```
src/main/java/com/example/todo/
├── TodoApplication.java          # 메인 클래스
├── DataInitializer.java          # 샘플 데이터 초기화
├── controller/
│   ├── TodoController.java       # REST API 컨트롤러
│   └── GlobalExceptionHandler.java # 글로벌 예외 처리
├── business/
│   └── TodoBusiness.java         # 비즈니스 로직
├── service/
│   └── TodoService.java          # 서비스 계층
├── repository/
│   └── TodoRepository.java       # 데이터 액세스
├── entity/
│   └── Todo.java                 # JPA 엔티티
└── dto/
    ├── TodoCreateRequestDto.java  # 생성 요청 DTO
    ├── TodoUpdateRequestDto.java  # 수정 요청 DTO
    └── TodoResponseDto.java       # 응답 DTO
```

## 🔮 향후 확장 계획

1. **VectorDB 연동**: 벡터 데이터베이스로 확장
2. **AI Agent 연결**: 자연어 처리 기반 TODO 관리
3. **사용자 인증**: JWT 기반 인증/인가
4. **파일 첨부**: TODO에 파일 첨부 기능
5. **알림 시스템**: 마감일 알림 기능

## 🧪 테스트

애플리케이션 실행 시 자동으로 5개의 샘플 TODO가 생성됩니다.

## 📞 문의

프로젝트 관련 문의사항이 있으시면 언제든 연락주세요!
