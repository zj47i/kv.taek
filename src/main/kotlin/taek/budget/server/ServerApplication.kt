package taek.budget.server

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(scanBasePackages = ["taek.budget.server"])
class ServerApplication

fun main(args: Array<String>) {
    runApplication<ServerApplication>(*args)
}
