@echo off
REM TODO API 테스트 스크립트 (Windows)
REM 사용법: test-api.bat

set BASE_URL=http://localhost:8080/api

echo 🚀 TODO API 테스트 시작
echo Base URL: %BASE_URL%
echo ==========================

echo.
echo 📝 1. TODO 생성 테스트
curl -X POST "%BASE_URL%/todos" ^
  -H "Content-Type: application/json" ^
  -d "{\"title\": \"테스트 TODO\", \"description\": \"API 테스트용 TODO\", \"priority\": \"HIGH\"}"

echo.
echo 📝 2. 모든 TODO 조회 테스트
curl -X GET "%BASE_URL%/todos"

echo.
echo 📝 3. 특정 TODO 조회 테스트
curl -X GET "%BASE_URL%/todos/1"

echo.
echo 📝 4. TODO 수정 테스트
curl -X PUT "%BASE_URL%/todos/1" ^
  -H "Content-Type: application/json" ^
  -d "{\"title\": \"수정된 TODO\", \"completed\": true}"

echo.
echo 📝 5. 완료 상태 토글 테스트
curl -X PATCH "%BASE_URL%/todos/1/toggle"

echo.
echo 📝 6. 상태별 조회 테스트
echo 완료된 TODO:
curl -X GET "%BASE_URL%/todos/status/completed"
echo.
echo 미완료 TODO:
curl -X GET "%BASE_URL%/todos/status/pending"

echo.
echo 📝 7. 우선순위별 조회 테스트
echo 높은 우선순위:
curl -X GET "%BASE_URL%/todos/priority/HIGH"
echo.
echo 보통 우선순위:
curl -X GET "%BASE_URL%/todos/priority/MEDIUM"
echo.
echo 낮은 우선순위:
curl -X GET "%BASE_URL%/todos/priority/LOW"

echo.
echo 📝 8. 검색 테스트
curl -X GET "%BASE_URL%/todos/search?keyword=테스트"

echo.
echo 📝 9. 통계 조회 테스트
curl -X GET "%BASE_URL%/todos/statistics"

echo.
echo 📝 10. 에러 케이스 테스트
echo 존재하지 않는 TODO (404):
curl -X GET "%BASE_URL%/todos/999"
echo.
echo 필수 필드 누락 (400):
curl -X POST "%BASE_URL%/todos" ^
  -H "Content-Type: application/json" ^
  -d "{\"description\": \"제목 없는 TODO\"}"
echo.
echo 잘못된 우선순위 (400):
curl -X GET "%BASE_URL%/todos/priority/INVALID"
echo.
echo 잘못된 상태값 (400):
curl -X GET "%BASE_URL%/todos/status/invalid"

echo.
echo 📝 11. TODO 삭제 테스트
curl -X DELETE "%BASE_URL%/todos/1"

echo.
echo 🎉 테스트 완료!
echo ==========================
echo 📊 상세한 API 문서는 다음 링크에서 확인하세요:
echo    • Swagger UI: http://localhost:8080/swagger-ui.html
echo    • H2 Console: http://localhost:8080/h2-console
echo    • API Docs: http://localhost:8080/api-docs
pause
