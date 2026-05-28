package com.gfo.repository;

import com.gfo.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByName(String name);

    List<Department> findByManagerName(String managerName);

    List<Department> findByBudgetBetween(BigDecimal minBudget, BigDecimal maxBudget);

    List<Department> findByBudgetGreaterThanOrderByBudgetDesc(BigDecimal budget);

    List<Department> findByCreatedDateBetween(
            java.time.LocalDate startDate,
            java.time.LocalDate endDate
    );

    @Query("SELECT d FROM Department d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Department> findByNameContainingIgnoreCase(@Param("name") String name);

    @Query("SELECT d FROM Department d ORDER BY d.name ASC")
    List<Department> findAllOrderByName();

    @Query("SELECT COUNT(d) FROM Department d")
    long countTotalDepartments();

    @Query("SELECT SUM(d.budget) FROM Department d")
    BigDecimal sumAllBudgets();

    @Query("SELECT AVG(d.budget) FROM Department d")
    BigDecimal avgBudget();

    @Query("SELECT MAX(d.budget) FROM Department d")
    BigDecimal maxBudget();

    @Query("SELECT MIN(d.budget) FROM Department d")
    BigDecimal minBudget();

    boolean existsByName(String name);
}
