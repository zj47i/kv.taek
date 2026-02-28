package taek.kv.server.dto

import taek.kv.server.KvEntity

/**
 * Request for POST /{namespace}
 * Allows client to specify both key and value
 */
data class SetValueRequest(
    val key: String,
    val value: Any?
)

/**
 * Response DTOs with named fields under "data"
 */

/**
 * Response for GET /{type}
 */
data class GetByKeyResponse(
    val value: Any?
)

/**
 * Response for GET /{type}
 */
data class GetByNamespaceResponse(
    val values: Any?
)

/**
 * Response for POST /{type}
 */
data class SetValueResponse(
    val entity: KvEntity
)

/**
 * Response for GET / (all keys)
 */
data class GetKeysResponse(
    val keys: List<String>
)