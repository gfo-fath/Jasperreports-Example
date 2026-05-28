package com.gfo.repository;

import com.gfo.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmail(String email);

    List<Employee> findByDepartmentId(Long departmentId);

    List<Employee> findByDepartmentIdOrderBySalaryDesc(Long departmentId);

    @Query("SELECT e FROM Employee e WHERE e.salary BETWEEN :minSalary AND :maxSalary")
    List<Employee> findBySalaryRange(@Param("minSalary") Double minSalary, @Param("maxSalary") Double maxSalary);

    @Query("SELECT e FROM Employee e WHERE e.hireDate BETWEEN :startDate AND :endDate")
    List<Employee> findByHireDateBetween(@Param("startDate") java.time.LocalDate startDate, @Param("endDate") java.time.LocalDate endDate);

    @Query("SELECT e FROM Employee e WHERE e.departmentId = :departmentId AND e.salary BETWEEN :minSalary AND :maxSalary")
    List<Employee> findByDepartmentIdAndSalaryBetween(@Param("departmentId") Long departmentId, @Param("minSalary") java.math.BigDecimal minSalary, @Param("maxSalary") java.math.BigDecimal maxSalary);

    @Query("SELECT e FROM Employee e ORDER BY e.departmentId, e.salary DESC")
    List<Employee> findAllOrderByDepartmentAndSalary();
    
    @Query("SELECT AVG(e.salary) FROM Employee e")
    BigDecimal findAverageSalary();
    
    @Query("SELECT SUM(e.salary) FROM Employee e")
    BigDecimal sumAllSalaries();
    
    @Query("SELECT e.departmentId, COUNT(e), AVG(e.salary), MIN(e.salary), MAX(e.salary) FROM Employee e GROUP BY e.departmentId")
    List<Object[]> countByDepartment();
    
    @Query("SELECT COUNT(e) FROM Employee e")
    long countTotalEmployees();
}