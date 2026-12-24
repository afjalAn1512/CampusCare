package com.campuscare

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class CampusCareApplication

fun main(args: Array<String>) {
    runApplication<CampusCareApplication>(*args)
}
