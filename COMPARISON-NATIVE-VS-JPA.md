# 동적 테이블 구현 방식 비교

## 🎯 두 가지 방식

### 1️⃣ 네이티브 쿼리 방식 (Dynamic)
**파일**: `DynamicTableKvRepository.kt`, `DynamicTableKvController.kt`

```kotlin
val query = """
    INSERT INTO $tableName (key, value, namespace, created_at, updated_at)
    VALUES (?1, ?2, ?3, NOW(), NOW())
    ON DUPLICATE KEY UPDATE value = ?2, updated_at = NOW()
""".trimIndent()
entityManager.createNativeQuery(query)
    .setParameter(1, entity.key)
    .executeUpdate()
```

**장점**:
- ✅ 테이블명을 완전히 동적으로 처리
- ✅ 코드량 적음
- ✅ 하나의 엔티티만 관리

**단점**:
- ❌ SQL Injection 위험 (테이블명 파라미터화 불가)
- ❌ SQL Dialect 설정 필요
- ❌ 타입 안전성 없음
- ❌ IDE 경고 발생
- ❌ 복잡한 쿼리 작성 필요

---

### 2️⃣ JPA Repository 방식 (JPA)
**파일**: 
- `ProjectAKvEntity.kt`, `ProjectBKvEntity.kt`, `AnalyticsKvEntity.kt`
- `ProjectAKvRepository.kt`, `ProjectBKvRepository.kt`, `AnalyticsKvRepository.kt`
- `ProjectAKvStore.kt`, `ProjectBKvStore.kt`, `AnalyticsKvStore.kt`
- `JpaMultiProjectKvController.kt`

```kotlin
// 프로젝트 A
@Entity
@Table(name = "project_a_kv_store")
data class ProjectAKvEntity(...)

interface ProjectAKvRepository : JpaRepository<ProjectAKvEntity, String> {
    fun findByNamespace(namespace: String): List<ProjectAKvEntity>?
}

// 프로젝트 B
@Entity
@Table(name = "project_b_kv_store")
data class ProjectBKvEntity(...)

interface ProjectBKvRepository : JpaRepository<ProjectBKvEntity, String> {
    fun findByNamespace(namespace: String): List<ProjectBKvEntity>?
}
```

**장점**:
- ✅ 순수 JPA 사용 (SQL Injection 안전)
- ✅ 타입 안전성
- ✅ IDE 자동완성 지원
- ✅ 경고 없음
- ✅ 부트스트랩 검증
- ✅ Hibernate 최적화

**단점**:
- ❌ 코드량 많음 (각 프로젝트마다 엔티티/Repository/Store 필요)
- ❌ 새 프로젝트 추가 시 수동으로 클래스 생성
- ❌ 코드 중복

---

## 📊 비교표

| 항목 | 네이티브 쿼리 | JPA Repository |
|------|----------|----------------|
| 동적 테이블명 | ✅ 완벽함 | ❌ 사전 정의 필요 |
| 타입 안전성 | ❌ 없음 | ✅ 있음 |
| SQL Injection | ⚠️ 위험 | ✅ 안전 |
| IDE 지원 | ❌ 없음 | ✅ 완벽 |
| 코드량 | ✅ 적음 | ❌ 많음 |
| 복잡한 쿼리 | ✅ 쉬움 | ⚠️ 어려움 |
| 부트스트랩 검증 | ❌ 없음 | ✅ 있음 |
| 성능 | ⚠️ 동일 | ⚠️ 동일 |

---

## 🎓 선택 기준

### 네이티브 쿼리 방식 추천하는 경우:
1. **런타임에 테이블명이 결정되는 경우**
2. **프로젝트 수가 빠르게 늘어나는 경우**
3. **테이블 구조가 자주 바뀌는 경우**
4. **SQL 보안이 엄격하게 검토되지 않는 경우**

### JPA Repository 방식 추천하는 경우:
1. **프로젝트가 정해져 있는 경우** (3~5개 정도)
2. **코드 품질과 안전성이 중요한 경우**
3. **타입 안전성을 원하는 경우**
4. **IDE 지원이 필요한 경우**
5. **프로덕션 환경인 경우**

---

## 💡 하이브리드 방식?

```kotlin
// 제네릭 Repository로 코드 중복 줄이기
abstract class KvEntityBase(
    open val key: String,
    open var value: String? = null,
    open val namespace: String
)

// 그러나 이것도 @Table(name = "...") 때문에 결국 별도 엔티티 필요
```

---

## 🔐 SQL Injection 안전성

### 네이티브 쿼리 (위험)
```kotlin
// ❌ 위험: 테이블명 파라미터화 불가
val query = "SELECT * FROM $tableName WHERE key = ?"
```

### JPA Repository (안전)
```kotlin
// ✅ 안전: 테이블명이 컴파일 타임에 결정됨
@Table(name = "project_a_kv_store")
data class ProjectAKvEntity(...)
```

---

## 🚀 권장사항

**현재 상황에서는 JPA Repository 방식을 추천합니다.**

이유:
1. 프로젝트가 명확함 (Project A, B, Analytics)
2. 보안이 중요함 (PostgreSQL 사용)
3. 타입 안전성 필요
4. IDE 지원 필요
5. 코드 3개 추가로 큰 부담 아님

---

## 📝 최종 결론

| 선택 | 방식 | 이유 |
|------|------|------|
| ⭐ 추천 | JPA Repository | 안전성, 타입 안전, IDE 지원 |
| 대안 | 네이티브 쿼리 | 런타임 동적 테이블명 필요 시 |
