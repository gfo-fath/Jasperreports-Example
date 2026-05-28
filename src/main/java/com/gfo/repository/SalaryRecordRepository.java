package com.gfo.repository;

import com.gfo.model.SalaryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface SalaryRecordRepository extends JpaRepository<SalaryRecord, Long> {

    List<SalaryRecord> findByEmployeeId(Long employeeId);

    List<SalaryRecord> findByEmployeeIdOrderByPayDateDesc(Long employeeId);

    List<SalaryRecord> findByPayPeriodStartBetween(LocalDate startDate, LocalDate endDate);

    List<SalaryRecord> findByPayDateBetween(LocalDate startDate, LocalDate endDate);

    List<SalaryRecord> findByPayDate(LocalDate payDate);

    @Query("SELECT s FROM SalaryRecord s WHERE s.employeeId = :employeeId AND s.payPeriodStart >= :startDate AND s.payPeriodEnd <= :endDate")
    List<SalaryRecord> findByEmployeeIdAndPayPeriod(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT s FROM SalaryRecord s WHERE s.employeeId = :employeeId AND s.payDate BETWEEN :startDate AND :endDate")
    List<SalaryRecord> findByEmployeeIdAndPayDateBetween(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT SUM(s.baseSalary) FROM SalaryRecord s WHERE s.employeeId = :employeeId")
    BigDecimal sumBaseSalaryByEmployee(@Param("employeeId") Long employeeId);

    @Query("SELECT SUM(s.netSalary) FROM SalaryRecord s WHERE s.employeeId = :employeeId")
    BigDecimal sumNetSalaryByEmployee(@Param("employeeId") Long employeeId);

    @Query("SELECT AVG(s.netSalary) FROM SalaryRecord s WHERE s.employeeId = :employeeId")
    BigDecimal avgNetSalaryByEmployee(@Param("employeeId") Long employeeId);

    @Query("SELECT SUM(s.bonus) FROM SalaryRecord s WHERE s.employeeId = :employeeId")
    BigDecimal sumBonusByEmployee(@Param("employeeId") Long employeeId);

    @Query("SELECT SUM(s.overtimePay) FROM SalaryRecord s WHERE s.employeeId = :employeeId")
    BigDecimal sumOvertimePayByEmployee(@Param("employeeId") Long employeeId);

    @Query("SELECT s.employeeId, COUNT(s), SUM(s.baseSalary), SUM(s.netSalary), AVG(s.netSalary) FROM SalaryRecord s GROUP BY s.employeeId")
    List<Object[]> getSalarySummaryByEmployee();

    @Query("SELECT SUM(s.baseSalary) FROM SalaryRecord s WHERE s.payDate BETWEEN :startDate AND :endDate")
    BigDecimal sumBaseSalaryInPeriod(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(s.netSalary) FROM SalaryRecord s WHERE s.payDate BETWEEN :startDate AND :endDate")
    BigDecimal sumNetSalaryInPeriod(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(s) FROM SalaryRecord s")
    long countTotalRecords();

    @Query("SELECT MAX(s.payDate) FROM SalaryRecord s WHERE s.employeeId = :employeeId")
    LocalDate findLastPayDateByEmployee(@Param("employeeId") Long employeeId);
}
