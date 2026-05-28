package com.gfo.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardStatsDTO {
    private long totalEmployees;
    private long totalDepartments;
    private BigDecimal averageSalary;
    private BigDecimal totalPayroll;
    private List<Map<String, Object>> departmentDistribution;
    
    public DashboardStatsDTO() {}

    public long getTotalEmployees() { return totalEmployees; }
    public void setTotalEmployees(long totalEmployees) { this.totalEmployees = totalEmployees; }

    public long getTotalDepartments() { return totalDepartments; }
    public void setTotalDepartments(long totalDepartments) { this.totalDepartments = totalDepartments; }

    public BigDecimal getAverageSalary() { return averageSalary; }
    public void setAverageSalary(BigDecimal averageSalary) { this.averageSalary = averageSalary; }

    public BigDecimal getTotalPayroll() { return totalPayroll; }
    public void setTotalPayroll(BigDecimal totalPayroll) { this.totalPayroll = totalPayroll; }

    public List<Map<String, Object>> getDepartmentDistribution() { return departmentDistribution; }
    public void setDepartmentDistribution(List<Map<String, Object>> departmentDistribution) { this.departmentDistribution = departmentDistribution; }
}