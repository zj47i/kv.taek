package taek.kv.server

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

@Component
class EntityStoreFactory(
    @Qualifier("kvStore") private val kvStore: EntityStore
) {
    fun getStore(): EntityStore {
        val request = (RequestContextHolder.currentRequestAttributes() as ServletRequestAttributes).request
        val path = request.requestURI

        return kvStore
    }
}
