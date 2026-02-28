# 동적 테이블 기능 사용 요약

## 🎯 목적
똑같은 KV Store 테이블 구조를 여러 개 만들어서 프로젝트별/목적별로 독립적으로 사용하기 위함

## 📂 생성된 파일들

### 1. 핵심 구현 파일
- `DynamicTableKvRepository.kt` - 동적 테이블명을 지원하는 Repository
- `DynamicTableKvStore.kt` - 비즈니스 로직 레이어
- `DynamicTableKvController.kt` - REST API 엔드포인트

### 2. 예제 및 문서
- `example/MultiProjectKvService.kt` - 실제 사용 예시 코드
- `DYNAMIC-TABLE-GUIDE.md` - 상세 사용 가이드
- `create-dynamic-tables.sql` - 테이블 생성 SQL 스크립트

## 🚀 빠른 시작

### 1단계: 테이블 생성
```bash
mysql -u root -p your_database < create-dynamic-tables.sql
```

### 2단계: REST API 사용
```bash
# 프로젝트 A에 데이터 저장
curl -X POST http://localhost:8080/kv/project-a \
  -H "Content-Type: application/json" \
  -d '{"key": "user:123", "value": {"name": "John", "age": 30}}'

# 프로젝트 A에서 데이터 조회
curl http://localhost:8080/kv/project-a?key=user:123

# 프로젝트 B에 데이터 저장 (독립적으로 동작)
curl -X POST http://localhost:8080/kv/project-b \
  -H "Content-Type: application/json" \
  -d '{"key": "config:app", "value": {"theme": "dark"}}'
```

### 3단계: 코드에서 사용
```kotlin
@Service
class YourService(
    private val dynamicStore: DynamicTableKvStore
) {
    fun saveData() {
        // project_a_kv_store 테이블에 저장
        dynamicStore.set("user:123", userData, "user", "project_a_kv_store")
        
        // project_b_kv_store 테이블에 저장
        dynamicStore.set("config:app", config, "config", "project_b_kv_store")
    }
}
```

## 🔑 핵심 개념

### URL 패턴
```
/kv/{project}
```
- `project-a` → `project_a_kv_store` 테이블
- `analytics` → `analytics_kv_store` 테이블
- `user-data` → `user_data_kv_store` 테이블

### 테이블 구조 (모든 테이블 동일)
```sql
CREATE TABLE xxx_kv_store (
    `key` VARCHAR(255) NOT NULL PRIMARY KEY,
    value TEXT,
    namespace VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    INDEX idx_namespace (namespace)
);
```

## 📊 기존 vs 새로운 방식

### 기존 방식 (KvController)
```
/budget/ → budget_kv_store (고정 테이블)
```
- 하나의 테이블에 모든 데이터 저장
- namespace로만 구분

### 새로운 방식 (DynamicTableKvController)
```
/kv/project-a/ → project_a_kv_store
/kv/project-b/ → project_b_kv_store
/kv/analytics/ → analytics_kv_store
```
- 프로젝트별 독립적인 테이블
- 완전한 데이터 격리
- 프로젝트별 유지보수 가능

## ✅ 장점

1. **완전한 격리**: 프로젝트 간 데이터 완전 분리
2. **독립적 관리**: 프로젝트별 백업/복구 가능
3. **성능**: 프로젝트별로 인덱스 최적화 가능
4. **확장성**: 새 프로젝트 추가 시 테이블만 생성
5. **안전성**: 한 프로젝트 문제가 다른 프로젝트에 영향 없음

## 📖 더 자세한 정보

- 전체 가이드: `DYNAMIC-TABLE-GUIDE.md`
- 예제 코드: `src/main/kotlin/taek/kv/server/example/MultiProjectKvService.kt`
- API 문서: `DYNAMIC-TABLE-GUIDE.md`의 "API 사용법" 섹션 참조
