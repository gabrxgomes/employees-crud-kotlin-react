package com.gabrxgomes.employeesapi.dto

import com.gabrxgomes.employeesapi.model.Employee
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/** Outbound payload for every endpoint that returns an employee. */
data class EmployeeResponse(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val jobTitle: String,
    val department: String,
    val salary: BigDecimal,
    val hireDate: LocalDate,
    val active: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** Maps the persistence entity to its API representation. */
fun Employee.toResponse(): EmployeeResponse = EmployeeResponse(
    id = requireNotNull(id) { "Cannot map an unsaved Employee (id is null) to a response" },
    firstName = firstName,
    lastName = lastName,
    email = email,
    jobTitle = jobTitle,
    department = department,
    salary = salary,
    hireDate = hireDate,
    active = active,
    createdAt = requireNotNull(createdAt) { "createdAt is only set once the entity has been persisted" },
    updatedAt = requireNotNull(updatedAt) { "updatedAt is only set once the entity has been persisted" },
)
