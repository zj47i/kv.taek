# BudgetKvService 사용 가이드

`BudgetKvService`는 TypeScript의 `IKVStorage` 인터페이스를 구현한 Kotlin 서비스입니다.

## 구성 요소

### 1. BudgetKvEntity

Key-Value 데이터를 저장하는 JPA 엔티티

### 2. BudgetKvRepository

JPA Repository - 데이터베이스 접근 계층

### 3. BudgetKvService

비즈니스 로직 계층 - TypeScript IKVStorage 인터페이스와 호환

### 4. BudgetKvController

REST API 엔드포인트 제공

## 사용 방법

### 1. Spring Component에서 직접 사용

```kotlin
@Service
class MyService(
    private val budgetKvService: BudgetKvService
) {
    fun example() {
        // 데이터 저장
        data class User(val name: String, val age: Int)
        val user = User("John", 30)
        budgetKvService.set("user:1", user)
        // 데이터 조회
        val retrieved = budgetKvService.get("user:1", User::class.java)
        println(retrieved?.name) // "John"
        // 모든 키 조회
        val keys = budgetKvService.keys()
        println(keys) // ["user:1"]
        // 데이터 삭제
        budgetKvService.delete("user:1")
        // 모든 데이터 삭제
        budgetKvService.clear()
    }
}
```

### 2. REST API 사용

#### 모든 키 조회

```bash
curl http://localhost:8080/budget/kv
```

#### 값 저장

```bash
curl -X POST http://localhost:8080/budget/kv/my-key \
  -H "Content-Type: application/json" \
  -d '{"name": "John", "age": 30}'
```

#### 값 조회

```bash
curl http://localhost:8080/budget/kv/my-key
```

#### 값 삭제

```bash
curl -X DELETE http://localhost:8080/budget/kv/my-key
```

#### 모든 값 삭제

```bash
curl -X DELETE http://localhost:8080/budget/kv
```

### 3. JSON 파일 마이그레이션

`JsonToKvMigration`을 사용하여 JSON 파일을 KV 스토어로 마이그레이션:

```bash
cd server
./gradlew bootRun
```

이 명령은 `/home/taek/git/budget-tracker/data` 디렉토리의 모든 JSON 파일을 읽어서 KV 스토어에 저장합니다.

## API 메서드

### BudgetKvService

| 메서드                   | 설명         | TypeScript 대응      |
| ------------------------ | ------------ | -------------------- |
| `get<T>(key, valueType)` | 키로 값 조회 | `get<T>(key)`        |
| `set<T>(key, value)`     | 키-값 저장   | `set<T>(key, value)` |
| `delete(key)`            | 키로 값 삭제 | `delete(key)`        |
| `clear()`                | 모든 값 삭제 | `clear()`            |
| `keys()`                 | 모든 키 조회 | `keys()`             |

## 데이터베이스 스키마

```sql
CREATE TABLE budget_kv_store (
    key VARCHAR(255) PRIMARY KEY,
    value JSONB,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

## 주의사항

1. PostgreSQL이 실행 중이어야 합니다
2. 데이터는 JSONB 형식으로 저장됩니다
3. ObjectMapper를 통해 자동으로 직렬화/역직렬화됩니다
