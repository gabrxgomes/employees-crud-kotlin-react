package com.gabrxgomes.employeesapi.dto

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PastOrPresent
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Inbound payload for POST/PUT /api/employees.
 *
 * Kept separate from [EmployeeResponse] and the [com.gabrxgomes.employeesapi.model.Employee] entity
 * on purpose: it only carries fields a client is allowed to set (no id, no timestamps), and it is the
 * layer where Bean Validation runs before anything touches the database.
 */
data class EmployeeRequest(
    @field:NotBlank(message = "First name is required")
    @field:Size(max = 60, message = "First name must be at most 60 characters")
    val firstName: String,

    @field:NotBlank(message = "Last name is required")
    @field:Size(max = 60, message = "Last name must be at most 60 characters")
    val lastName: String,

    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be a valid email address")
    @field:Size(max = 120, message = "Email must be at most 120 characters")
    val email: String,

    @field:NotBlank(message = "Job title is required")
    @field:Size(max = 80, message = "Job title must be at most 80 characters")
    val jobTitle: String,

    @field:NotBlank(message = "Department is required")
    @field:Size(max = 80, message = "Department must be at most 80 characters")
    val department: String,

    @field:NotNull(message = "Salary is required")
    @field:DecimalMin(value = "0.0", inclusive = true, message = "Salary must not be negative")
    @field:Digits(integer = 10, fraction = 2, message = "Salary may have at most 2 decimal places")
    val salary: BigDecimal,

    @field:NotNull(message = "Hire date is required")
    @field:PastOrPresent(message = "Hire date cannot be in the future")
    val hireDate: LocalDate,

    val active: Boolean = true,
)
