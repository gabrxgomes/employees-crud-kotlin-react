package com.gabrxgomes.employeesapi.repository

import com.gabrxgomes.employeesapi.model.Employee
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface EmployeeRepository : JpaRepository<Employee, Long> {

    fun existsByEmailIgnoreCase(email: String): Boolean

    fun existsByEmailIgnoreCaseAndIdNot(email: String, id: Long): Boolean

    fun findByDepartmentIgnoreCase(department: String): List<Employee>

    @Query(
        """
        select e from Employee e
        where lower(e.firstName) like lower(concat('%', :term, '%'))
           or lower(e.lastName) like lower(concat('%', :term, '%'))
           or lower(e.email) like lower(concat('%', :term, '%'))
        """,
    )
    fun search(@Param("term") term: String): List<Employee>
}
