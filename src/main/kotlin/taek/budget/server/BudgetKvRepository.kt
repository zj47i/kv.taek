package taek.budget.server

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
interface BudgetKvRepository : JpaRepository<BudgetKvEntity, String> {
    fun findByNamespace(type: String): List<BudgetKvEntity>?

    @Query("SELECT DISTINCT k.namespace FROM BudgetKvEntity k")
    fun findAllNamespaces(): List<String>

    @Transactional
    fun deleteByKey(key: String)
    
    fun findByKey(idKey: String): MutableList<BudgetKvEntity>
}