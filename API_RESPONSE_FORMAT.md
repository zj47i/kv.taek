# HTTP 통신 규격 업데이트

서버가 표준 HTTP 통신 규격을 따르도록 수정되었습니다.

## 변경 사항

### 1. 응답 래퍼 클래스 추가

**파일**: `server/src/main/kotlin/taek/budget/server/dto/ApiResponse.kt`

성공 응답과 에러 응답을 위한 표준 DTO 클래스들이 추가되었습니다:

- `ApiResponse<T>`: 성공 응답 래퍼 (200 OK)
- `ErrorResponse`: 에러 응답 래퍼 (400, 500)
- `ErrorDetail`: 에러 상세 정보

**파일**: `server/src/main/kotlin/taek/budget/server/dto/ResponseDtos.kt`

각 엔드포인트의 명확한 응답 구조를 위한 DTO:

- `GetValueResponse`: GET /{type} 응답 - `{ "value": ... }`
- `SetValueResponse`: POST /{type} 응답 - `{ "entity": ... }`
- `GetKeysResponse`: GET / 응답 - `{ "keys": [...] }`

### 2. 전역 예외 핸들러 추가

**파일**: `server/src/main/kotlin/taek/budget/server/exception/GlobalExceptionHandler.kt`

모든 예외를 표준 형식으로 변환하는 전역 예외 핸들러:

- `BadRequestException`: 400 에러 처리
- `IllegalArgumentException`: 400 에러로 자동 변환
- 기타 모든 예외: 500 에러로 변환

### 3. 컨트롤러 수정

**파일**: `server/src/main/kotlin/taek/budget/server/BudgetKvController.kt`

모든 성공 응답이 `ApiResponse`로 래핑되고, **data 하위에 명확한 이름의 필드**를 포함:

- `GET /{type}`: `ApiResponse<GetValueResponse>` 반환 → `{ "data": { "value": [...] } }`
- `POST /{type}`: `ApiResponse<SetValueResponse>` 반환 → `{ "data": { "entity": {...} } }`
- `GET /`: `ApiResponse<GetKeysResponse>` 반환 → `{ "data": { "keys": [...] } }`
- `DELETE` 엔드포인트는 204 No Content 그대로 유지

### 4. 클라이언트 수정

**파일**: `web/src/lib/storage/APIKVStorage.ts`

서버 응답에서 `data` 필드와 그 하위 필드를 올바르게 처리:

- `get()`: `data.value` 추출
- `keys()`: `data.keys` 추출
- `set()`: `data.entity` 수신 (사용하지 않음)

## 응답 형식

### Status 200 (성공)

**모든 200 응답은 data 하위에 명확한 이름을 가진 필드를 포함합니다.**

#### GET /{type}
```json
{
    "data": {
        "value": [...]
    }
}
```

#### POST /{type}
```json
{
    "data": {
        "entity": {
            "id": { "type": "...", "key": "" },
            "value": "..."
        }
    }
}
```

#### GET / (all keys)
```json
{
    "data": {
        "keys": ["key1", "key2", ...]
    }
}
```

### Status 400 (잘못된 요청)

```json
{
    "error": {
        "code": "string",
        "message": "string"
    }
}
```

### Status 500 (서버 에러)

```json
{
    "error": {
        "code": "internal_server_error"
    }
}
```

### Status 204 (No Content)

DELETE 요청은 본문 없이 204 상태 코드만 반환

## 테스트 방법

### 서버 빌드 및 실행

```bash
cd server
./gradlew build
./gradlew bootRun
```

### 수동 테스트 예시

```bash
# 1. 데이터 저장 (POST)
curl -X POST http://localhost:8080/budget/kv/test \
  -H "Content-Type: application/json" \
  -d '{"name": "test", "value": 123}'

# 예상 응답:
# {"data":{"entity":{"id":{"type":"test","key":""},"value":"{\"name\":\"test\",\"value\":123}"}}}

# 2. 데이터 조회 (GET)
curl http://localhost:8080/budget/kv/test

# 예상 응답:
# {"data":{"value":[{"name":"test","value":123}]}}

# 3. 모든 키 조회
curl http://localhost:8080/budget/kv

# 예상 응답:
# {"data":{"keys":["test"]}}

# 4. 데이터 삭제 (DELETE)
curl -X DELETE http://localhost:8080/budget/kv/test

# 예상 응답: 204 No Content (본문 없음)

# 5. 존재하지 않는 키 조회
curl -i http://localhost:8080/budget/kv/nonexistent

# 예상 응답: 404 Not Found
```

## 주요 개선 사항

✅ **data 하위에 항상 명확한 이름을 가진 필드 제공**
- `value`: GET 값 조회 시
- `keys`: 키 목록 조회 시  
- `entity`: 값 저장 시

✅ **클라이언트와 서버 간 명확한 계약**
- 각 엔드포인트가 반환하는 데이터 구조가 명시적
- TypeScript 타입 안전성 향상

✅ **표준화된 에러 응답**
- 모든 에러가 동일한 형식으로 처리됨

## 호환성

- 클라이언트(`web/src/lib/storage/APIKVStorage.ts`)는 자동으로 `data.value`, `data.keys` 등을 추출하므로 기존 코드와 호환됩니다.
- 에러 응답은 전역 예외 핸들러가 자동으로 표준 형식으로 변환합니다.
