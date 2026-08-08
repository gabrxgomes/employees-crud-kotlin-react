package com.gabrxgomes.employeesapi.controller

import com.gabrxgomes.employeesapi.dto.EmployeeRequest
import com.gabrxgomes.employeesapi.dto.EmployeeResponse
import com.gabrxgomes.employeesapi.service.EmployeeService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.util.UriComponentsBuilder

@RestController
@RequestMapping("/api/employees")
class EmployeeController(
    private val employeeService: EmployeeService,
) {

    @GetMapping
    fun getAll(
        @RequestParam(required = false) department: String?,
        @RequestParam(required = false) search: String?,
    ): ResponseEntity<List<EmployeeResponse>> =
        ResponseEntity.ok(employeeService.findAll(department = department, search = search))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): ResponseEntity<EmployeeResponse> =
        ResponseEntity.ok(employeeService.findById(id))

    @PostMapping
    fun create(
        @Valid @RequestBody request: EmployeeRequest,
        uriBuilder: UriComponentsBuilder,
    ): ResponseEntity<EmployeeResponse> {
        val created = employeeService.create(request)
        val location = uriBuilder.path("/api/employees/{id}").buildAndExpand(created.id).toUri()
        return ResponseEntity.created(location).body(created)
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody request: EmployeeRequest,
    ): ResponseEntity<EmployeeResponse> =
        ResponseEntity.ok(employeeService.update(id, request))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        employeeService.delete(id)
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build()
    }
}
