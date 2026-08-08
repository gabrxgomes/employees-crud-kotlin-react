package com.gabrxgomes.employeesapi

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
	fromApplication<EmployeesApiApplication>().with(TestcontainersConfiguration::class).run(*args)
}
