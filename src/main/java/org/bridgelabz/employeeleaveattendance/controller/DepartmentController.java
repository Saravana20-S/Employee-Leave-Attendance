package org.bridgelabz.employeeleaveattendance.controller;

import jakarta.validation.Valid;
import org.bridgelabz.employeeleaveattendance.dto.request.DepartmentRequestDTO;
import org.bridgelabz.employeeleaveattendance.dto.response.DepartmentResponseDTO;
import org.bridgelabz.employeeleaveattendance.dto.response.EmployeeResponseDTO;
import org.bridgelabz.employeeleaveattendance.service.DepartmentService;
import org.bridgelabz.employeeleaveattendance.service.EmployeeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final EmployeeService employeeService;

    public DepartmentController(DepartmentService departmentService,EmployeeService employeeService) {
        this.departmentService = departmentService;
        this.employeeService=employeeService;
    }

    @PostMapping
    public ResponseEntity<DepartmentResponseDTO> createDepartment(
            @Valid @RequestBody DepartmentRequestDTO requestDTO) {

        DepartmentResponseDTO response =
                departmentService.createDepartment(requestDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponseDTO> getDepartmentById(
            @PathVariable Long id) {

        DepartmentResponseDTO response =
                departmentService.getDepartmentById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<DepartmentResponseDTO>> getAllDepartments() {

        List<DepartmentResponseDTO> response =
                departmentService.getAllDepartments();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{departmentId}/employees")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesByDepartment(
            @PathVariable Long departmentId) {

        List<EmployeeResponseDTO> response =
                employeeService.getEmployeesByDepartment(departmentId);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {

        departmentService.deleteDepartment(id);

        return ResponseEntity.noContent().build();
    }
}