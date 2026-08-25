package org.bridgelabz.employeeleaveattendance.service;

import org.bridgelabz.employeeleaveattendance.dto.request.EmployeeRequestDTO;
import org.bridgelabz.employeeleaveattendance.dto.response.EmployeeResponseDTO;
import org.bridgelabz.employeeleaveattendance.exception.DepartmentNotFoundException;
import org.bridgelabz.employeeleaveattendance.exception.EmployeeNotFoundException;
import org.bridgelabz.employeeleaveattendance.model.Department;
import org.bridgelabz.employeeleaveattendance.model.Employee;
import org.bridgelabz.employeeleaveattendance.model.EmployeeStatus;
import org.bridgelabz.employeeleaveattendance.repositories.DepartmentRepository;
import org.bridgelabz.employeeleaveattendance.repositories.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository) {

        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    // Create Employee
    public EmployeeResponseDTO createEmployee(
            EmployeeRequestDTO requestDTO) {

        // 1. Check whether email already exists
        if (employeeRepository.findByEmail(requestDTO.getEmail()).isPresent()) {

            throw new EmployeeNotFoundException(
                    "Employee with email "
                            + requestDTO.getEmail()
                            + " already exists"
            );
        }

        // 2. Find Department
        Department department = departmentRepository
                .findById(requestDTO.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException("Department with ID "+ requestDTO.getDepartmentId() + " not found"));

        // 3. Create Employee entity
        Employee employee = new Employee();

        employee.setName(requestDTO.getName());
        employee.setEmail(requestDTO.getEmail());
        employee.setPhone(requestDTO.getPhone());
        employee.setRole(requestDTO.getRole());

        // New employees are ACTIVE by default
        employee.setStatus(EmployeeStatus.ACTIVE);

        // Set Department relationship
        employee.setDepartment(department);

        // 4. Save Employee
        Employee savedEmployee =
                employeeRepository.save(employee);

        // 5. Convert Entity -> Response DTO
        return convertToResponseDTO(savedEmployee);
    }

    // Get Employee by ID
    public EmployeeResponseDTO getEmployeeById(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with ID " + id + " not found"));

        return convertToResponseDTO(employee);
    }

    // Get All Employees with Pagination + Sorting
    public Page<EmployeeResponseDTO> getAllEmployees(
            Pageable pageable) {

        return employeeRepository
                .findAll(pageable)
                .map(this::convertToResponseDTO);
    }

    // Update Employee
    public EmployeeResponseDTO updateEmployee(
            Long id,
            EmployeeRequestDTO requestDTO) {

        // 1. Find Employee
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with ID " + id + " not found"));

        // 2. Check email only if email is changed
        if (!employee.getEmail().equals(requestDTO.getEmail())) {

            if (employeeRepository
                    .findByEmail(requestDTO.getEmail())
                    .isPresent()) {

                throw new EmployeeNotFoundException(
                        "Employee with email "
                                + requestDTO.getEmail()
                                + " already exists"
                );
            }
        }

        // 3. Find Department
        Department department = departmentRepository
                .findById(requestDTO.getDepartmentId())
                .orElseThrow(() ->
                        new DepartmentNotFoundException(
                                "Department with ID "
                                        + requestDTO.getDepartmentId()
                                        + " not found"
                        ));

        // 4. Update Employee fields
        employee.setName(requestDTO.getName());
        employee.setEmail(requestDTO.getEmail());
        employee.setPhone(requestDTO.getPhone());
        employee.setRole(requestDTO.getRole());
        employee.setDepartment(department);

        // 5. Save Updated Employee
        Employee updatedEmployee =
                employeeRepository.save(employee);

        return convertToResponseDTO(updatedEmployee);
    }

    // Search Employees by Name
    public Page<EmployeeResponseDTO> searchEmployees(
            String name,
            Pageable pageable) {

        return employeeRepository
                .findByNameContainingIgnoreCase(name, pageable)
                .map(this::convertToResponseDTO);
    }

    // Find Employees by Department
    // No pagination
    public List<EmployeeResponseDTO> getEmployeesByDepartment(
            Long departmentId) {

        return employeeRepository
                .findByDepartmentId(departmentId)
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // Search Employees by Name + Department
    public Page<EmployeeResponseDTO> searchEmployeesByDepartment(
            String name,
            Long departmentId,
            Pageable pageable) {

        return employeeRepository
                .findByNameContainingIgnoreCaseAndDepartmentId(
                        name,
                        departmentId,
                        pageable
                )
                .map(this::convertToResponseDTO);
    }

    // Delete Employee
    public void deleteEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with ID " + id + " not found"));

        employeeRepository.delete(employee);
    }

    // Entity -> Response DTO
    private EmployeeResponseDTO convertToResponseDTO(
            Employee employee) {

        return new EmployeeResponseDTO(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getDepartment().getName(),
                employee.getRole(),
                employee.getStatus()
        );
    }
}