package com.stalker.ns

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class NsApplication

fun main(args: Array<String>) {
	runApplication<NsApplication>(*args)
}
