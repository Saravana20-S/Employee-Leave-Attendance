package org.bridgelabz.employeeleaveattendance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bridgelabz.employeeleaveattendance.model.EmployeeStatus;
import org.bridgelabz.employeeleaveattendance.model.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponseDTO {

    private Long id;

    private String name;

    private String email;

    private String phone;

    private String departmentName;

    private Role role;

    private EmployeeStatus status;
}