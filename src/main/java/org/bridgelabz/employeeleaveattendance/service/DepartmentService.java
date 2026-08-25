package org.bridgelabz.employeeleaveattendance.service;

import org.bridgelabz.employeeleaveattendance.dto.request.DepartmentRequestDTO;
import org.bridgelabz.employeeleaveattendance.dto.response.DepartmentResponseDTO;
import org.bridgelabz.employeeleaveattendance.model.Department;
import org.bridgelabz.employeeleaveattendance.repositories.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public DepartmentResponseDTO createDepartment(DepartmentRequestDTO requestDTO) {

        Department department = new Department();

        department.setName(requestDTO.getName());
        department.setDescription(requestDTO.getDescription());

        Department savedDepartment =
                departmentRepository.save(department);

        return convertToResponseDTO(savedDepartment);
    }

    public DepartmentResponseDTO getDepartmentById(Long id) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Department with ID " + id + " not found"
                        ));

        return convertToResponseDTO(department);
    }

    public List<DepartmentResponseDTO> getAllDepartments() {

        return departmentRepository.findAll()
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    public void deleteDepartment(Long id) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Department with ID " + id + " not found"
                        ));

        if (!department.getEmployees().isEmpty()) {
            throw new RuntimeException(
                    "Cannot delete department because employees are associated with it"
            );
        }

        departmentRepository.delete(department);
    }

    private DepartmentResponseDTO convertToResponseDTO(Department department) {

        return new DepartmentResponseDTO(
                department.getId(),
                department.getName(),
                department.getDescription()
        );
    }
}