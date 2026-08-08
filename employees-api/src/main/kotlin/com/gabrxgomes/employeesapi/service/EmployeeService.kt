package com.gabrxgomes.employeesapi.service

import com.gabrxgomes.employeesapi.dto.EmployeeRequest
import com.gabrxgomes.employeesapi.dto.EmployeeResponse

/**
 * Use-case boundary for employee CRUD. The controller depends on this interface (not the
 * implementation) so it can be swapped for a fake/mock in tests without touching Spring context.
 */
interface EmployeeService {

    /**
     * Lists employees, optionally narrowed down.
     * @param department exact department match (case-insensitive), or null to skip the filter.
     * @param search matches against first name, last name or email, or null to skip the filter.
     */
    fun findAll(department: String? = null, search: String? = null): List<EmployeeResponse>

    fun findById(id: Long): EmployeeResponse

    /** @throws com.gabrxgomes.employeesapi.exception.DuplicateEmailException if the email is already taken */
    fun create(request: EmployeeRequest): EmployeeResponse

    /**
     * @throws com.gabrxgomes.employeesapi.exception.EmployeeNotFoundException if [id] does not exist
     * @throws com.gabrxgomes.employeesapi.exception.DuplicateEmailException if the email is taken by another employee
     */
    fun update(id: Long, request: EmployeeRequest): EmployeeResponse

    /** @throws com.gabrxgomes.employeesapi.exception.EmployeeNotFoundException if [id] does not exist */
    fun delete(id: Long)
}
