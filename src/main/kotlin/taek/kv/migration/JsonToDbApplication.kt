package taek.kv.migration

import org.springframework.boot.ApplicationArguments
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component
import org.springframework.context.ApplicationContext
import org.springframework.boot.SpringApplication
import taek.kv.server.KvEntity
import taek.kv.server.KvRepository
import tools.jackson.databind.ObjectMapper
import java.io.File
import kotlin.collections.get

@SpringBootApplication(scanBasePackages = ["taek.budget.server", "taek.budget.migration"])
class JsonToDbApplication

@Component
class JsonMigrationRunner(
    private val repository: KvRepository,
    private val objectMapper: ObjectMapper,
    private val context: ApplicationContext
) : ApplicationRunner {
    override fun run(args: ApplicationArguments) {
        val transactionsFile = File("/home/taek/git/budget-tracker/data/budget-transactions.json")
        val categoriesFile = File("/home/taek/git/budget-tracker/data/budget-custom-categories.json")

        print("1111")
        if (transactionsFile.exists()) {
            val transactionsData = objectMapper.readValue(transactionsFile, List::class.java)
            println("Total transactions: ${transactionsData.size}")
            
            val entities = transactionsData.mapNotNull { transactionObj ->
                val transaction = transactionObj as Map<*, *>
                val transactionJson = objectMapper.writeValueAsString(transaction)
                val key = "transaction:${transaction["id"]}"
                val entity = KvEntity(
                    key,
                    namespace = "transaction",
                    value = transactionJson
                )
                entity
            }

            entities.forEach { repository.save(it) }
            println("Saved ${entities.size} transactions to the database.")
        } else {
            println("Transactions file not found: ${transactionsFile.absolutePath}")
        }
        
        if (categoriesFile.exists()) {
            val categoriesData = objectMapper.readValue(categoriesFile, Any::class.java)
            println("Categories: $categoriesData")
        } else {
            println("Categories file not found: ${categoriesFile.absolutePath}")
        }
        
        // 마이그레이션 완료 후 애플리케이션 종료
        SpringApplication.exit(context, { 0 })
    }
}

fun main(args: Array<String>) {
    val app = SpringApplication(JsonToDbApplication::class.java)
    app.setAdditionalProfiles("migration")
    app.run(*args)
}