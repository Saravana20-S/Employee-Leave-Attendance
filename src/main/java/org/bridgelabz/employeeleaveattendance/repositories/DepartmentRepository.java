package org.bridgelabz.employeeleaveattendance.repositories;

import org.bridgelabz.employeeleaveattendance.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

}
