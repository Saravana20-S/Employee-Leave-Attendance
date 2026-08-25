package org.bridgelabz.employeeleaveattendance.repositories;

import org.bridgelabz.employeeleaveattendance.model.LeaveRequest;
import org.bridgelabz.employeeleaveattendance.model.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployeeId(Long employeeId);

    List<LeaveRequest> findByStatus(LeaveStatus status);

    List<LeaveRequest> findByStartDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );
}