# 동적 테이블 KV Store 사용 가이드

## 개요
동일한 스키마의 KV Store 테이블을 여러 개 만들어 프로젝트별/목적별로 독립적으로 사용할 수 있는 기능입니다.

## 구조

### 1. `DynamicTableKvRepository`
- 네이티브 SQL을 사용하여 동적으로 테이블명을 지정
- CRUD 작업 지원

### 2. `DynamicTableKvStore`
- 비즈니스 로직 처리
- JSON 직렬화/역직렬화 처리
- Repository의 래퍼

### 3. `DynamicTableKvController`
- REST API 엔드포인트 제공
- URL 경로의 프로젝트명을 테이블명으로 변환

## API 사용법

### 기본 URL 패턴
```
/kv/{project}
```

여기서 `{project}`는 프로젝트명이며, 자동으로 테이블명으로 변환됩니다:
- `project-a` → `project_a_kv_store` 테이블
- `analytics` → `analytics_kv_store` 테이블
- `user-data` → `user_data_kv_store` 테이블

### API 엔드포인트

#### 1. 값 조회 (Key로)
```bash
GET /kv/{project}?key={key}

# 예시
GET /kv/project-a?key=user:123
GET /kv/analytics?key=metric:daily
```

#### 2. 값 저장
```bash
POST /kv/{project}
Content-Type: application/json

{
  "key": "user:123",
  "value": {"name": "John", "age": 30}
}

# 예시
curl -X POST http://localhost:8080/kv/project-a \
  -H "Content-Type: application/json" \
  -d '{"key": "user:123", "value": {"name": "John"}}'
```

#### 3. Namespace로 여러 값 조회
```bash
GET /kv/{project}/namespace/items?namespace={namespace}

# 예시
GET /kv/project-a/namespace/items?namespace=user
GET /kv/analytics/namespace/items?namespace=metrics
```

#### 4. 모든 Namespace 목록 조회
```bash
GET /kv/{project}/namespaces

# 예시
GET /kv/project-a/namespaces
```

#### 5. 값 삭제
```bash
DELETE /kv/{project}?key={key}

# 예시
DELETE /kv/project-a?key=user:123
```

#### 6. 프로젝트의 모든 데이터 삭제
```bash
DELETE /kv/{project}/all

# 예시
DELETE /kv/project-a/all
```

## 코드에서 직접 사용

### Spring Bean 주입
```kotlin
@Service
class MyService(
    private val dynamicStore: DynamicTableKvStore
) {
    
    fun saveUserData(userId: String, data: UserData) {
        val key = "user:$userId"
        dynamicStore.set(key, data, "user", "project_a_kv_store")
    }
    
    fun getUserData(userId: String): UserData? {
        val key = "user:$userId"
        return dynamicStore.get(key, "project_a_kv_store") as? UserData
    }
}
```

### Repository 직접 사용
```kotlin
@Service
class MyService(
    private val dynamicRepository: DynamicTableKvRepository
) {
    
    fun saveRawEntity() {
        val entity = KvEntity(
            key = "test:123",
            namespace = "test",
            value = """{"data": "value"}"""
        )
        dynamicRepository.save(entity, "my_custom_kv_store")
    }
}
```

## 테이블 생성

각 프로젝트용 테이블은 수동으로 생성해야 합니다:

```sql
CREATE TABLE project_a_kv_store (
    `key` VARCHAR(255) NOT NULL,
    value TEXT,
    namespace VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) DEFAULT NULL,
    updated_at TIMESTAMP(6) DEFAULT NULL,
    PRIMARY KEY (`key`),
    INDEX idx_namespace (namespace)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE analytics_kv_store (
    `key` VARCHAR(255) NOT NULL,
    value TEXT,
    namespace VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) DEFAULT NULL,
    updated_at TIMESTAMP(6) DEFAULT NULL,
    PRIMARY KEY (`key`),
    INDEX idx_namespace (namespace)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 장점

1. **독립성**: 각 프로젝트가 독립적인 테이블 사용
2. **확장성**: 새 프로젝트 추가 시 테이블만 생성하면 됨
3. **격리**: 한 프로젝트의 문제가 다른 프로젝트에 영향 없음
4. **유연성**: 프로젝트별로 다른 유지보수 정책 적용 가능

## 기존 Budget Store와의 차이

### 기존 (KvController)
```
/budget/ → budget_kv_store 테이블 (고정)
```

### 새로운 (DynamicTableKvController)
```
/kv/project-a/ → project_a_kv_store 테이블
/kv/project-b/ → project_b_kv_store 테이블
/kv/analytics/ → analytics_kv_store 테이블
```

## 참고

- 동적 테이블 기능은 기존 Budget Store(`/budget/`)와 함께 사용 가능
- 테이블명은 SQL Injection 방지를 위해 검증 필요 (추후 개선 권장)
- Transaction 처리는 각 메서드 단위로 적용됨
