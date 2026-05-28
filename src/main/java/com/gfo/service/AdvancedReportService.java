package com.gfo.service;

import com.gfo.dto.DashboardStatsDTO;
import com.gfo.dto.ReportRequest;
import com.gfo.model.*;
import com.gfo.repository.*;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.export.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class AdvancedReportService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private AttendanceRecordRepository attendanceRecordRepository;

    @Autowired
    private SalaryRecordRepository salaryRecordRepository;

    public byte[] generateSalaryReport(ReportRequest request) throws Exception {
        log.info("📊 [高级报表] 生成薪资报表 - 从数据库获取真实数据");

        List<SalaryRecord> salaryRecords;
        if (request.getDepartment() != null && !request.getDepartment().isEmpty()) {
            Department dept = departmentRepository.findByName(request.getDepartment()).orElse(null);
            if (dept != null) {
                List<Employee> employeesInDept = employeeRepository.findByDepartmentId(dept.getId());
                List<Long> employeeIds = employeesInDept.stream().map(Employee::getId).collect(java.util.stream.Collectors.toList());
                salaryRecords = new ArrayList<>();
                for (Long empId : employeeIds) {
                    salaryRecords.addAll(salaryRecordRepository.findByEmployeeId(empId));
                }
            } else {
                salaryRecords = salaryRecordRepository.findAll();
            }
        } else if (request.getStartDate() != null && request.getEndDate() != null) {
            salaryRecords = salaryRecordRepository.findByPayDateBetween(request.getStartDate(), request.getEndDate());
        } else {
            salaryRecords = salaryRecordRepository.findAll();
        }

        Map<String, Object> parameters = createBaseParameters(request);
        parameters.put("REPORT_TYPE", "Salary Detail Report");
        parameters.put("REPORT_SUBTITLE", "Monthly salary breakdown with bonuses and deductions");

        List<Map<String, Object>> salaryData = convertSalaryRecordsToMap(salaryRecords);

        return exportToFormat(createSimplePrint(salaryData, parameters), request.getReportType());
    }

    public byte[] generateAttendanceReport(ReportRequest request) throws Exception {
        log.info("📊 [高级报表] 生成考勤报表 - 从数据库获取真实数据");

        List<AttendanceRecord> attendanceRecords;
        if (request.getDepartment() != null && !request.getDepartment().isEmpty()) {
            Department dept = departmentRepository.findByName(request.getDepartment()).orElse(null);
            if (dept != null) {
                List<Employee> employeesInDept = employeeRepository.findByDepartmentId(dept.getId());
                List<Long> employeeIds = employeesInDept.stream().map(Employee::getId).collect(java.util.stream.Collectors.toList());
                attendanceRecords = new ArrayList<>();
                for (Long empId : employeeIds) {
                    attendanceRecords.addAll(attendanceRecordRepository.findByEmployeeId(empId));
                }
            } else {
                attendanceRecords = attendanceRecordRepository.findAll();
            }
        } else if (request.getStartDate() != null && request.getEndDate() != null) {
            LocalDateTime startDateTime = request.getStartDate().atStartOfDay();
            LocalDateTime endDateTime = request.getEndDate().atTime(23, 59, 59);
            attendanceRecords = attendanceRecordRepository.findByCheckInTimeBetween(startDateTime, endDateTime);
        } else {
            attendanceRecords = attendanceRecordRepository.findAll();
        }

        Map<String, Object> parameters = createBaseParameters(request);
        parameters.put("REPORT_TYPE", "Attendance Record Report");
        parameters.put("REPORT_SUBTITLE", "Daily attendance records with work hours");

        List<Map<String, Object>> attendanceData = convertAttendanceRecordsToMap(attendanceRecords);

        return exportToFormat(createSimplePrint(attendanceData, parameters), request.getReportType());
    }

    public byte[] generateDepartmentStatsReport(ReportRequest request) throws Exception {
        Map<String, Object> parameters = createBaseParameters(request);
        parameters.put("REPORT_TYPE", "Department Statistics Report");
        parameters.put("REPORT_SUBTITLE", "Department-wise performance metrics");
        
        List<Object[]> deptStats = employeeRepository.countByDepartment();
        List<Map<String, Object>> statsData = convertDeptStatsToList(deptStats);
        
        return exportToFormat(createSimplePrint(statsData, parameters), request.getReportType());
    }

    public byte[] generateEmployeeSummaryReport(ReportRequest request) throws Exception {
        List<Employee> employees = getFilteredEmployees(request);
        Map<String, Object> parameters = createBaseParameters(request);
        parameters.put("REPORT_TYPE", "Employee Summary Report");
        parameters.put("REPORT_SUBTITLE", "Comprehensive employee overview with historical data");

        Map<Long, String> departmentMap = new HashMap<>();
        try {
            List<Department> allDepartments = departmentRepository.findAll();
            for (Department dept : allDepartments) {
                departmentMap.put(dept.getId(), dept.getName());
            }
        } catch (Exception e) {
            log.warn("⚠️ 无法加载部门信息: {}", e.getMessage());
        }

        List<Map<String, Object>> employeeData = new ArrayList<>();
        for (Employee emp : employees) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", String.valueOf(emp.getId()));
            item.put("name", emp.getName());
            item.put("email", emp.getEmail());
            String deptName = (emp.getDepartmentId() != null) ? departmentMap.getOrDefault(emp.getDepartmentId(), "Unknown") : "Unknown";
            item.put("department", deptName);
            item.put("salary", emp.getSalary() != null ? emp.getSalary().toString() : "0.00");
            item.put("position", emp.getPosition());
            item.put("hireDate", emp.getHireDate() != null ? emp.getHireDate().toString() : "");
            employeeData.add(item);
        }

        return generateJasperReport("employee_summary", employeeData, parameters, request.getReportType());
    }

    public DashboardStatsDTO getDashboardStats() {
        DashboardStatsDTO stats = new DashboardStatsDTO();

        long totalEmps = employeeRepository.countTotalEmployees();
        stats.setTotalEmployees(totalEmps);

        List<Object[]> deptStats = employeeRepository.countByDepartment();
        stats.setTotalDepartments(deptStats.size());

        BigDecimal avgSalary = employeeRepository.findAverageSalary();
        stats.setAverageSalary(avgSalary != null ? avgSalary : BigDecimal.ZERO);

        BigDecimal totalPayroll = employeeRepository.sumAllSalaries();
        stats.setTotalPayroll(totalPayroll != null ? totalPayroll : BigDecimal.ZERO);

        Map<Long, String> departmentMap = new HashMap<>();
        try {
            List<Department> allDepartments = departmentRepository.findAll();
            for (Department dept : allDepartments) {
                departmentMap.put(dept.getId(), dept.getName());
            }
        } catch (Exception e) {
            log.warn("⚠️ 无法加载部门信息: {}", e.getMessage());
        }

        List<Map<String, Object>> distribution = new ArrayList<>();
        for (Object[] row : deptStats) {
            Map<String, Object> dept = new HashMap<>();

            Long deptId = row[0] != null ? ((Number) row[0]).longValue() : null;
            String deptName = (deptId != null) ? departmentMap.getOrDefault(deptId, "部门" + deptId) : "未知部门";

            dept.put("department", deptName);
            dept.put("departmentId", deptId);
            dept.put("count", row[1]);
            dept.put("avgSalary", row[2]);
            dept.put("minSalary", row[3]);
            dept.put("maxSalary", row[4]);

            distribution.add(dept);
        }
        stats.setDepartmentDistribution(distribution);

        return stats;
    }

    private List<Employee> getFilteredEmployees(ReportRequest request) {
        if (request.getDepartment() != null && !request.getDepartment().isEmpty()) {
            if (request.getMinSalary() != null && request.getMaxSalary() != null) {
                return employeeRepository.findBySalaryRange(
                    request.getMinSalary().doubleValue(),
                    request.getMaxSalary().doubleValue()
                );
            }
            return employeeRepository.findAll();
        }

        if (request.getStartDate() != null && request.getEndDate() != null) {
            return employeeRepository.findByHireDateBetween(request.getStartDate(), request.getEndDate());
        }

        if (request.getMinSalary() != null && request.getMaxSalary() != null) {
            return employeeRepository.findBySalaryRange(request.getMinSalary(), request.getMaxSalary());
        }

        return employeeRepository.findAllOrderByDepartmentAndSalary();
    }

    private Map<String, Object> createBaseParameters(ReportRequest request) {
        Map<String, Object> params = new HashMap<>();
        params.put("REPORT_TITLE", request.getReportName());
        params.put("GENERATED_DATE", new Date());
        params.put("COMPANY_NAME", "Demo Company Inc.");
        params.put("DEPARTMENT_FILTER", request.getDepartment() != null ? request.getDepartment() : "All Departments");
        if (request.getMinSalary() != null && request.getMaxSalary() != null) {
            params.put("SALARY_RANGE", String.format("$%.2f - $%.2f", request.getMinSalary(), request.getMaxSalary()));
        } else {
            params.put("SALARY_RANGE", "All Salaries");
        }
        if (request.getStartDate() != null && request.getEndDate() != null) {
            params.put("DATE_RANGE", String.format("%s to %s", request.getStartDate(), request.getEndDate()));
        } else {
            params.put("DATE_RANGE", "All Dates");
        }
        return params;
    }

    private byte[] generateJasperReport(String reportName, List<?> data, Map<String, Object> params, String format) throws Exception {
        boolean isCompiledTemplate = false;
        InputStream reportStream = getClass().getResourceAsStream("/reports/" + reportName + ".jasper");
        if (reportStream != null) {
            isCompiledTemplate = true;
        } else {
            reportStream = getClass().getResourceAsStream("/reports/" + reportName + ".jrxml");
            if (reportStream == null) {
                throw new RuntimeException("Report template not found: " + reportName);
            }
        }

        JasperReport jasperReport;
        if (isCompiledTemplate) {
            jasperReport = (JasperReport) JRLoader.loadObject(reportStream);
        } else {
            jasperReport = JasperCompileManager.compileReport(reportStream);
        }

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);
        
        return exportToFormat(jasperPrint, format);
    }

    private byte[] exportToFormat(JasperPrint jasperPrint, String format) throws Exception {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        switch (format.toUpperCase()) {
            case "PDF":
                JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);
                break;
            case "HTML":
                HtmlExporter htmlExporter = new HtmlExporter();
                htmlExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                htmlExporter.setExporterOutput(new SimpleHtmlExporterOutput(outputStream));
                htmlExporter.exportReport();
                break;
            case "XLS":
            case "EXCEL":
                JRXlsxExporter xlsExporter = new JRXlsxExporter();
                xlsExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                xlsExporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
                SimpleXlsxReportConfiguration xlsConfig = new SimpleXlsxReportConfiguration();
                xlsConfig.setWhitePageBackground(false);
                xlsConfig.setCollapseRowSpan(false);
                xlsConfig.setIgnoreGraphics(false);
                xlsExporter.setConfiguration(xlsConfig);
                xlsExporter.exportReport();
                break;
            case "CSV":
                JRCsvExporter csvExporter = new JRCsvExporter();
                csvExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                csvExporter.setExporterOutput(new SimpleWriterExporterOutput(outputStream));
                csvExporter.exportReport();
                break;
            default:
                throw new IllegalArgumentException("Unsupported format: " + format);
        }
        return outputStream.toByteArray();
    }

    private JasperPrint createSimplePrint(List<?> data, Map<String, Object> params) throws Exception {
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        
        InputStream templateStream = getClass().getResourceAsStream("/reports/simple_table.jrxml");
        if (templateStream == null) {
            throw new RuntimeException("Simple table template not found");
        }
        
        JasperReport jasperReport = JasperCompileManager.compileReport(templateStream);
        return JasperFillManager.fillReport(jasperReport, params, dataSource);
    }

    private List<Map<String, Object>> convertAttendanceRecordsToMap(List<AttendanceRecord> records) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (AttendanceRecord record : records) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", record.getId());
            map.put("employeeId", record.getEmployeeId());
            map.put("checkInTime", record.getCheckInTime() != null ? record.getCheckInTime().toString() : "N/A");
            map.put("checkOutTime", record.getCheckOutTime() != null ? record.getCheckOutTime().toString() : "N/A");
            map.put("workHours", record.getWorkHours());
            map.put("status", record.getStatus() != null ? record.getStatus() : "N/A");
            map.put("remarks", record.getRemarks() != null ? record.getRemarks() : "");
            dataList.add(map);
        }
        return dataList;
    }

    private List<Map<String, Object>> convertSalaryRecordsToMap(List<SalaryRecord> records) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (SalaryRecord record : records) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", record.getId());
            map.put("employeeId", record.getEmployeeId());
            map.put("payPeriodStart", record.getPayPeriodStart() != null ? record.getPayPeriodStart().toString() : "N/A");
            map.put("payPeriodEnd", record.getPayPeriodEnd() != null ? record.getPayPeriodEnd().toString() : "N/A");
            map.put("baseSalary", record.getBaseSalary());
            map.put("bonus", record.getBonus());
            map.put("overtimePay", record.getOvertimePay());
            map.put("deductions", record.getDeductions());
            map.put("tax", record.getTax());
            map.put("netSalary", record.getNetSalary());
            map.put("payDate", record.getPayDate() != null ? record.getPayDate().toString() : "N/A");
            dataList.add(map);
        }
        return dataList;
    }

    private List<Map<String, Object>> convertDeptStatsToList(List<Object[]> deptStats) {
        List<Map<String, Object>> list = new ArrayList<>();

        Map<Long, String> departmentMap = new HashMap<>();
        try {
            List<Department> allDepartments = departmentRepository.findAll();
            for (Department dept : allDepartments) {
                departmentMap.put(dept.getId(), dept.getName());
            }
        } catch (Exception e) {
            log.warn("⚠️ 无法加载部门信息: {}", e.getMessage());
        }

        for (Object[] row : deptStats) {
            Map<String, Object> item = new HashMap<>();

            Long deptId = row[0] != null ? ((Number) row[0]).longValue() : null;
            String deptName = (deptId != null) ? departmentMap.getOrDefault(deptId, "Unknown") : "Unknown";

            item.put("department", deptName);
            item.put("employeeCount", row[1] != null ? ((Number) row[1]).intValue() : 0);
            item.put("averageSalary", row[2] != null ? row[2].toString() : "0.00");
            item.put("minimumSalary", row[3] != null ? row[3].toString() : "0.00");
            item.put("maximumSalary", row[4] != null ? row[4].toString() : "0.00");
            list.add(item);
        }
        return list;
    }
}