package org.bridgelabz.employeeleaveattendance.service;

import org.bridgelabz.employeeleaveattendance.dto.request.AttendanceRequestDTO;
import org.bridgelabz.employeeleaveattendance.dto.response.AttendanceResponseDTO;
import org.bridgelabz.employeeleaveattendance.exception.AttendanceNotFoundException;
import org.bridgelabz.employeeleaveattendance.exception.EmployeeNotFoundException;
import org.bridgelabz.employeeleaveattendance.exception.LeaveNotFoundException;
import org.bridgelabz.employeeleaveattendance.model.Attendance;
import org.bridgelabz.employeeleaveattendance.model.Employee;
import org.bridgelabz.employeeleaveattendance.repositories.AttendanceRepository;
import org.bridgelabz.employeeleaveattendance.repositories.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository) {

        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
    }

    // Mark Attendance
    public AttendanceResponseDTO markAttendance(
            AttendanceRequestDTO requestDTO) {

        // 1. Find employee
        Employee employee = employeeRepository
                .findById(requestDTO.getEmployeeId())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee with ID "
                                        + requestDTO.getEmployeeId()
                                        + " not found"
                        ));

        // 2. Check duplicate attendance
        if (attendanceRepository
                .findByEmployeeIdAndAttendanceDate(
                        requestDTO.getEmployeeId(),
                        requestDTO.getAttendanceDate()
                )
                .isPresent()) {

            throw new AttendanceNotFoundException(
                    "Attendance already exists for employee ID "
                            + requestDTO.getEmployeeId()
                            + " on "
                            + requestDTO.getAttendanceDate()
            );
        }

        // 3. Create Attendance entity
        Attendance attendance = new Attendance();

        attendance.setEmployee(employee);
        attendance.setAttendanceDate(
                requestDTO.getAttendanceDate()
        );
        attendance.setStatus(requestDTO.getStatus());

        // 4. Save
        Attendance savedAttendance =
                attendanceRepository.save(attendance);

        // 5. Convert to response DTO
        return convertToResponseDTO(savedAttendance);
    }

    // Get attendance by ID
    public AttendanceResponseDTO getAttendanceById(Long id) {

        Attendance attendance =
                attendanceRepository.findById(id)
                        .orElseThrow(() ->
                                new AttendanceNotFoundException(
                                        "Attendance with ID "
                                                + id
                                                + " not found"
                                ));

        return convertToResponseDTO(attendance);
    }

    // Get employee attendance
    public List<AttendanceResponseDTO> getEmployeeAttendance(
            Long employeeId) {

        employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee with ID "
                                        + employeeId
                                        + " not found"
                        ));

        return attendanceRepository
                .findByEmployeeId(employeeId)
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // Get attendance for a particular date
    public List<AttendanceResponseDTO> getAttendanceByDate(
            LocalDate date) {

        return attendanceRepository
                .findByAttendanceDate(date)
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // Get attendance between two dates
    public List<AttendanceResponseDTO> getAttendanceBetweenDates(
            LocalDate startDate,
            LocalDate endDate) {

        if (endDate.isBefore(startDate)) {

            throw new LeaveNotFoundException(
                    "End date cannot be before start date"
            );
        }

        return attendanceRepository
                .findByAttendanceDateBetween(
                        startDate,
                        endDate
                )
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // Entity -> Response DTO
    private AttendanceResponseDTO convertToResponseDTO(
            Attendance attendance) {

        return new AttendanceResponseDTO(
                attendance.getId(),
                attendance.getEmployee().getId(),
                attendance.getEmployee().getName(),
                attendance.getAttendanceDate(),
                attendance.getStatus()
        );
    }
}