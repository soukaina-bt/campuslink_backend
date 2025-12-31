package com.campuslink

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CampusLinkApplication

fun main(args: Array<String>) {
    runApplication<CampusLinkApplication>(*args)
}