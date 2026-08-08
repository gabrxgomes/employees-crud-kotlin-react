package com.gabrxgomes.employeesapi.controller

import com.gabrxgomes.employeesapi.dto.EmployeeResponse
import com.gabrxgomes.employeesapi.exception.DuplicateEmailException
import com.gabrxgomes.employeesapi.exception.EmployeeNotFoundException
import com.gabrxgomes.employeesapi.service.EmployeeService
import com.gabrxgomes.employeesapi.util.EmployeeFixtures
import io.mockk.clearMocks
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Web-layer slice test: only [EmployeeController] + Spring MVC infrastructure are loaded
 * (no repository, no database). [EmployeeService] is replaced by a hand-wired MockK bean via
 * [MockServiceConfig], since MockK's Spring integration for bean overrides is not used here to
 * avoid coupling to a specific Spring Boot test-slice annotation.
 */
@WebMvcTest(EmployeeController::class)
class EmployeeControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var employeeService: EmployeeService

    @TestConfiguration
    class MockServiceConfig {
        @Bean
        fun employeeService(): EmployeeService = mockk()
    }

    @BeforeEach
    fun resetMock() {
        clearMocks(employeeService)
    }

    private val sampleResponse = EmployeeResponse(
        id = 1L,
        firstName = "Ada",
        lastName = "Lovelace",
        email = "ada.lovelace@example.com",
        jobTitle = "Software Engineer",
        department = "Engineering",
        salary = BigDecimal("9500.00"),
        hireDate = LocalDate.of(2024, 3, 1),
        active = true,
        createdAt = java.time.Instant.parse("2024-03-01T09:00:00Z"),
        updatedAt = java.time.Instant.parse("2024-03-01T09:00:00Z"),
    )

    @Test
    fun `GET api-employees returns 200 with the list from the service`() {
        every { employeeService.findAll(department = null, search = null) } returns listOf(sampleResponse)

        mockMvc.get("/api/employees")
            .andExpect {
                status { isOk() }
                jsonPath("$[0].email") { value("ada.lovelace@example.com") }
            }
    }

    @Test
    fun `GET api-employees id returns 200 when found`() {
        every { employeeService.findById(1L) } returns sampleResponse

        mockMvc.get("/api/employees/1")
            .andExpect {
                status { isOk() }
                jsonPath("$.id") { value(1) }
            }
    }

    @Test
    fun `GET api-employees id returns 404 with error body when not found`() {
        every { employeeService.findById(99L) } throws EmployeeNotFoundException(99L)

        mockMvc.get("/api/employees/99")
            .andExpect {
                status { isNotFound() }
                jsonPath("$.status") { value(404) }
                jsonPath("$.message") { value("Employee with id 99 not found") }
            }
    }

    @Test
    fun `POST api-employees returns 201 with Location header on success`() {
        every { employeeService.create(any()) } returns sampleResponse

        mockMvc.post("/api/employees") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                  "firstName": "Ada",
                  "lastName": "Lovelace",
                  "email": "ada.lovelace@example.com",
                  "jobTitle": "Software Engineer",
                  "department": "Engineering",
                  "salary": 9500.00,
                  "hireDate": "2024-03-01",
                  "active": true
                }
            """.trimIndent()
        }.andExpect {
            status { isCreated() }
            header { string("Location", "http://localhost/api/employees/1") }
        }
    }

    @Test
    fun `POST api-employees returns 400 with field errors when the body is invalid`() {
        mockMvc.post("/api/employees") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                  "firstName": "",
                  "lastName": "Lovelace",
                  "email": "not-an-email",
                  "jobTitle": "Software Engineer",
                  "department": "Engineering",
                  "salary": -5,
                  "hireDate": "2024-03-01",
                  "active": true
                }
            """.trimIndent()
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.fieldErrors.firstName") { exists() }
            jsonPath("$.fieldErrors.email") { exists() }
            jsonPath("$.fieldErrors.salary") { exists() }
        }
    }

    @Test
    fun `POST api-employees returns 409 when the service reports a duplicate email`() {
        every { employeeService.create(any()) } throws DuplicateEmailException("ada.lovelace@example.com")

        mockMvc.post("/api/employees") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                  "firstName": "Ada",
                  "lastName": "Lovelace",
                  "email": "ada.lovelace@example.com",
                  "jobTitle": "Software Engineer",
                  "department": "Engineering",
                  "salary": 9500.00,
                  "hireDate": "2024-03-01",
                  "active": true
                }
            """.trimIndent()
        }.andExpect {
            status { isConflict() }
        }
    }
}
