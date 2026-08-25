package org.bridgelabz.employeeleaveattendance.controller;

import jakarta.validation.Valid;
import org.bridgelabz.employeeleaveattendance.dto.request.LeaveRequestDTO;
import org.bridgelabz.employeeleaveattendance.dto.response.LeaveResponseDTO;
import org.bridgelabz.employeeleaveattendance.model.LeaveStatus;
import org.bridgelabz.employeeleaveattendance.service.LeaveService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    // Create leave request
    @PostMapping("/employee/{employeeId}")
    public ResponseEntity<LeaveResponseDTO> createLeave(
            @PathVariable Long employeeId,
            @Valid @RequestBody LeaveRequestDTO requestDTO) {

        LeaveResponseDTO response =
                leaveService.createLeave(employeeId, requestDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get leave by ID
    @GetMapping("/{id}")
    public ResponseEntity<LeaveResponseDTO> getLeaveById(
            @PathVariable Long id) {

        LeaveResponseDTO response =
                leaveService.getLeaveById(id);

        return ResponseEntity.ok(response);
    }

    // Get all leaves of an employee
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveResponseDTO>> getEmployeeLeaves(
            @PathVariable Long employeeId) {

        List<LeaveResponseDTO> response =
                leaveService.getEmployeeLeaves(employeeId);

        return ResponseEntity.ok(response);
    }

    // Get leaves by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<LeaveResponseDTO>> getLeavesByStatus(
            @PathVariable LeaveStatus status) {

        List<LeaveResponseDTO> response =
                leaveService.getLeavesByStatus(status);

        return ResponseEntity.ok(response);
    }

    // Approve leave
    @PutMapping("/{leaveId}/approve/{approverId}")
    public ResponseEntity<LeaveResponseDTO> approveLeave(
            @PathVariable Long leaveId,
            @PathVariable Long approverId) {

        LeaveResponseDTO response =
                leaveService.approveLeave(leaveId, approverId);

        return ResponseEntity.ok(response);
    }

    // Reject leave
    @PutMapping("/{leaveId}/reject/{approverId}")
    public ResponseEntity<LeaveResponseDTO> rejectLeave(
            @PathVariable Long leaveId,
            @PathVariable Long approverId) {

        LeaveResponseDTO response =
                leaveService.rejectLeave(leaveId, approverId);

        return ResponseEntity.ok(response);
    }

    // Cancel leave
    @PutMapping("/{leaveId}/cancel")
    public ResponseEntity<LeaveResponseDTO> cancelLeave(
            @PathVariable Long leaveId) {

        LeaveResponseDTO response =
                leaveService.cancelLeave(leaveId);

        return ResponseEntity.ok(response);
    }
}