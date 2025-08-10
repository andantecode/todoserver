# TODO API 엔드포인트 요약

## Base URL
```
http://localhost:8080/api
```

## 📋 API 엔드포인트 목록

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/todos` | TODO 생성 |
| GET | `/todos` | 모든 TODO 조회 |
| GET | `/todos/{id}` | 특정 TODO 조회 |
| PUT | `/todos/{id}` | TODO 수정 |
| DELETE | `/todos/{id}` | TODO 삭제 |
| PATCH | `/todos/{id}/toggle` | 완료 상태 토글 |
| GET | `/todos/status/{status}` | 상태별 TODO 조회 |
| GET | `/todos/priority/{priority}` | 우선순위별 TODO 조회 |
| GET | `/todos/search?keyword={keyword}` | TODO 검색 |
| GET | `/todos/statistics` | TODO 통계 |

## 🚀 Quick Test Commands

### 1. TODO 생성
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{"title": "테스트 TODO", "priority": "HIGH"}'
```

### 2. 모든 TODO 조회
```bash
curl -X GET http://localhost:8080/api/todos
```

### 3. 완료된 TODO 조회
```bash
curl -X GET http://localhost:8080/api/todos/status/completed
```

### 4. TODO 검색
```bash
curl -X GET "http://localhost:8080/api/todos/search?keyword=테스트"
```

### 5. TODO 수정
```bash
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -d '{"completed": true}'
```

### 6. 완료 상태 토글
```bash
curl -X PATCH http://localhost:8080/api/todos/1/toggle
```

### 7. TODO 삭제
```bash
curl -X DELETE http://localhost:8080/api/todos/1
```

### 8. 통계 조회
```bash
curl -X GET http://localhost:8080/api/todos/statistics
```

## 📊 응답 형식

### 성공 응답
```json
{
  "success": true,
  "message": "성공 메시지",
  "data": { /* 응답 데이터 */ },
  "timestamp": "2024-01-01T10:30:00"
}
```

### 에러 응답
```json
{
  "success": false,
  "message": "에러 메시지",
  "data": null,
  "timestamp": "2024-01-01T10:30:00"
}
```

## 🔗 관련 링크

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **H2 Database Console**: http://localhost:8080/h2-console
- **API Docs JSON**: http://localhost:8080/api-docs
- **상세 API 명세서**: [api-specification.md](./api-specification.md)

## 📝 데이터 모델

### TODO 생성 요청
```json
{
  "title": "string (필수, 최대 255자)",
  "description": "string (선택, 최대 1000자)",
  "priority": "LOW|MEDIUM|HIGH (선택, 기본값: MEDIUM)"
}
```

### TODO 응답
```json
{
  "id": 1,
  "title": "string",
  "description": "string",
  "completed": false,
  "priority": "MEDIUM",
  "createdAt": "2024-01-01T10:30:00",
  "updatedAt": "2024-01-01T10:30:00"
}
```

## ⚡ 상태 코드

- **200**: 성공
- **201**: 생성 성공
- **400**: 잘못된 요청
- **404**: 리소스 없음
- **500**: 서버 오류
