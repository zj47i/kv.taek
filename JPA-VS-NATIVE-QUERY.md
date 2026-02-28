# 🎯 동적 테이블 구현: 쿼리 직접 사용 vs JPA

## 질문: "쿼리를 직접사용하는거 말고는 답이없느건가?"

## 답변: **아니요! 두 가지 방식 모두 가능합니다.**

---

## 방식 1️⃣: 네이티브 SQL 쿼리 직접 사용

### 파일 구조
```
src/main/kotlin/taek/kv/server/
├── DynamicTableKvRepository.kt    ← 네이티브 쿼리 사용
├── DynamicTableKvStore.kt
└── DynamicTableKvController.kt   ← /kv/ 엔드포인트
```

### 구현 방식
```kotlin
fun save(entity: KvEntity, tableName: String): KvEntity {
    val insertQuery = """
        INSERT INTO $tableName (key, value, namespace, created_at, updated_at)
        VALUES (?1, ?2, ?3, NOW(), NOW())
        ON DUPLICATE KEY UPDATE value = ?2, updated_at = NOW()
    """.trimIndent()
    
    entityManager.createNativeQuery(insertQuery)
        .setParameter(1, entity.key)
        .setParameter(2, entity.value)
        .setParameter(3, entity.namespace)
        .executeUpdate()
    
    return entity
}
```

### 특징
- ✅ 한 엔티티로 모든 테이블 처리
- ✅ 테이블명 완전 동적
- ❌ SQL Injection 위험 (테이블명 파라미터화 불가)
- ❌ IDE 경고
- ❌ SQL Dialect 설정 필요

### 사용법
```bash
POST /kv/project-a
POST /kv/project-b
POST /kv/analytics
```

---

## 방식 2️⃣: JPA Repository (추천 방식)

### 파일 구조
```
src/main/kotlin/taek/kv/server/
├── entities/
│   ├── ProjectAKvEntity.kt
│   ├── ProjectBKvEntity.kt
│   └── AnalyticsKvEntity.kt
├── repositories/
│   ├── ProjectAKvRepository.kt
│   ├── ProjectBKvRepository.kt
│   └── AnalyticsKvRepository.kt
├── stores/
│   ├── KvStoreInterface.kt        ← 공통 인터페이스
│   ├── ProjectAKvStore.kt
│   ├── ProjectBKvStore.kt
│   └── AnalyticsKvStore.kt
└── JpaMultiProjectKvController.kt ← /kv-jpa/ 엔드포인트
```

### 구현 방식

#### 1. 엔티티 정의
```kotlin
@Entity
@Table(name = "project_a_kv_store")
data class ProjectAKvEntity(
    @Id
    @Column(name = "key", nullable = false)
    val key: String,
    
    @Column(name = "value", columnDefinition = "text")
    var value: String? = null,
    
    @Column(name = "namespace", nullable = false)
    val namespace: String,
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    val createdAt: OffsetDateTime? = null,
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    var updatedAt: OffsetDateTime? = null
)
```

#### 2. Repository 정의
```kotlin
interface ProjectAKvRepository : JpaRepository<ProjectAKvEntity, String> {
    fun findByNamespace(namespace: String): List<ProjectAKvEntity>?
    
    @Query("SELECT DISTINCT k.namespace FROM ProjectAKvEntity k")
    fun findAllNamespaces(): List<String>
    
    @Transactional
    fun deleteByKey(key: String)
}
```

#### 3. Store 구현
```kotlin
@Component("projectAKvStore")
class ProjectAKvStore(
    private val repository: ProjectAKvRepository,
    private val objectMapper: ObjectMapper
) : KvStoreInterface {
    
    override fun get(key: String): Any? {
        val entity = repository.findById(key).orElse(null) ?: return null
        return if (entity.value != null) {
            objectMapper.readValue(entity.value, Any::class.java)
        } else {
            null
        }
    }
    
    override fun set(key: String, data: Any?, namespace: String): Any {
        val jsonValue = objectMapper.writeValueAsString(data)
        val entity = ProjectAKvEntity(key, jsonValue, namespace)
        return repository.save(entity)
    }
    
    // ... 다른 메서드들
}
```

#### 4. Controller 구현
```kotlin
@RestController
@RequestMapping("/kv-jpa")
class JpaMultiProjectKvController(
    private val projectAStore: ProjectAKvStore,
    private val projectBStore: ProjectBKvStore,
    private val analyticsStore: AnalyticsKvStore
) {
    
    private fun getStore(project: String): KvStoreInterface = when (project) {
        "project-a" -> projectAStore
        "project-b" -> projectBStore
        "analytics" -> analyticsStore
        else -> throw IllegalArgumentException("Unknown project: $project")
    }
    
    @GetMapping("/{project}")
    fun get(@PathVariable project: String, @RequestParam key: String): 
        ResponseEntity<ApiResponse<GetByKeyResponse>> {
        val store = getStore(project)
        val value = store.get(key) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(ApiResponse(data = GetByKeyResponse(value)))
    }
}
```

### 특징
- ✅ 순수 JPA 사용 (SQL Injection 안전)
- ✅ 타입 안전성 100%
- ✅ IDE 자동완성 완벽 지원
- ✅ 경고 없음
- ✅ 부트스트랩 검증
- ✅ Hibernate 최적화
- ❌ 코드량 많음
- ❌ 새 프로젝트 추가 시 3개 파일 필요

### 사용법
```bash
GET /kv-jpa/project-a?key=user:123
POST /kv-jpa/project-b
DELETE /kv-jpa/analytics?key=metric:daily
```

---

## 📊 상세 비교표

| 항목 | 네이티브 쿼리 | JPA Repository |
|------|--------------|-----------------|
| **동적 테이블명** | ✅ 완벽 | ❌ 사전 정의 필요 |
| **SQL Injection 방지** | ⚠️ 불안전 | ✅ 안전 |
| **타입 안전성** | ❌ 없음 | ✅ 완벽 |
| **IDE 자동완성** | ❌ 없음 | ✅ 완벽 |
| **컴파일 검증** | ❌ 없음 | ✅ 있음 |
| **코드량** | ✅ 적음 | ❌ 많음 |
| **복잡한 쿼리** | ✅ 쉬움 | ⚠️ 어려움 |
| **성능** | ⚠️ 동일 | ⚠️ 동일 |
| **IDE 경고** | ❌ 많음 | ✅ 없음 |
| **프로덕션 준비도** | ⚠️ 보통 | ✅ 매우 좋음 |

---

## 🎯 선택 가이드

### 네이티브 쿼리 선택해야 할 경우:
```
1. 테이블명이 런타임에 동적으로 결정되는 경우
2. 프로젝트/테이블이 자주 추가되는 경우
3. SQL 복잡도가 매우 높은 경우
4. 보안이 내부 시스템만 접근하는 경우
```

**예**: SaaS 플랫폼에서 고객별 테이블 자동 생성

### JPA Repository 선택해야 할 경우:
```
1. 프로젝트가 정해져 있는 경우 (3~10개)
2. 보안이 중요한 경우 (대부분의 프로덕션)
3. 코드 품질이 중요한 경우
4. IDE 지원이 필요한 경우
5. 팀 협업이 있는 경우
```

**예**: Project A, Project B, Analytics - 정해진 3개 프로젝트

---

## 🚀 현재 프로젝트 추천

### **JPA Repository 방식 추천** ⭐

**이유:**
1. ✅ 프로젝트가 명확함 (A, B, Analytics)
2. ✅ PostgreSQL 사용 (보안 중요)
3. ✅ 팀 협업 필요 (코드 품질 중요)
4. ✅ IDE 지원 필요
5. ✅ 추가 코드 량이 관리 가능

**장기적 이점:**
- 유지보수 용이
- 버그 조기 발견
- IDE 자동완성 활용
- SQL Injection 방지

---

## 💡 하이브리드 접근?

가능하지만 복잡함:

```kotlin
// 네이티브 쿼리로 새 프로젝트 추가
dynamicRepository.save(entity, "new_project_kv_store")

// JPA로 기존 프로젝트 조회
projectAStore.get(key)
```

**권장하지 않음**: 혼란 야기, 보안 일관성 문제

---

## 📝 결론

| 상황 | 추천 | 이유 |
|------|------|------|
| **현재 프로젝트** | JPA Repository | 안전성, 타입 안전, IDE 지원, 정해진 프로젝트 수 |
| **빠른 프로토타입** | 네이티브 쿼리 | 빠른 구현 |
| **상용 서비스** | JPA Repository | 보안, 유지보수성 |
| **내부 도구** | 네이티브 쿼리 | 유연성 |

---

## 📚 참고 파일

### 네이티브 쿼리 방식
- `DynamicTableKvRepository.kt` - 구현체
- `DynamicTableKvController.kt` - API (`/kv/`)
- `DYNAMIC-TABLE-GUIDE.md` - 문서

### JPA Repository 방식
- `entities/` - 엔티티 정의
- `repositories/` - Repository 정의
- `stores/` - 비즈니스 로직
- `JpaMultiProjectKvController.kt` - API (`/kv-jpa/`)
- `COMPARISON-NATIVE-VS-JPA.md` - 비교 문서

### SQL
- `create-dynamic-tables.sql` - 테이블 생성
