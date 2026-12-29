package ao.isptec.geskitinfo.servidor

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class GeskitinfoServidorApplication

fun main(args: Array<String>) {
    runApplication<GeskitinfoServidorApplication>(*args)
}
