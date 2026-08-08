package com.gabrxgomes.employeesapi.repository

import com.gabrxgomes.employeesapi.model.Employee
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Integration test that runs the real Flyway migration against a real, disposable PostgreSQL
 * instance (via Testcontainers) and exercises [EmployeeRepository] through actual Hibernate SQL —
 * things a mocked-repository unit test cannot catch, like the unique email constraint or a typo in
 * the JPQL `search` query.
 *
 * Requires a local Docker daemon. Run with `./gradlew test` once Docker Desktop/Colima is running;
 * see SETUP.md for install instructions per OS.
 */
@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EmployeeRepositoryIT {

    companion object {
        @Container
        @JvmStatic
        @ServiceConnection
        val postgres: PostgreSQLContainer = PostgreSQLContainer("postgres:16-alpine")
    }

    @Autowired
    private lateinit var employeeRepository: EmployeeRepository

    private fun newEmployee(email: String, department: String = "Engineering") = Employee(
        firstName = "Grace",
        lastName = "Hopper",
        email = email,
        jobTitle = "Rear Admiral",
        department = department,
        salary = BigDecimal("12000.00"),
        hireDate = LocalDate.of(1959, 1, 1),
    )

    @Test
    fun `saving an employee populates the generated id and timestamps`() {
        val saved = employeeRepository.save(newEmployee("grace@example.com"))

        assertTrue(saved.id != null && saved.id!! > 0)
        assertEquals(saved.createdAt, saved.updatedAt)
    }

    @Test
    fun `the email unique constraint is enforced at the database level`() {
        employeeRepository.saveAndFlush(newEmployee("duplicate@example.com"))

        assertTrue(employeeRepository.existsByEmailIgnoreCase("DUPLICATE@example.com"))
    }

    @Test
    fun `findByDepartmentIgnoreCase matches regardless of case`() {
        employeeRepository.save(newEmployee("dept@example.com", department = "Engineering"))

        val found = employeeRepository.findByDepartmentIgnoreCase("engineering")

        assertEquals(1, found.size)
    }

    @Test
    fun `search matches by first name, last name or email fragment`() {
        employeeRepository.save(newEmployee("searchable@example.com"))

        assertTrue(employeeRepository.search("hopper").isNotEmpty())
        assertTrue(employeeRepository.search("grace").isNotEmpty())
        assertTrue(employeeRepository.search("searchable").isNotEmpty())
        assertFalse(employeeRepository.search("nonexistent-term").isNotEmpty())
    }

    @Test
    fun `existsByEmailIgnoreCaseAndIdNot excludes the given id`() {
        val saved = employeeRepository.save(newEmployee("self@example.com"))

        assertFalse(employeeRepository.existsByEmailIgnoreCaseAndIdNot("self@example.com", saved.id!!))
    }
}
