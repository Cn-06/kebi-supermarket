package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.Employee;
import com.kebi.supermarket.mapper.EmployeeMapper;
import com.kebi.supermarket.service.EmployeeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    
    private final EmployeeMapper employeeMapper;
    
    public EmployeeServiceImpl(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }
    
    @Override
    public Employee getById(Long id) {
        return employeeMapper.selectById(id);
    }
    
    @Override
    public Employee getByUserId(Long userId) {
        return employeeMapper.selectByUserId(userId);
    }
    
    @Override
    public List<Employee> getAll() {
        return employeeMapper.selectAll();
    }
    
    @Override
    public List<Employee> getByDepartment(String department) {
        return employeeMapper.selectByDepartment(department);
    }
    
    @Override
    public Employee save(Employee employee) {
        if (employee.getId() == null) {
            employeeMapper.insert(employee);
        } else {
            employeeMapper.update(employee);
        }
        return employee;
    }
    
    @Override
    public Employee update(Employee employee) {
        employeeMapper.update(employee);
        return employeeMapper.selectById(employee.getId());
    }
    
    @Override
    public void delete(Long id) {
        employeeMapper.delete(id);
    }
}