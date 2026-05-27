package com.trung.thread.exercise.excel.repository;

import com.trung.thread.exercise.excel.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
