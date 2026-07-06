package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface EmployeeMapper {
    Employee selectById(Long id);
    Employee selectByUserId(Long userId);
    List<Employee> selectAll();
    int insert(Employee employee);
    int update(Employee employee);
    int delete(Long id);
    List<Employee> selectByDepartment(String department);
}