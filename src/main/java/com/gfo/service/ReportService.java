package com.gfo.service;

import com.gfo.dto.ReportRequest;
import com.gfo.model.Department;
import com.gfo.model.Employee;
import com.gfo.repository.DepartmentRepository;
import com.gfo.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.export.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ReportService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    public byte[] generateReport(ReportRequest request) throws Exception {
        log.info("📊 [报表服务] 开始生成报表: 类型={}, 名称={}", request.getReportType(), request.getReportName());

        List<Employee> employees = getFilteredEmployees(request);
        log.info("   筛选到 {} 条员工记录", employees.size());

        JasperReport jasperReport;
        
        try {
            log.info("🔄 尝试加载/编译 JRXML 模板...");
            
            java.net.URL reportUrl = getClass().getResource("/reports/employee_report.jasper");
            if (reportUrl != null) {
                log.info("✅ 找到预编译模板: employee_report.jasper");
                try (InputStream is = reportUrl.openStream()) {
                    jasperReport = (JasperReport) JRLoader.loadObject(is);
                }
            } else {
                log.info("⚠️ 未找到 .jasper 文件，尝试编译 .jrxml...");
                reportUrl = getClass().getResource("/reports/employee_report.jrxml");
                if (reportUrl == null) {
                    throw new RuntimeException("Report template not found");
                }
                
                String reportPath = reportUrl.getPath();
                log.info("   编译文件路径: {}", reportPath);
                
                jasperReport = JasperCompileManager.compileReport(reportPath);
                log.info("✅ JRXML 编译成功");
            }
            
        } catch (Exception e) {
            log.error("❌ 加载报表模板失败: {} - {}", e.getClass().getSimpleName(), e.getMessage());
            log.error("   详细错误:", e);
            throw new RuntimeException("Failed to load report template: " + e.getMessage(), e);
        }

        // Create parameters
        Map<String, Object> parameters = createParameters(request);

        // Convert Employee list to Map list for JasperReports compatibility
        List<Map<String, Object>> reportData = convertEmployeesToMap(employees);
        log.info("   转换了 {} 条记录为报表数据格式", reportData.size());

        // Create data source
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(reportData);

        // Fill the report
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

        // Export based on requested format
        return exportReport(jasperPrint, request.getReportType());
    }

    private List<Employee> getFilteredEmployees(ReportRequest request) {
        if (request.getDepartment() != null && !request.getDepartment().isEmpty()) {
            if (request.getMinSalary() != null && request.getMaxSalary() != null) {
                return employeeRepository.findBySalaryRange(
                        request.getMinSalary(),
                        request.getMaxSalary()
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

    private Map<String, Object> createParameters(ReportRequest request) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("REPORT_TITLE", request.getReportName());
        parameters.put("GENERATED_DATE", new java.util.Date());
        parameters.put("COMPANY_NAME", "Demo Company Inc.");
        parameters.put("DEPARTMENT_FILTER", request.getDepartment() != null ? request.getDepartment() : "All Departments");
        parameters.put("SALARY_RANGE", createSalaryRangeText(request));
        parameters.put("DATE_RANGE", createDateRangeText(request));
        return parameters;
    }

    private String createSalaryRangeText(ReportRequest request) {
        if (request.getMinSalary() != null && request.getMaxSalary() != null) {
            return String.format("$%.2f - $%.2f", request.getMinSalary(), request.getMaxSalary());
        }
        return "All Salaries";
    }

    private String createDateRangeText(ReportRequest request) {
        if (request.getStartDate() != null && request.getEndDate() != null) {
            return String.format("%s to %s", request.getStartDate(), request.getEndDate());
        }
        return "All Dates";
    }

    private List<Map<String, Object>> convertEmployeesToMap(List<Employee> employees) {
        List<Map<String, Object>> dataList = new java.util.ArrayList<>();

        Map<Long, String> departmentMap = new HashMap<>();
        try {
            List<Department> allDepartments = departmentRepository.findAll();
            for (Department dept : allDepartments) {
                departmentMap.put(dept.getId(), dept.getName());
            }
            log.info("   加载了 {} 个部门信息到缓存", departmentMap.size());
        } catch (Exception e) {
            log.warn("⚠️ 无法加载部门信息，将使用部门ID: {}", e.getMessage());
        }

        for (Employee emp : employees) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", emp.getId() != null ? emp.getId().toString() : "N/A");
            map.put("name", emp.getName());
            map.put("email", emp.getEmail());

            String departmentName = "N/A";
            if (emp.getDepartmentId() != null) {
                departmentName = departmentMap.getOrDefault(emp.getDepartmentId(), emp.getDepartmentId().toString());
            }
            map.put("department", departmentName);

            map.put("salary", emp.getSalary() != null ? emp.getSalary().toString() : "0.00");
            map.put("hireDate", emp.getHireDate() != null ? emp.getHireDate().toString() : "N/A");
            map.put("address", emp.getAddress() != null ? emp.getAddress() : "N/A");
            map.put("position", emp.getPosition() != null ? emp.getPosition() : "N/A");
            dataList.add(map);
        }

        return dataList;
    }

    private byte[] exportReport(JasperPrint jasperPrint, String reportType) throws Exception {
        log.info("📤 [导出服务] 开始导出报表: 格式={}, 页数={}", reportType, jasperPrint.getPages().size());
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            switch (reportType.toUpperCase()) {
                case "PDF":
                    log.info("   导出为 PDF 格式...");
                    JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);
                    log.info("   ✅ PDF 导出成功");
                    break;

                case "HTML":
                    log.info("   导出为 HTML 格式...");
                    HtmlExporter htmlExporter = new HtmlExporter();
                    htmlExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    htmlExporter.setExporterOutput(new SimpleHtmlExporterOutput(outputStream));
                    htmlExporter.exportReport();
                    log.info("   ✅ HTML 导出成功");
                    break;

                case "XLS":
                case "EXCEL":
                    log.info("   导出为 Excel 格式...");
                    JRXlsxExporter xlsExporter = new JRXlsxExporter();
                    xlsExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    xlsExporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));

                    SimpleXlsxReportConfiguration xlsConfig = new SimpleXlsxReportConfiguration();
                    xlsConfig.setWhitePageBackground(false);
                    xlsConfig.setCollapseRowSpan(false);
                    xlsConfig.setIgnoreGraphics(false);
                    xlsExporter.setConfiguration(xlsConfig);
                    xlsExporter.exportReport();
                    log.info("   ✅ Excel 导出成功");
                    break;

                case "CSV":
                    log.info("   导出为 CSV 格式...");
                    JRCsvExporter csvExporter = new JRCsvExporter();
                    csvExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    csvExporter.setExporterOutput(new SimpleWriterExporterOutput(outputStream));
                    csvExporter.exportReport();
                    log.info("   ✅ CSV 导出成功");
                    break;

                default:
                    log.error("❌ 不支持的报表格式: {}", reportType);
                    throw new IllegalArgumentException("Unsupported report type: " + reportType);
            }
            
            byte[] result = outputStream.toByteArray();
            log.info("✅ [导出服务] 报表导出完成: 大小={} bytes", result.length);
            return result;
            
        } catch (Exception e) {
            log.error("❌ [导出服务] 导出{}格式失败: {} - {}", reportType, e.getClass().getSimpleName(), e.getMessage(), e);
            throw new RuntimeException("Failed to export report as " + reportType + ": " + e.getMessage(), e);
        }
    }

}