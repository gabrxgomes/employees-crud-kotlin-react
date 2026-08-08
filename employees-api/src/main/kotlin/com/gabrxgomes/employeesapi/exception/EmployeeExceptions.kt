package com.gabrxgomes.employeesapi.exception

/** Thrown when an employee id is looked up (get/update/delete) but no row matches. */
class EmployeeNotFoundException(id: Long) : RuntimeException("Employee with id $id not found")

/** Thrown when creating/updating an employee with an email already used by another employee. */
class DuplicateEmailException(email: String) :
    RuntimeException("An employee with email '$email' already exists")
