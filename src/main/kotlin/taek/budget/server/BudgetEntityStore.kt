package taek.budget.server

interface BudgetEntityStore {
    fun getNamespaceItems(namespace: String): Any?
    fun get(key: String): Any?
    fun set(key: String, data: Any?): BudgetKvEntity
    fun delete(key: String)
    fun getNamespaces(): List<String>
}
