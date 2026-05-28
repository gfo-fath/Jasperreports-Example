package com.gfo.repository;

import com.gfo.model.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    List<AttendanceRecord> findByEmployeeId(Long employeeId);

    List<AttendanceRecord> findByEmployeeIdOrderByCheckInTimeDesc(Long employeeId);

    List<AttendanceRecord> findByStatus(String status);

    @Query("SELECT a FROM AttendanceRecord a WHERE a.employeeId = :employeeId AND a.checkInTime BETWEEN :startDate AND :endDate")
    List<AttendanceRecord> findByEmployeeIdAndDateRange(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT a FROM AttendanceRecord a WHERE a.checkInTime BETWEEN :startDate AND :endDate")
    List<AttendanceRecord> findByCheckInTimeBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT COUNT(a) FROM AttendanceRecord a WHERE a.employeeId = :employeeId AND a.status = 'PRESENT'")
    long countPresentDaysByEmployee(@Param("employeeId") Long employeeId);

    @Query("SELECT SUM(a.workHours) FROM AttendanceRecord a WHERE a.employeeId = :employeeId")
    BigDecimal sumWorkHoursByEmployee(@Param("employeeId") Long employeeId);

    @Query("SELECT AVG(a.workHours) FROM AttendanceRecord a WHERE a.employeeId = :employeeId")
    BigDecimal avgWorkHoursByEmployee(@Param("employeeId") Long employeeId);

    @Query("SELECT a.employeeId, COUNT(a), SUM(a.workHours), AVG(a.workHours) FROM AttendanceRecord a GROUP BY a.employeeId")
    List<Object[]> getAttendanceSummaryByEmployee();

    @Query("SELECT a.status, COUNT(a) FROM AttendanceRecord a GROUP BY a.status")
    List<Object[]> countByStatus();

    @Query("SELECT COUNT(a) FROM AttendanceRecord a")
    long countTotalRecords();
}
