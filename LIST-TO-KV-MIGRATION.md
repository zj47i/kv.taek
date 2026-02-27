# BudgetKvEntityList to BudgetKvEntity Migration Guide

## 개요

이 마이그레이션은 `budget_kv_store_list` 테이블의 배열 데이터를 `budget_kv_store` 테이블의 개별 레코드로 변환합니다.

## 변경 사항

### 데이터 구조 변경

**Before (BudgetKvEntityList):**
```
key: "transactions"
value: [
  {id: "1", amount: 100, ...},
  {id: "2", amount: 200, ...},
  ...
]
```

**After (BudgetKvEntity with composite key):**
```
type: "transactions", key: "transactions:1", value: {id: "1", amount: 100, ...}
type: "transactions", key: "transactions:2", value: {id: "2", amount: 200, ...}
...
```

### 엔티티 구조

**BudgetKvEntity:**
- 복합 키 사용: `@EmbeddedId BudgetKvEntityId(type, key)`
- `type`: 원래 `BudgetKvEntityList`의 `key` 값
- `key`: `{type}:{elementId}` 형식
- `value`: 개별 요소 데이터

## 마이그레이션 실행

### 1. 데이터베이스 백업
```bash
pg_dump -U postgres -d voicedb > backup_before_migration.sql
```

### 2. 마이그레이션 실행
```bash
cd /home/taek/git/budget-tracker/server
./gradlew bootRun --args='--spring.profiles.active=list-to-kv-migration'
```

또는 환경 변수 사용:
```bash
export SPRING_PROFILES_ACTIVE=list-to-kv-migration
./gradlew bootRun
```

### 3. 마이그레이션 확인

마이그레이션 로그를 확인하여 다음을 확인합니다:
- 처리된 레코드 수
- 변환된 개별 레코드 수
- 에러 메시지 (있는 경우)

예상 출력:
```
=== Starting BudgetKvEntityList to BudgetKvEntity Migration ===
Found 4 records in budget_kv_store_list

Processing type: transactions
Found list with 150 elements
Converted 10 records...
Converted 20 records...
...

=== Migration Complete ===
Total records converted: 150
Created 150 individual BudgetKvEntity records
```

### 4. 데이터 검증

PostgreSQL에 접속하여 데이터를 확인합니다:

```sql
-- 마이그레이션된 레코드 수 확인
SELECT type, COUNT(*) 
FROM budget_kv_store 
GROUP BY type;

-- 샘플 데이터 확인
SELECT type, key, value 
FROM budget_kv_store 
WHERE type = 'transactions' 
LIMIT 5;

-- 원본 데이터와 비교
SELECT key, jsonb_array_length(value::jsonb) as array_length
FROM budget_kv_store_list;
```

## 마이그레이션 스크립트 설명

### ListToKvMigration.kt

핵심 로직:
1. `BudgetKvEntityListRepository`에서 모든 레코드 읽기
2. 각 레코드의 `value`가 배열인지 확인
3. 배열의 각 요소에 대해:
   - 요소의 `id` 필드 추출 (없으면 인덱스 사용)
   - 새로운 키 생성: `{type}:{elementId}`
   - `BudgetKvEntity` 생성 및 저장

### 데이터 타입 처리

마이그레이션은 다음과 같이 데이터를 처리합니다:
- 배열 요소는 `Map<*, *>` 타입이어야 함
- 각 요소는 `id` 필드를 가지고 있어야 함 (없으면 배열 인덱스 사용)
- 값은 JSON 형식으로 저장됨

## 롤백

마이그레이션에 문제가 발생한 경우:

```bash
# 백업에서 복원
psql -U postgres -d voicedb < backup_before_migration.sql
```

또는 마이그레이션된 데이터만 삭제:

```sql
-- 특정 타입의 데이터 삭제
DELETE FROM budget_kv_store WHERE type IN ('transactions', 'categories', ...);

-- 또는 모든 데이터 삭제
TRUNCATE TABLE budget_kv_store;
```

## 주의사항

1. **프로파일 확인**: 마이그레이션은 `list-to-kv-migration` 프로파일에서만 실행됩니다.
2. **데이터 백업**: 항상 마이그레이션 전에 데이터베이스를 백업하세요.
3. **중복 실행**: 이 마이그레이션을 여러 번 실행하면 데이터가 중복될 수 있습니다.
4. **ID 필드**: 배열 요소가 `id` 필드를 가지고 있지 않으면 배열 인덱스가 사용됩니다.

## 다른 마이그레이션 스크립트

### OneRawDataMigration (raw 프로파일)
- JSON 파일을 `budget_kv_store` 테이블로 마이그레이션
- 타입: "data"
- 키: 파일명 (확장자 제외)

실행:
```bash
./gradlew bootRun --args='--spring.profiles.active=raw'
```

### JsonToKvMigration
- JSON 파일을 `budget_kv_store` 테이블로 마이그레이션
- OneRawDataMigration과 유사한 기능

## 트러블슈팅

### 문제: "Cannot resolve column 'type'" 또는 "Cannot resolve column 'key'"
**해결**: IDE의 데이터베이스 연결을 새로고침하거나 IntelliJ IDEA를 재시작하세요.

### 문제: 마이그레이션 중 일부 요소가 스킵됨
**원인**: 배열 요소가 Map 타입이 아닌 경우
**해결**: 로그를 확인하여 어떤 요소가 스킵되었는지 확인하고, 필요시 수동으로 처리하세요.

### 문제: 중복 키 오류
**원인**: 동일한 `(type, key)` 조합이 이미 존재
**해결**: 
1. 기존 데이터를 먼저 삭제하거나
2. 마이그레이션 스크립트를 수정하여 `saveOrUpdate` 로직 추가

## 관련 파일

- `BudgetKvEntity.kt` - 복합 키를 사용하는 메인 엔티티
- `BudgetKvEntityId.kt` - 복합 키 정의 (type, key)
- `BudgetKvEntityList.kt` - 원본 배열 데이터 엔티티
- `BudgetKvRepository.kt` - 데이터 액세스 레이어
- `BudgetKvService.kt` - 비즈니스 로직 레이어
- `ListToKvMigration.kt` - 마이그레이션 스크립트
