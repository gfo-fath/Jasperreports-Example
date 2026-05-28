package com.gfo.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.RestController;

import com.gfo.model.Department;
import com.gfo.model.Employee;
import com.gfo.repository.DepartmentRepository;
import com.gfo.repository.EmployeeRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;


    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllEmployees() {
        log.info("📋 获取全部员工列表");
        List<Employee> employees = employeeRepository.findAllOrderByDepartmentAndSalary();
        log.info("✅ 查询到 {} 名员工", employees.size());

        Map<Long, String> departmentMap = new HashMap<>();
        try {
            List<Department> allDepartments = departmentRepository.findAll();
            for (Department dept : allDepartments) {
                departmentMap.put(dept.getId(), dept.getName());
            }
        } catch (Exception e) {
            log.warn("⚠️ 无法加载部门信息: {}", e.getMessage());
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Employee emp : employees) {
            Map<String, Object> empMap = new HashMap<>();
            empMap.put("id", emp.getId());
            empMap.put("empNo", emp.getEmpNo());
            empMap.put("name", emp.getName());
            empMap.put("email", emp.getEmail());
            empMap.put("phone", emp.getPhone());
            empMap.put("gender", emp.getGender());
            empMap.put("birthDate", emp.getBirthDate());
            empMap.put("departmentId", emp.getDepartmentId());

            String deptName = (emp.getDepartmentId() != null)
                    ? departmentMap.getOrDefault(emp.getDepartmentId(), "未知部门")
                    : "未分配";
            empMap.put("department", deptName);

            empMap.put("position", emp.getPosition());
            empMap.put("salary", emp.getSalary());
            empMap.put("hireDate", emp.getHireDate());
            empMap.put("address", emp.getAddress());
            empMap.put("status", emp.getStatus());
            empMap.put("avatarUrl", emp.getAvatarUrl());
            empMap.put("createdAt", emp.getCreatedAt());
            empMap.put("updatedAt", emp.getUpdatedAt());

            result.add(empMap);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<List<Employee>> getEmployeesByDepartment(@PathVariable String department) {
        log.info("📋 按部门查询员工: department={}", department);
        List<Employee> employees = employeeRepository.findAll();
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/salary-range")
    public ResponseEntity<List<Employee>> getEmployeesBySalaryRange(
            @RequestParam Double minSalary,
            @RequestParam Double maxSalary) {
        log.info("📋 按薪资范围查询: {} - {}", minSalary, maxSalary);
        List<Employee> employees = employeeRepository.findBySalaryRange(minSalary, maxSalary);
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/departments")
    public ResponseEntity<?> getDepartments() {
        try {
            log.info("🏢 获取部门列表");

            List<Department> departments = departmentRepository.findAll();
            List<String> departmentNames = departments.stream()
                    .map(Department::getName)
                    .filter(name -> name != null && !name.isEmpty())
                    .sorted()
                    .collect(Collectors.toList());

            log.info("✅ 查询到 {} 个部门: {}", departmentNames.size(), departmentNames);
            return ResponseEntity.ok(departmentNames);
        } catch (Exception e) {
            log.error("❌ 获取部门列表失败: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取部门列表失败");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("exceptionType", e.getClass().getSimpleName());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/departments/list")
    public ResponseEntity<List<Department>> getDepartmentList() {
        try {
            log.info("🏢 获取部门完整列表");
            List<Department> departments = departmentRepository.findAll();
            log.info("✅ 查询到 {} 个部门", departments.size());
            return ResponseEntity.ok(departments);
        } catch (Exception e) {
            log.error("❌ 获取部门完整列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }

    @PostMapping("/createEmployee")
    public ResponseEntity<?> createEmployee(@RequestBody Employee employee) {
        try {
            log.info("➕ 创建新员工: {}", employee.getName());

            if (employee.getEmail() != null && !employee.getEmail().trim().isEmpty()) {
                boolean emailExists = employeeRepository.existsByEmail(employee.getEmail().trim());
                if (emailExists) {
                    log.warn("⚠️ 邮箱已存在: {}", employee.getEmail());
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("error", "创建员工失败");
                    errorResponse.put("message", "邮箱 '" + employee.getEmail() + "' 已被使用，请更换其他邮箱");
                    errorResponse.put("field", "email");
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
                }
            }

            Employee savedEmployee = employeeRepository.save(employee);
            log.info("✅ 员工创建成功: id={}, name={}", savedEmployee.getId(), savedEmployee.getName());
            return ResponseEntity.ok(savedEmployee);
        } catch (DataIntegrityViolationException e) {
            log.error("❌ 数据完整性错误: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "数据验证失败");

            String errorMessage = e.getMessage();
            if (errorMessage.contains("uk_email")) {
                errorResponse.put("message", "邮箱已被使用");
                errorResponse.put("field", "email");
            } else if (errorMessage.contains("uk_emp_no")) {
                errorResponse.put("message", "工号已存在");
                errorResponse.put("field", "empNo");
            } else {
                errorResponse.put("message", "数据重复或违反约束条件");
            }

            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
        } catch (Exception e) {
            log.error("❌ 创建员工失败: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "创建员工失败");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("exceptionType", e.getClass().getSimpleName());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable Long id, @RequestBody Employee employee) {
        log.info("✏️ 修改员工信息: id={}", id);

        try {
            Employee existingEmployee = employeeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("员工不存在: " + id));

            existingEmployee.setName(employee.getName());
            existingEmployee.setEmail(employee.getEmail());
            existingEmployee.setPhone(employee.getPhone());
            existingEmployee.setGender(employee.getGender());
            existingEmployee.setBirthDate(employee.getBirthDate());
            existingEmployee.setDepartmentId(employee.getDepartmentId());
            existingEmployee.setPosition(employee.getPosition());
            existingEmployee.setSalary(employee.getSalary());
            existingEmployee.setHireDate(employee.getHireDate());
            existingEmployee.setAddress(employee.getAddress());
            existingEmployee.setStatus(employee.getStatus());

            Employee updatedEmployee = employeeRepository.save(existingEmployee);
            log.info("✅ 员工修改成功: id={}, name={}", updatedEmployee.getId(), updatedEmployee.getName());
            return ResponseEntity.ok(updatedEmployee);
        } catch (RuntimeException e) {
            log.error("❌ 修改员工失败: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "修改员工失败");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("exceptionType", e.getClass().getSimpleName());

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        log.info("🗑️ 删除员工: id={}", id);

        try {
            Employee employee = employeeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("员工不存在: " + id));

            employeeRepository.delete(employee);
            log.info("✅ 员工删除成功: id={}", id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "员工删除成功");
            response.put("id", id);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("❌ 删除员工失败: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "删除员工失败");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("exceptionType", e.getClass().getSimpleName());

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
}