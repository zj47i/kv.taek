package taek.budget.server

import org.springframework.http.ResponseEntity
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import taek.budget.server.dto.*

@RestController
@RequestMapping("/budget")
class BudgetKvController(
    private val storeFactory: BudgetEntityStoreFactory
) {

    @GetMapping("/namespace/items", produces = [MediaType.APPLICATION_JSON_VALUE])
    fun getItems(@RequestParam namespace: String): ResponseEntity<ApiResponse<GetByNamespaceResponse>> {
        val store = storeFactory.getStore()
        val json = store.getNamespaceItems(namespace) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .body(ApiResponse(data = GetByNamespaceResponse(values = json)))
    }

    @GetMapping("/")
    fun get(@RequestParam key: String): ResponseEntity<ApiResponse<GetByKeyResponse>> {
        val store = storeFactory.getStore()
        val json = store.get(key) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(ApiResponse(data = GetByKeyResponse(value = json)))
    }

    @PostMapping("/")
    fun set(
        @RequestBody request: SetValueRequest
    ): ApiResponse<SetValueResponse> {
        val store = storeFactory.getStore()
        val entity = store.set(request.key, request.value)
        return ApiResponse(data = SetValueResponse(entity = entity))
    }

    @GetMapping("/namespaces")
    fun getAllKeys(): ApiResponse<GetKeysResponse> {
        val store = storeFactory.getStore()
        val keys = store.getNamespaces()
        return ApiResponse(data = GetKeysResponse(keys = keys))
    }

    @DeleteMapping("/")
    fun delete(@RequestParam key: String): ResponseEntity<Unit> {
        val store = storeFactory.getStore()
        store.delete(key)
        return ResponseEntity.noContent().build()
    }
}