package com.gabrxgomes.employeesapi.service

import com.gabrxgomes.employeesapi.dto.EmployeeRequest
import com.gabrxgomes.employeesapi.dto.EmployeeResponse
import com.gabrxgomes.employeesapi.dto.toResponse
import com.gabrxgomes.employeesapi.exception.DuplicateEmailException
import com.gabrxgomes.employeesapi.exception.EmployeeNotFoundException
import com.gabrxgomes.employeesapi.model.Employee
import com.gabrxgomes.employeesapi.repository.EmployeeRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class EmployeeServiceImpl(
    private val employeeRepository: EmployeeRepository,
) : EmployeeService {

    override fun findAll(department: String?, search: String?): List<EmployeeResponse> {
        val employees = when {
            !search.isNullOrBlank() -> employeeRepository.search(search.trim())
            !department.isNullOrBlank() -> employeeRepository.findByDepartmentIgnoreCase(department.trim())
            else -> employeeRepository.findAll()
        }
        return employees
            .sortedBy { it.id }
            .map(Employee::toResponse)
    }

    override fun findById(id: Long): EmployeeResponse =
        getEmployeeOrThrow(id).toResponse()

    @Transactional
    override fun create(request: EmployeeRequest): EmployeeResponse {
        if (employeeRepository.existsByEmailIgnoreCase(request.email)) {
            throw DuplicateEmailException(request.email)
        }

        val employee = Employee(
            firstName = request.firstName,
            lastName = request.lastName,
            email = request.email,
            jobTitle = request.jobTitle,
            department = request.department,
            salary = request.salary,
            hireDate = request.hireDate,
            active = request.active,
        )

        return employeeRepository.save(employee).toResponse()
    }

    @Transactional
    override fun update(id: Long, request: EmployeeRequest): EmployeeResponse {
        val employee = getEmployeeOrThrow(id)

        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(request.email, id)) {
            throw DuplicateEmailException(request.email)
        }

        employee.firstName = request.firstName
        employee.lastName = request.lastName
        employee.email = request.email
        employee.jobTitle = request.jobTitle
        employee.department = request.department
        employee.salary = request.salary
        employee.hireDate = request.hireDate
        employee.active = request.active

        // No explicit save() call needed: `employee` is a managed entity inside this @Transactional
        // method, so Hibernate flushes the changes automatically at commit (dirty checking).
        return employee.toResponse()
    }

    @Transactional
    override fun delete(id: Long) {
        val employee = getEmployeeOrThrow(id)
        employeeRepository.delete(employee)
    }

    private fun getEmployeeOrThrow(id: Long): Employee =
        employeeRepository.findById(id).orElseThrow { EmployeeNotFoundException(id) }
}
