package taek.budget.server

import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

@Component("kvStore")
class KvBudgetEntityStore(
    private val repository: BudgetKvRepository,
    private val objectMapper: ObjectMapper
) : BudgetEntityStore {

    override fun getNamespaceItems(namespace: String): Any? {
        val entities = repository.findByNamespace(namespace) ?: return arrayOf<BudgetKvEntity>()
        return entities.map {
            if (it.value != null) {
                objectMapper.readValue(it.value, Any::class.java)
            } else {
                null
            }
        }
    }

    override fun get(key: String): Any? {
        val entities = repository.findByKey(key)
        if (entities.isEmpty()) return null
        val entity = entities.firstOrNull() ?: return null
        return if (entity.value != null) {
            objectMapper.readValue(entity.value, Any::class.java)
        } else {
            null
        }
    }
    
    override fun set(key: String, data: Any?): BudgetKvEntity {
        val jsonValue = objectMapper.writeValueAsString(data)
        val namespace = key.substringBeforeLast(":")
        val entity = BudgetKvEntity(
            key,
            namespace = namespace,
            value = jsonValue
        )
        return repository.save(entity)
    }
    
    override fun delete(key: String) {
        repository.deleteByKey(key)
    }

    override fun getNamespaces(): List<String> {
        return repository.findAllNamespaces()
    }
}
