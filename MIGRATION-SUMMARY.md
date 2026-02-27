# BudgetKvEntityList to BudgetKvEntity 마이그레이션 완료

## 작업 요약

`BudgetKvEntityList`의 배열 데이터를 `BudgetKvEntity`의 개별 레코드로 변환하는 마이그레이션이 완료되었습니다.

## 주요 변경사항

### 1. 엔티티 구조 변경

#### BudgetKvEntityId (복합 키)
```kotlin
@Embeddable
data class BudgetKvEntityId(
    @Column(name = "type", nullable = false)
    val type: String = "",
    
    @Column(name = "key", nullable = false)
    val key: String = ""
) : Serializable
```

#### BudgetKvEntity
- 기존: 단일 키 `@Id String key`
- 변경: 복합 키 `@EmbeddedId BudgetKvEntityId`

### 2. Repository 업데이트

**BudgetKvRepository.kt**
- `findByIdKeyAndIdType(key: String, type: String)` - 특정 타입과 키로 조회
- `findByIdType(type: String)` - 특정 타입의 모든 데이터 조회
- `findAllKeys()` - 모든 키를 "type:key" 형식으로 반환

### 3. Service 업데이트

**BudgetKvService.kt**
- `get(type: String, key: String, valueType: Class<T>)` - 타입과 키로 조회
- `set(type: String, key: String, value: T)` - 타입과 키로 저장
- `delete(type: String, key: String)` - 타입과 키로 삭제
- `getByType(type: String)` - 특정 타입의 모든 데이터 조회

### 4. 마이그레이션 스크립트

**ListToKvMigration.kt**
- 프로파일: `list-to-kv-migration`
- 기능: `BudgetKvEntityList`의 배열을 `BudgetKvEntity` 개별 레코드로 변환
- 키 형식: `{type}:{elementId}`

**변환 예시:**
```
Before:
  key: "transactions"
  value: [{id: "1", ...}, {id: "2", ...}]

After:
  (type: "transactions", key: "transactions:1", value: {id: "1", ...})
  (type: "transactions", key: "transactions:2", value: {id: "2", ...})
```

### 5. 기타 마이그레이션 스크립트 업데이트

**OneRawDataMigration.kt**
- 프로파일: `raw`
- JSON 파일을 타입 "data"로 저장

**JsonToKvMigration.kt**
- JSON 파일을 타입 "data"로 저장

## 실행 방법

```bash
# 1. 데이터베이스 백업
pg_dump -U postgres -d voicedb > backup.sql

# 2. 마이그레이션 실행
cd /home/taek/git/budget-tracker/server
./gradlew bootRun --args='--spring.profiles.active=list-to-kv-migration'

# 3. 데이터 확인
psql -U postgres -d voicedb -c "SELECT type, COUNT(*) FROM budget_kv_store GROUP BY type;"
```

## 파일 목록

### 새로 생성된 파일
- `BudgetKvEntityListRepository.kt` - BudgetKvEntityList용 Repository
- `ListToKvMigration.kt` - 마이그레이션 스크립트
- `application-list-to-kv-migration.properties` - 마이그레이션 프로파일 설정
- `LIST-TO-KV-MIGRATION.md` - 상세 마이그레이션 가이드

### 수정된 파일
- `BudgetKvEntityId.kt` - data class로 변경, Serializable 구현
- `BudgetKvRepository.kt` - 복합 키 지원, 새로운 조회 메서드 추가
- `BudgetKvService.kt` - 타입 파라미터 추가
- `OneRawDataMigration.kt` - 타입 파라미터 사용, @Profile("raw") 추가
- `JsonToKvMigration.kt` - 타입 파라미터 사용

## 주의사항

1. **프로파일 분리**: 각 마이그레이션은 독립적인 프로파일로 실행됩니다.
   - `raw`: JSON 파일 → DB 마이그레이션
   - `list-to-kv-migration`: 배열 → 개별 레코드 마이그레이션

2. **데이터 백업**: 마이그레이션 전 반드시 백업하세요.

3. **중복 실행 주의**: 마이그레이션을 여러 번 실행하면 데이터가 중복될 수 있습니다.

## 빌드 상태

✅ 컴파일 성공
✅ 빌드 성공 (`./gradlew build -x test`)

## 다음 단계

1. 데이터베이스가 실행 중인지 확인
2. 백업 수행
3. 마이그레이션 실행
4. 데이터 검증
5. 애플리케이션 테스트

## 문제 해결

자세한 내용은 `LIST-TO-KV-MIGRATION.md`를 참조하세요.
