package com.gabrxgomes.employeesapi.service

import com.gabrxgomes.employeesapi.exception.DuplicateEmailException
import com.gabrxgomes.employeesapi.exception.EmployeeNotFoundException
import com.gabrxgomes.employeesapi.repository.EmployeeRepository
import com.gabrxgomes.employeesapi.util.EmployeeFixtures
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Unit tests for [EmployeeServiceImpl]. The repository is mocked with MockK so these run in
 * milliseconds with no Spring context and no database — they exist to pin down business rules
 * (duplicate email checks, not-found handling) independently of the web or persistence layers.
 */
class EmployeeServiceTest {

    private val employeeRepository = mockk<EmployeeRepository>()
    private val employeeService: EmployeeService = EmployeeServiceImpl(employeeRepository)

    @Test
    fun `findAll returns every employee ordered by id when no filters are given`() {
        val second = EmployeeFixtures.entity(id = 2, email = "b@example.com")
        val first = EmployeeFixtures.entity(id = 1, email = "a@example.com")
        every { employeeRepository.findAll() } returns listOf(second, first)

        val result = employeeService.findAll()

        assertEquals(listOf(1L, 2L), result.map { it.id })
    }

    @Test
    fun `findAll delegates to a department filter when department is given`() {
        val employee = EmployeeFixtures.entity(department = "Sales")
        every { employeeRepository.findByDepartmentIgnoreCase("Sales") } returns listOf(employee)

        val result = employeeService.findAll(department = "Sales")

        assertEquals(1, result.size)
        assertEquals("Sales", result.first().department)
        verify(exactly = 1) { employeeRepository.findByDepartmentIgnoreCase("Sales") }
    }

    @Test
    fun `findAll prefers search over department when both are given`() {
        every { employeeRepository.search("ada") } returns listOf(EmployeeFixtures.entity())

        employeeService.findAll(department = "Sales", search = "ada")

        verify(exactly = 1) { employeeRepository.search("ada") }
        verify(exactly = 0) { employeeRepository.findByDepartmentIgnoreCase(any()) }
    }

    @Test
    fun `findById returns the mapped employee when it exists`() {
        every { employeeRepository.findById(1L) } returns Optional.of(EmployeeFixtures.entity(id = 1))

        val result = employeeService.findById(1L)

        assertEquals(1L, result.id)
    }

    @Test
    fun `findById throws EmployeeNotFoundException when it does not exist`() {
        every { employeeRepository.findById(99L) } returns Optional.empty()

        assertFailsWith<EmployeeNotFoundException> { employeeService.findById(99L) }
    }

    @Test
    fun `create saves a new employee when the email is not taken`() {
        val request = EmployeeFixtures.request(email = "new.hire@example.com")
        val savedSlot = slot<com.gabrxgomes.employeesapi.model.Employee>()
        every { employeeRepository.existsByEmailIgnoreCase("new.hire@example.com") } returns false
        every { employeeRepository.save(capture(savedSlot)) } answers {
            EmployeeFixtures.entity(id = 42, email = "new.hire@example.com")
        }

        val result = employeeService.create(request)

        assertEquals(42L, result.id)
        assertEquals("new.hire@example.com", savedSlot.captured.email)
    }

    @Test
    fun `create rejects a duplicate email without touching the repository save`() {
        val request = EmployeeFixtures.request(email = "taken@example.com")
        every { employeeRepository.existsByEmailIgnoreCase("taken@example.com") } returns true

        assertFailsWith<DuplicateEmailException> { employeeService.create(request) }
        verify(exactly = 0) { employeeRepository.save(any()) }
    }

    @Test
    fun `update mutates the existing managed entity instead of saving a new one`() {
        val existing = EmployeeFixtures.entity(id = 1, salary = BigDecimal("1000.00"))
        every { employeeRepository.findById(1L) } returns Optional.of(existing)
        every { employeeRepository.existsByEmailIgnoreCaseAndIdNot(any(), 1L) } returns false

        val result = employeeService.update(1L, EmployeeFixtures.request(salary = BigDecimal("2000.00")))

        assertEquals(BigDecimal("2000.00"), result.salary)
        // relying on dirty checking: update() must NOT call save() explicitly.
        verify(exactly = 0) { employeeRepository.save(any()) }
    }

    @Test
    fun `update throws EmployeeNotFoundException when the id does not exist`() {
        every { employeeRepository.findById(404L) } returns Optional.empty()

        assertFailsWith<EmployeeNotFoundException> {
            employeeService.update(404L, EmployeeFixtures.request())
        }
    }

    @Test
    fun `update rejects an email already used by a different employee`() {
        val existing = EmployeeFixtures.entity(id = 1)
        every { employeeRepository.findById(1L) } returns Optional.of(existing)
        every { employeeRepository.existsByEmailIgnoreCaseAndIdNot("stolen@example.com", 1L) } returns true

        assertFailsWith<DuplicateEmailException> {
            employeeService.update(1L, EmployeeFixtures.request(email = "stolen@example.com"))
        }
    }

    @Test
    fun `delete removes an existing employee`() {
        val existing = EmployeeFixtures.entity(id = 1)
        every { employeeRepository.findById(1L) } returns Optional.of(existing)
        every { employeeRepository.delete(existing) } returns Unit

        employeeService.delete(1L)

        verify(exactly = 1) { employeeRepository.delete(existing) }
    }

    @Test
    fun `delete throws EmployeeNotFoundException when the id does not exist`() {
        every { employeeRepository.findById(404L) } returns Optional.empty()

        val ex = assertFailsWith<EmployeeNotFoundException> { employeeService.delete(404L) }
        assertTrue(ex.message!!.contains("404"))
    }
}
