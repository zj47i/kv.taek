package taek.budget.server

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

@Component
class BudgetEntityStoreFactory(
    @Qualifier("kvStore") private val kvStore: BudgetEntityStore
) {
    fun getStore(): BudgetEntityStore {
        val request = (RequestContextHolder.currentRequestAttributes() as ServletRequestAttributes).request
        val path = request.requestURI
        
        return when {
            path.contains("/budget") -> kvStore
            // 다른 경로에 따른 구현체
            // path.contains("/redis") -> redisStore
            else -> kvStore
        }
    }
}
