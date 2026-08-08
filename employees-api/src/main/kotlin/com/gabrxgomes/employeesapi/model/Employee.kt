package com.gabrxgomes.employeesapi.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/**
 * JPA entity mapped to the `employees` table (see V1__create_employees_table.sql).
 *
 * This is the persistence model, not the wire format: [com.gabrxgomes.employeesapi.dto.EmployeeRequest]
 * and [com.gabrxgomes.employeesapi.dto.EmployeeResponse] are what the API actually exposes, so this
 * class is free to evolve independently of the HTTP contract.
 */
@Entity
@Table(name = "employees")
class Employee(
    @Column(name = "first_name", nullable = false, length = 60)
    var firstName: String,

    @Column(name = "last_name", nullable = false, length = 60)
    var lastName: String,

    @Column(nullable = false, length = 120, unique = true)
    var email: String,

    @Column(name = "job_title", nullable = false, length = 80)
    var jobTitle: String,

    @Column(nullable = false, length = 80)
    var department: String,

    @Column(nullable = false, precision = 12, scale = 2)
    var salary: BigDecimal,

    @Column(name = "hire_date", nullable = false)
    var hireDate: LocalDate,

    @Column(nullable = false)
    var active: Boolean = true,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        // `internal` (not `private`/`protected`) so test fixtures in this module can build an
        // Employee "as if persisted" without a real database, while still hiding the setter
        // from anything outside this module (e.g. it can never be set from a controller/DTO).
        internal set

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant? = null
        internal set

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant? = null
        internal set

    // JPA requires a no-arg constructor to build proxies/entities via reflection.
    protected constructor() : this(
        firstName = "",
        lastName = "",
        email = "",
        jobTitle = "",
        department = "",
        salary = BigDecimal.ZERO,
        hireDate = LocalDate.now(),
    )

    @PrePersist
    fun onCreate() {
        val now = Instant.now()
        createdAt = now
        updatedAt = now
    }

    @PreUpdate
    fun onUpdate() {
        updatedAt = Instant.now()
    }
}
