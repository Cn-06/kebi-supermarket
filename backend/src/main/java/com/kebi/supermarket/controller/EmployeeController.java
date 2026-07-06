package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.Employee;
import com.kebi.supermarket.service.EmployeeService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    
    private final EmployeeService employeeService;
    
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }
    
    @GetMapping
    public Result<Map<String, Object>> getAllEmployees(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        List<Employee> allEmployees = employeeService.getAll();
        
        if (keyword != null && !keyword.isEmpty()) {
            allEmployees = allEmployees.stream()
                    .filter(e -> e.getName() != null && e.getName().contains(keyword) ||
                                e.getEmployeeNo() != null && e.getEmployeeNo().contains(keyword))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        int total = allEmployees.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        
        List<Employee> pageEmployees;
        if (start >= total) {
            pageEmployees = new ArrayList<>();
        } else {
            pageEmployees = allEmployees.subList(start, end);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageEmployees);
        result.put("total", total);
        
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<Employee> getEmployeeById(@PathVariable("id") Long id) {
        Employee employee = employeeService.getById(id);
        if (employee != null) {
            return Result.success(employee);
        }
        return Result.error(404, "员工不存在");
    }
    
    @GetMapping("/user/{userId}")
    public Result<Employee> getEmployeeByUserId(@PathVariable("userId") Long userId) {
        Employee employee = employeeService.getByUserId(userId);
        if (employee != null) {
            return Result.success(employee);
        }
        return Result.error(404, "员工不存在");
    }
    
    @GetMapping("/department/{department}")
    public Result<List<Employee>> getEmployeesByDepartment(@PathVariable("department") String department) {
        return Result.success(employeeService.getByDepartment(department));
    }
    
    @PostMapping
    public Result<Employee> createEmployee(@RequestBody Employee employee) {
        if (employee.getEmployeeNo() == null || employee.getEmployeeNo().isEmpty()) {
            employee.setEmployeeNo("EMP" + System.currentTimeMillis());
        }
        Employee savedEmployee = employeeService.save(employee);
        return Result.success("创建成功", savedEmployee);
    }
    
    @PutMapping("/{id}")
    public Result<Employee> updateEmployee(@PathVariable("id") Long id, @RequestBody Employee employee) {
        employee.setId(id);
        Employee updatedEmployee = employeeService.update(employee);
        return Result.success("更新成功", updatedEmployee);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteEmployee(@PathVariable("id") Long id) {
        employeeService.delete(id);
        return Result.successWithMessage("删除成功");
    }
}