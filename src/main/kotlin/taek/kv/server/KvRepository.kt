package taek.kv.server

import jakarta.transaction.Transactional
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

/**
 * Key-Value storage operations repository.
 * This implements IKVStorage interface pattern for consistent API across client and server.
 * 
 * Maps to TypeScript IKVStorage interface:
 * - get(type) -> findByIdType(type)?.value
 * - set(type, value) -> save(BudgetKvEntity(type, value))
 * - delete(type) -> deleteById(BudgetKvEntityId(type, ""))
 * - clear() -> deleteAll()
 * - keys() -> findAllKeys()
 */
@Repository
interface KvRepository : JpaRepository<KvEntity, String> {
    fun findByNamespace(type: String): List<KvEntity>?

    @Query("SELECT DISTINCT k.namespace FROM KvEntity k")
    fun findAllNamespaces(): List<String>

    @Transactional
    fun deleteByKey(key: String)
    
    fun findByKey(idKey: String): MutableList<KvEntity>
}