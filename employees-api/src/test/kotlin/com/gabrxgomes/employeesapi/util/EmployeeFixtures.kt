package com.gabrxgomes.employeesapi.util

import com.gabrxgomes.employeesapi.dto.EmployeeRequest
import com.gabrxgomes.employeesapi.model.Employee
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/** Shared builders so every test isn't hand-rolling the same employee payload. */
object EmployeeFixtures {

    fun request(
        firstName: String = "Ada",
        lastName: String = "Lovelace",
        email: String = "ada.lovelace@example.com",
        jobTitle: String = "Software Engineer",
        department: String = "Engineering",
        salary: BigDecimal = BigDecimal("9500.00"),
        hireDate: LocalDate = LocalDate.of(2024, 3, 1),
        active: Boolean = true,
    ) = EmployeeRequest(
        firstName = firstName,
        lastName = lastName,
        email = email,
        jobTitle = jobTitle,
        department = department,
        salary = salary,
        hireDate = hireDate,
        active = active,
    )

    /**
     * Builds an [Employee] "as if" it had already been persisted (id/timestamps populated),
     * without needing a real database. Relies on the `internal` setters opened up for tests.
     */
    fun entity(
        id: Long = 1L,
        firstName: String = "Ada",
        lastName: String = "Lovelace",
        email: String = "ada.lovelace@example.com",
        jobTitle: String = "Software Engineer",
        department: String = "Engineering",
        salary: BigDecimal = BigDecimal("9500.00"),
        hireDate: LocalDate = LocalDate.of(2024, 3, 1),
        active: Boolean = true,
    ): Employee {
        val employee = Employee(
            firstName = firstName,
            lastName = lastName,
            email = email,
            jobTitle = jobTitle,
            department = department,
            salary = salary,
            hireDate = hireDate,
            active = active,
        )
        employee.id = id
        employee.createdAt = Instant.parse("2024-03-01T09:00:00Z")
        employee.updatedAt = Instant.parse("2024-03-01T09:00:00Z")
        return employee
    }
}
