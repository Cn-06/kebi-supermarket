package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.Employee;

import java.util.List;

public interface EmployeeService {
    Employee getById(Long id);
    Employee getByUserId(Long userId);
    List<Employee> getAll();
    List<Employee> getByDepartment(String department);
    Employee save(Employee employee);
    Employee update(Employee employee);
    void delete(Long id);
}