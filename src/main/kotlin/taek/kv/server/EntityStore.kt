package taek.kv.server

interface EntityStore {
    fun getNamespaceItems(namespace: String): Any?
    fun get(key: String): Any?
    fun set(key: String, data: Any?): KvEntity
    fun delete(key: String)
    fun getNamespaces(): List<String>
}
