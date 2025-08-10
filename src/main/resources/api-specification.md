# TODO CRUD API 명세서

## 📋 개요

**API 버전**: v1.0.0  
**Base URL**: `http://localhost:8080/api`  
**Content-Type**: `application/json`  
**인증**: 없음 (현재 버전)

---

## 📚 목차

1. [TODO 관리 API](#todo-관리-api)
2. [통계 API](#통계-api)
3. [공통 응답 형식](#공통-응답-형식)
4. [에러 코드](#에러-코드)
5. [데이터 모델](#데이터-모델)

---

## 🔧 TODO 관리 API

### 1. TODO 생성

**POST** `/todos`

새로운 TODO 항목을 생성합니다.

#### 요청 (Request)

**Headers:**
```
Content-Type: application/json
```

**Body:**
```json
{
  "title": "Spring Boot 학습",
  "description": "Spring Boot 기초부터 심화까지 학습",
  "priority": "HIGH"
}
```

**필드 설명:**
- `title` (string, 필수): TODO 제목 (최대 255자)
- `description` (string, 선택): TODO 설명 (최대 1000자)
- `priority` (enum, 선택): 우선순위 (`LOW`, `MEDIUM`, `HIGH`) - 기본값: `MEDIUM`

#### 응답 (Response)

**Status Code:** `201 Created`

```json
{
  "success": true,
  "message": "TODO가 성공적으로 생성되었습니다.",
  "data": {
    "id": 1,
    "title": "Spring Boot 학습",
    "description": "Spring Boot 기초부터 심화까지 학습",
    "completed": false,
    "priority": "HIGH",
    "createdAt": "2024-01-01T10:30:00",
    "updatedAt": "2024-01-01T10:30:00"
  },
  "timestamp": "2024-01-01T10:30:00"
}
```

#### 에러 응답

**Status Code:** `400 Bad Request`
```json
{
  "success": false,
  "message": "제목은 필수입니다",
  "data": null,
  "timestamp": "2024-01-01T10:30:00"
}
```

---

### 2. 모든 TODO 조회

**GET** `/todos`

등록된 모든 TODO를 생성일 역순으로 조회합니다.

#### 요청 (Request)

**Parameters:** 없음

#### 응답 (Response)

**Status Code:** `200 OK`

```json
{
  "success": true,
  "message": "TODO 목록을 성공적으로 조회했습니다.",
  "data": [
    {
      "id": 2,
      "title": "API 문서 작성",
      "description": "Swagger를 사용한 API 문서 작성",
      "completed": false,
      "priority": "MEDIUM",
      "createdAt": "2024-01-01T11:00:00",
      "updatedAt": "2024-01-01T11:00:00"
    },
    {
      "id": 1,
      "title": "Spring Boot 학습",
      "description": "Spring Boot 기초부터 심화까지 학습",
      "completed": true,
      "priority": "HIGH",
      "createdAt": "2024-01-01T10:30:00",
      "updatedAt": "2024-01-01T10:45:00"
    }
  ],
  "timestamp": "2024-01-01T11:05:00"
}
```

---

### 3. TODO 상세 조회

**GET** `/todos/{id}`

특정 ID의 TODO를 조회합니다.

#### 요청 (Request)

**Path Parameters:**
- `id` (integer): TODO ID

**예시:** `GET /todos/1`

#### 응답 (Response)

**Status Code:** `200 OK`

```json
{
  "success": true,
  "message": "TODO를 성공적으로 조회했습니다.",
  "data": {
    "id": 1,
    "title": "Spring Boot 학습",
    "description": "Spring Boot 기초부터 심화까지 학습",
    "completed": true,
    "priority": "HIGH",
    "createdAt": "2024-01-01T10:30:00",
    "updatedAt": "2024-01-01T10:45:00"
  },
  "timestamp": "2024-01-01T11:05:00"
}
```

#### 에러 응답

**Status Code:** `404 Not Found`
```json
{
  "success": false,
  "message": "해당 ID의 TODO를 찾을 수 없습니다: 999",
  "data": null,
  "timestamp": "2024-01-01T11:05:00"
}
```

---

### 4. 상태별 TODO 조회

**GET** `/todos/status/{status}`

완료 상태에 따라 TODO를 조회합니다.

#### 요청 (Request)

**Path Parameters:**
- `status` (string): 상태값
  - `completed`, `done`: 완료된 TODO
  - `pending`, `active`, `incomplete`: 미완료 TODO

**예시:** `GET /todos/status/completed`

#### 응답 (Response)

**Status Code:** `200 OK`

```json
{
  "success": true,
  "message": "상태별 TODO 목록을 성공적으로 조회했습니다.",
  "data": [
    {
      "id": 1,
      "title": "Spring Boot 학습",
      "description": "Spring Boot 기초부터 심화까지 학습",
      "completed": true,
      "priority": "HIGH",
      "createdAt": "2024-01-01T10:30:00",
      "updatedAt": "2024-01-01T10:45:00"
    }
  ],
  "timestamp": "2024-01-01T11:05:00"
}
```

#### 에러 응답

**Status Code:** `400 Bad Request`
```json
{
  "success": false,
  "message": "유효하지 않은 상태입니다: invalid_status. 'completed', 'done', 'pending', 'active', 'incomplete' 중 하나를 사용하세요.",
  "data": null,
  "timestamp": "2024-01-01T11:05:00"
}
```

---

### 5. 우선순위별 TODO 조회

**GET** `/todos/priority/{priority}`

우선순위에 따라 TODO를 조회합니다.

#### 요청 (Request)

**Path Parameters:**
- `priority` (string): 우선순위 (`LOW`, `MEDIUM`, `HIGH`)

**예시:** `GET /todos/priority/HIGH`

#### 응답 (Response)

**Status Code:** `200 OK`

```json
{
  "success": true,
  "message": "우선순위별 TODO 목록을 성공적으로 조회했습니다.",
  "data": [
    {
      "id": 1,
      "title": "Spring Boot 학습",
      "description": "Spring Boot 기초부터 심화까지 학습",
      "completed": true,
      "priority": "HIGH",
      "createdAt": "2024-01-01T10:30:00",
      "updatedAt": "2024-01-01T10:45:00"
    }
  ],
  "timestamp": "2024-01-01T11:05:00"
}
```

---

### 6. TODO 검색

**GET** `/todos/search?keyword={keyword}`

제목이나 설명에서 키워드를 검색합니다.

#### 요청 (Request)

**Query Parameters:**
- `keyword` (string, 필수): 검색 키워드

**예시:** `GET /todos/search?keyword=Spring`

#### 응답 (Response)

**Status Code:** `200 OK`

```json
{
  "success": true,
  "message": "TODO 검색을 성공적으로 완료했습니다.",
  "data": [
    {
      "id": 1,
      "title": "Spring Boot 학습",
      "description": "Spring Boot 기초부터 심화까지 학습",
      "completed": true,
      "priority": "HIGH",
      "createdAt": "2024-01-01T10:30:00",
      "updatedAt": "2024-01-01T10:45:00"
    }
  ],
  "timestamp": "2024-01-01T11:05:00"
}
```

#### 에러 응답

**Status Code:** `400 Bad Request`
```json
{
  "success": false,
  "message": "검색 키워드는 필수입니다.",
  "data": null,
  "timestamp": "2024-01-01T11:05:00"
}
```

---

### 7. TODO 수정

**PUT** `/todos/{id}`

TODO 정보를 수정합니다.

#### 요청 (Request)

**Path Parameters:**
- `id` (integer): TODO ID

**Headers:**
```
Content-Type: application/json
```

**Body:**
```json
{
  "title": "수정된 제목",
  "description": "수정된 설명",
  "priority": "MEDIUM",
  "completed": true
}
```

**필드 설명:**
- `title` (string, 선택): 수정할 제목 (최대 255자)
- `description` (string, 선택): 수정할 설명 (최대 1000자)
- `priority` (enum, 선택): 수정할 우선순위 (`LOW`, `MEDIUM`, `HIGH`)
- `completed` (boolean, 선택): 수정할 완료 상태

> 📝 **참고**: 모든 필드는 선택사항입니다. 제공된 필드만 업데이트됩니다.

#### 응답 (Response)

**Status Code:** `200 OK`

```json
{
  "success": true,
  "message": "TODO가 성공적으로 수정되었습니다.",
  "data": {
    "id": 1,
    "title": "수정된 제목",
    "description": "수정된 설명",
    "completed": true,
    "priority": "MEDIUM",
    "createdAt": "2024-01-01T10:30:00",
    "updatedAt": "2024-01-01T11:10:00"
  },
  "timestamp": "2024-01-01T11:10:00"
}
```

#### 에러 응답

**Status Code:** `404 Not Found`
```json
{
  "success": false,
  "message": "해당 ID의 TODO를 찾을 수 없습니다: 999",
  "data": null,
  "timestamp": "2024-01-01T11:10:00"
}
```

**Status Code:** `400 Bad Request`
```json
{
  "success": false,
  "message": "제목은 빈 문자열일 수 없습니다.",
  "data": null,
  "timestamp": "2024-01-01T11:10:00"
}
```

---

### 8. TODO 삭제

**DELETE** `/todos/{id}`

TODO를 삭제합니다.

#### 요청 (Request)

**Path Parameters:**
- `id` (integer): TODO ID

**예시:** `DELETE /todos/1`

#### 응답 (Response)

**Status Code:** `200 OK`

```json
{
  "success": true,
  "message": "TODO가 성공적으로 삭제되었습니다.",
  "data": null,
  "timestamp": "2024-01-01T11:15:00"
}
```

#### 에러 응답

**Status Code:** `404 Not Found`
```json
{
  "success": false,
  "message": "해당 ID의 TODO를 찾을 수 없습니다: 999",
  "data": null,
  "timestamp": "2024-01-01T11:15:00"
}
```

---

### 9. TODO 완료 상태 토글

**PATCH** `/todos/{id}/toggle`

TODO의 완료 상태를 반대로 변경합니다.

#### 요청 (Request)

**Path Parameters:**
- `id` (integer): TODO ID

**예시:** `PATCH /todos/1/toggle`

#### 응답 (Response)

**Status Code:** `200 OK`

```json
{
  "success": true,
  "message": "TODO 완료 상태가 성공적으로 변경되었습니다.",
  "data": {
    "id": 1,
    "title": "Spring Boot 학습",
    "description": "Spring Boot 기초부터 심화까지 학습",
    "completed": false,
    "priority": "HIGH",
    "createdAt": "2024-01-01T10:30:00",
    "updatedAt": "2024-01-01T11:20:00"
  },
  "timestamp": "2024-01-01T11:20:00"
}
```

---

## 📊 통계 API

### TODO 통계 조회

**GET** `/todos/statistics`

TODO 통계 정보를 조회합니다.

#### 요청 (Request)

**Parameters:** 없음

#### 응답 (Response)

**Status Code:** `200 OK`

```json
{
  "success": true,
  "message": "TODO 통계를 성공적으로 조회했습니다.",
  "data": {
    "totalCount": 10,
    "completedCount": 6,
    "pendingCount": 4,
    "completionRate": 60.0
  },
  "timestamp": "2024-01-01T11:25:00"
}
```

**통계 필드 설명:**
- `totalCount` (integer): 전체 TODO 개수
- `completedCount` (integer): 완료된 TODO 개수
- `pendingCount` (integer): 미완료 TODO 개수
- `completionRate` (number): 완료율 (백분율, 소수점 둘째자리까지)

---

## 📨 공통 응답 형식

모든 API 응답은 다음과 같은 공통 형식을 사용합니다:

### 성공 응답
```json
{
  "success": true,
  "message": "작업 성공 메시지",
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

### 검증 에러 응답
```json
{
  "success": false,
  "message": "입력 값 검증에 실패했습니다.",
  "errors": {
    "title": "제목은 필수입니다",
    "description": "설명은 1000자를 초과할 수 없습니다"
  },
  "data": null,
  "timestamp": "2024-01-01T10:30:00"
}
```

---

## ❌ 에러 코드

| HTTP Status Code | 설명 | 발생 상황 |
|------------------|------|-----------|
| 200 OK | 요청 성공 | 정상적인 조회, 수정, 삭제 |
| 201 Created | 리소스 생성 성공 | TODO 생성 성공 |
| 400 Bad Request | 잘못된 요청 | 입력값 검증 실패, 잘못된 파라미터 |
| 404 Not Found | 리소스를 찾을 수 없음 | 존재하지 않는 TODO ID |
| 500 Internal Server Error | 서버 내부 오류 | 예상치 못한 서버 에러 |

---

## 📋 데이터 모델

### Todo 모델
```json
{
  "id": 1,
  "title": "Spring Boot 학습",
  "description": "Spring Boot 기초부터 심화까지 학습",
  "completed": false,
  "priority": "HIGH",
  "createdAt": "2024-01-01T10:30:00",
  "updatedAt": "2024-01-01T10:30:00"
}
```

**필드 설명:**
- `id` (integer): 고유 식별자 (자동 생성)
- `title` (string): TODO 제목 (필수, 최대 255자)
- `description` (string): TODO 설명 (선택, 최대 1000자)
- `completed` (boolean): 완료 상태 (기본값: false)
- `priority` (enum): 우선순위 (LOW, MEDIUM, HIGH)
- `createdAt` (datetime): 생성일시 (자동 생성)
- `updatedAt` (datetime): 수정일시 (자동 업데이트)

### 우선순위 열거형
- `LOW`: 낮은 우선순위
- `MEDIUM`: 보통 우선순위 (기본값)
- `HIGH`: 높은 우선순위

---

## 🔧 사용 예시

### cURL 예시

#### TODO 생성
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Spring Boot 학습",
    "description": "Spring Boot 기초부터 심화까지 학습",
    "priority": "HIGH"
  }'
```

#### 모든 TODO 조회
```bash
curl -X GET http://localhost:8080/api/todos
```

#### 특정 TODO 조회
```bash
curl -X GET http://localhost:8080/api/todos/1
```

#### TODO 수정
```bash
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "수정된 제목",
    "completed": true
  }'
```

#### TODO 삭제
```bash
curl -X DELETE http://localhost:8080/api/todos/1
```

#### 완료 상태 토글
```bash
curl -X PATCH http://localhost:8080/api/todos/1/toggle
```

#### 완료된 TODO 조회
```bash
curl -X GET http://localhost:8080/api/todos/status/completed
```

#### TODO 검색
```bash
curl -X GET "http://localhost:8080/api/todos/search?keyword=Spring"
```

#### 통계 조회
```bash
curl -X GET http://localhost:8080/api/todos/statistics
```

---

## 📝 참고사항

1. **인증**: 현재 버전에서는 인증이 필요하지 않습니다.
2. **페이징**: 현재 버전에서는 페이징을 지원하지 않습니다.
3. **정렬**: 모든 목록 조회는 생성일 역순으로 정렬됩니다.
4. **CORS**: 모든 도메인에서의 접근을 허용합니다.
5. **Swagger UI**: `http://localhost:8080/swagger-ui.html`에서 인터랙티브한 API 문서를 확인할 수 있습니다.

---

## 🔄 버전 정보

**v1.0.0** (현재)
- 기본 CRUD 기능
- 상태별/우선순위별 조회
- 검색 기능
- 통계 기능
- Swagger UI 지원

**향후 계획**
- 사용자 인증/인가
- 페이징 및 정렬 옵션
- 파일 첨부 기능
- VectorDB 연동
- AI Agent 연결
