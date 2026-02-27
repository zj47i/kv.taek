package taek.budget.server

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.cfg.MapperBuilder
import tools.jackson.databind.json.JsonMapper

@Configuration
class JacksonConfig {
    @Bean
    fun objectMapper(): ObjectMapper {
        return JsonMapper.builderWithJackson2Defaults()
            .addModules(MapperBuilder.findModules())
            .build()
    }
}
