package org.bridgelabz.employeeleaveattendance.service;

import org.bridgelabz.employeeleaveattendance.dto.request.LeaveRequestDTO;
import org.bridgelabz.employeeleaveattendance.dto.response.LeaveResponseDTO;
import org.bridgelabz.employeeleaveattendance.exception.EmployeeNotFoundException;
import org.bridgelabz.employeeleaveattendance.exception.LeaveNotFoundException;
import org.bridgelabz.employeeleaveattendance.model.Employee;
import org.bridgelabz.employeeleaveattendance.model.LeaveRequest;
import org.bridgelabz.employeeleaveattendance.model.LeaveStatus;
import org.bridgelabz.employeeleaveattendance.repositories.EmployeeRepository;
import org.bridgelabz.employeeleaveattendance.repositories.LeaveRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;

    public LeaveService(
            LeaveRepository leaveRepository,
            EmployeeRepository employeeRepository) {

        this.leaveRepository = leaveRepository;
        this.employeeRepository = employeeRepository;
    }

    // Create Leave Request
    public LeaveResponseDTO createLeave(
            Long employeeId,
            LeaveRequestDTO requestDTO) {

        // 1. Find employee
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee with ID "
                                        + employeeId
                                        + " not found"
                        ));

        // 2. Check employee is ACTIVE
        if (employee.getStatus().name().equals("INACTIVE")) {

            throw new RuntimeException(
                    "Inactive employee cannot apply for leave"
            );
        }

        // 3. Check end date
        if (requestDTO.getEndDate()
                .isBefore(requestDTO.getStartDate())) {

            throw new RuntimeException(
                    "End date cannot be before start date"
            );
        }

        // 4. Create LeaveRequest entity
        LeaveRequest leaveRequest = new LeaveRequest();

        leaveRequest.setEmployee(employee);
        leaveRequest.setLeaveType(requestDTO.getLeaveType());
        leaveRequest.setStartDate(requestDTO.getStartDate());
        leaveRequest.setEndDate(requestDTO.getEndDate());
        leaveRequest.setReason(requestDTO.getReason());

        // New leave requests start as PENDING
        leaveRequest.setStatus(LeaveStatus.PENDING);

        // 5. Save
        LeaveRequest savedLeave =
                leaveRepository.save(leaveRequest);

        // 6. Convert to response DTO
        return convertToResponseDTO(savedLeave);
    }

    // Get Leave by ID
    public LeaveResponseDTO getLeaveById(Long id) {

        LeaveRequest leaveRequest =
                leaveRepository.findById(id)
                        .orElseThrow(() ->
                                new LeaveNotFoundException(
                                        "Leave request with ID "
                                                + id
                                                + " not found"
                                ));

        return convertToResponseDTO(leaveRequest);
    }

    // Get all leaves of an employee
    public List<LeaveResponseDTO> getEmployeeLeaves(
            Long employeeId) {

        // Make sure employee exists
        employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee with ID "
                                        + employeeId
                                        + " not found"
                        ));

        return leaveRepository
                .findByEmployeeId(employeeId)
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // Get leaves by status
    public List<LeaveResponseDTO> getLeavesByStatus(
            LeaveStatus status) {

        return leaveRepository
                .findByStatus(status)
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // Approve Leave
    public LeaveResponseDTO approveLeave(
            Long leaveId,
            Long approverId) {

        LeaveRequest leaveRequest =
                leaveRepository.findById(leaveId)
                        .orElseThrow(() ->
                                new LeaveNotFoundException(
                                        "Leave request with ID "
                                                + leaveId
                                                + " not found"
                                ));

        Employee approver =
                employeeRepository.findById(approverId)
                        .orElseThrow(() ->
                                new LeaveNotFoundException(
                                        "Approver with ID "
                                                + approverId
                                                + " not found"
                                ));

        // Only PENDING leave can be approved
        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {

            throw new LeaveNotFoundException(
                    "Only pending leave can be approved"
            );
        }

        leaveRequest.setStatus(LeaveStatus.APPROVED);
        leaveRequest.setApprovedBy(approver);

        LeaveRequest updatedLeave =
                leaveRepository.save(leaveRequest);

        return convertToResponseDTO(updatedLeave);
    }

    // Reject Leave
    public LeaveResponseDTO rejectLeave(
            Long leaveId,
            Long approverId) {

        LeaveRequest leaveRequest =
                leaveRepository.findById(leaveId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Leave request with ID "
                                                + leaveId
                                                + " not found"
                                ));

        Employee approver =
                employeeRepository.findById(approverId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Approver with ID "
                                                + approverId
                                                + " not found"
                                ));

        // Only PENDING leave can be rejected
        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {

            throw new RuntimeException(
                    "Only pending leave can be rejected"
            );
        }

        leaveRequest.setStatus(LeaveStatus.REJECTED);
        leaveRequest.setApprovedBy(approver);

        LeaveRequest updatedLeave =
                leaveRepository.save(leaveRequest);

        return convertToResponseDTO(updatedLeave);
    }

    // Cancel Leave
    public LeaveResponseDTO cancelLeave(Long leaveId) {

        LeaveRequest leaveRequest =
                leaveRepository.findById(leaveId)
                        .orElseThrow(() ->
                                new LeaveNotFoundException(
                                        "Leave request with ID "
                                                + leaveId
                                                + " not found"
                                ));

        // Only PENDING leave can be cancelled
        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {

            throw new LeaveNotFoundException(
                    "Only pending leave can be cancelled"
            );
        }

        leaveRequest.setStatus(LeaveStatus.CANCELLED);

        LeaveRequest updatedLeave =
                leaveRepository.save(leaveRequest);

        return convertToResponseDTO(updatedLeave);
    }

    // Entity -> Response DTO
    private LeaveResponseDTO convertToResponseDTO(
            LeaveRequest leaveRequest) {

        Long approvedById = null;

        if (leaveRequest.getApprovedBy() != null) {
            approvedById =
                    leaveRequest.getApprovedBy().getId();
        }

        return new LeaveResponseDTO(
                leaveRequest.getId(),
                leaveRequest.getEmployee().getId(),
                leaveRequest.getEmployee().getName(),
                leaveRequest.getLeaveType(),
                leaveRequest.getStartDate(),
                leaveRequest.getEndDate(),
                leaveRequest.getReason(),
                leaveRequest.getStatus(),
                approvedById
        );
    }
}