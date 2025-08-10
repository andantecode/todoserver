#!/bin/bash

# TODO API 테스트 스크립트
# 사용법: ./test-api.sh

BASE_URL="http://localhost:8080/api"

echo "🚀 TODO API 테스트 시작"
echo "Base URL: $BASE_URL"
echo "=========================="

# 색상 정의
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 테스트 함수
test_endpoint() {
    local method=$1
    local endpoint=$2
    local data=$3
    local expected_status=$4
    local description=$5
    
    echo -e "\n${YELLOW}테스트: $description${NC}"
    echo "요청: $method $endpoint"
    
    if [ -n "$data" ]; then
        response=$(curl -s -w "\n%{http_code}" -X $method "$BASE_URL$endpoint" \
            -H "Content-Type: application/json" \
            -d "$data")
    else
        response=$(curl -s -w "\n%{http_code}" -X $method "$BASE_URL$endpoint")
    fi
    
    # 응답 코드 추출
    http_code=$(echo "$response" | tail -n1)
    response_body=$(echo "$response" | head -n -1)
    
    # 결과 출력
    if [ "$http_code" -eq "$expected_status" ]; then
        echo -e "${GREEN}✅ 성공 (HTTP $http_code)${NC}"
    else
        echo -e "${RED}❌ 실패 (예상: $expected_status, 실제: $http_code)${NC}"
    fi
    
    # JSON 응답 포맷팅 (jq가 있는 경우)
    if command -v jq &> /dev/null; then
        echo "응답: $(echo "$response_body" | jq -c .)"
    else
        echo "응답: $response_body"
    fi
}

echo -e "\n📝 1. TODO 생성 테스트"
test_endpoint "POST" "/todos" \
    '{"title": "테스트 TODO", "description": "API 테스트용 TODO", "priority": "HIGH"}' \
    201 "새 TODO 생성"

echo -e "\n📝 2. 모든 TODO 조회 테스트"
test_endpoint "GET" "/todos" "" 200 "모든 TODO 목록 조회"

echo -e "\n📝 3. 특정 TODO 조회 테스트"
test_endpoint "GET" "/todos/1" "" 200 "ID 1번 TODO 조회"

echo -e "\n📝 4. TODO 수정 테스트"
test_endpoint "PUT" "/todos/1" \
    '{"title": "수정된 TODO", "completed": true}' \
    200 "ID 1번 TODO 수정"

echo -e "\n📝 5. 완료 상태 토글 테스트"
test_endpoint "PATCH" "/todos/1/toggle" "" 200 "ID 1번 TODO 완료 상태 토글"

echo -e "\n📝 6. 상태별 조회 테스트"
test_endpoint "GET" "/todos/status/completed" "" 200 "완료된 TODO 조회"
test_endpoint "GET" "/todos/status/pending" "" 200 "미완료 TODO 조회"

echo -e "\n📝 7. 우선순위별 조회 테스트"
test_endpoint "GET" "/todos/priority/HIGH" "" 200 "높은 우선순위 TODO 조회"
test_endpoint "GET" "/todos/priority/MEDIUM" "" 200 "보통 우선순위 TODO 조회"
test_endpoint "GET" "/todos/priority/LOW" "" 200 "낮은 우선순위 TODO 조회"

echo -e "\n📝 8. 검색 테스트"
test_endpoint "GET" "/todos/search?keyword=테스트" "" 200 "키워드로 TODO 검색"

echo -e "\n📝 9. 통계 조회 테스트"
test_endpoint "GET" "/todos/statistics" "" 200 "TODO 통계 조회"

echo -e "\n📝 10. 에러 케이스 테스트"
test_endpoint "GET" "/todos/999" "" 404 "존재하지 않는 TODO 조회 (404 테스트)"
test_endpoint "POST" "/todos" \
    '{"description": "제목 없는 TODO"}' \
    400 "필수 필드 누락 (400 테스트)"
test_endpoint "GET" "/todos/priority/INVALID" "" 400 "잘못된 우선순위 (400 테스트)"
test_endpoint "GET" "/todos/status/invalid" "" 400 "잘못된 상태값 (400 테스트)"

echo -e "\n📝 11. TODO 삭제 테스트"
test_endpoint "DELETE" "/todos/1" "" 200 "ID 1번 TODO 삭제"

echo -e "\n🎉 테스트 완료!"
echo "=========================="
echo "📊 상세한 API 문서는 다음 링크에서 확인하세요:"
echo "   • Swagger UI: http://localhost:8080/swagger-ui.html"
echo "   • H2 Console: http://localhost:8080/h2-console"
echo "   • API Docs: http://localhost:8080/api-docs"
