package org.bridgelabz.employeeleaveattendance.controller;

import jakarta.validation.Valid;
import org.bridgelabz.employeeleaveattendance.dto.request.AttendanceRequestDTO;
import org.bridgelabz.employeeleaveattendance.dto.response.AttendanceResponseDTO;
import org.bridgelabz.employeeleaveattendance.service.AttendanceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(
            AttendanceService attendanceService) {

        this.attendanceService = attendanceService;
    }

    // Mark attendance
    @PostMapping
    public ResponseEntity<AttendanceResponseDTO> markAttendance(
            @Valid @RequestBody AttendanceRequestDTO requestDTO) {

        AttendanceResponseDTO response =
                attendanceService.markAttendance(requestDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get attendance by ID
    @GetMapping("/{id}")
    public ResponseEntity<AttendanceResponseDTO> getAttendanceById(
            @PathVariable Long id) {

        AttendanceResponseDTO response =
                attendanceService.getAttendanceById(id);

        return ResponseEntity.ok(response);
    }

    // Get employee attendance
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<AttendanceResponseDTO>>
    getEmployeeAttendance(
            @PathVariable Long employeeId) {

        List<AttendanceResponseDTO> response =
                attendanceService.getEmployeeAttendance(employeeId);

        return ResponseEntity.ok(response);
    }

    // Get attendance by date
    @GetMapping("/date/{date}")
    public ResponseEntity<List<AttendanceResponseDTO>>
    getAttendanceByDate(
            @PathVariable LocalDate date) {

        List<AttendanceResponseDTO> response =
                attendanceService.getAttendanceByDate(date);

        return ResponseEntity.ok(response);
    }

    // Get attendance between dates
    @GetMapping("/between")
    public ResponseEntity<List<AttendanceResponseDTO>>
    getAttendanceBetweenDates(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        List<AttendanceResponseDTO> response =
                attendanceService.getAttendanceBetweenDates(
                        startDate,
                        endDate
                );

        return ResponseEntity.ok(response);
    }
}