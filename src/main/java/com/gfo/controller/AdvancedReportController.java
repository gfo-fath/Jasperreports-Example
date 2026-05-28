package com.gfo.controller;

import com.gfo.dto.DashboardStatsDTO;
import com.gfo.dto.ReportRequest;
import com.gfo.service.AdvancedReportService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/reports/advanced")
@CrossOrigin(origins = "*")
public class AdvancedReportController {

    @Autowired
    private AdvancedReportService advancedReportService;

    @PostMapping("/salary")
    public ResponseEntity<?> generateSalaryReport(@Valid @RequestBody ReportRequest request) {
        try {
            log.info("📊 [高级报表] 开始生成薪资报表: 类型={}, 名称={}", request.getReportType(), request.getReportName());
            byte[] reportData = advancedReportService.generateSalaryReport(request);
            log.info("✅ [高级报表] 薪资报表生成成功: 文件大小={} bytes", reportData.length);
            return createFileResponse(reportData, request.getReportName() + "_salary", request.getReportType());
        } catch (Exception e) {
            log.error("❌ [高级报表] 薪资报表生成失败: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
            return createErrorResponse(e, "薪资报表", request);
        }
    }

    @PostMapping("/attendance")
    public ResponseEntity<?> generateAttendanceReport(@Valid @RequestBody ReportRequest request) {
        try {
            log.info("📊 [高级报表] 开始生成考勤报表: 类型={}, 名称={}", request.getReportType(), request.getReportName());
            byte[] reportData = advancedReportService.generateAttendanceReport(request);
            log.info("✅ [高级报表] 考勤报表生成成功: 文件大小={} bytes", reportData.length);
            return createFileResponse(reportData, request.getReportName() + "_attendance", request.getReportType());
        } catch (Exception e) {
            log.error("❌ [高级报表] 考勤报表生成失败: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
            return createErrorResponse(e, "考勤报表", request);
        }
    }

    @PostMapping("/department-stats")
    public ResponseEntity<?> generateDepartmentStatsReport(@Valid @RequestBody ReportRequest request) {
        try {
            log.info("📊 [高级报表] 开始生成部门统计报表: 类型={}, 名称={}", request.getReportType(), request.getReportName());
            byte[] reportData = advancedReportService.generateDepartmentStatsReport(request);
            log.info("✅ [高级报表] 部门统计报表生成成功: 文件大小={} bytes", reportData.length);
            return createFileResponse(reportData, request.getReportName() + "_dept_stats", request.getReportType());
        } catch (Exception e) {
            log.error("❌ [高级报表] 部门统计报表生成失败: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
            return createErrorResponse(e, "部门统计报表", request);
        }
    }

    @PostMapping("/employee-summary")
    public ResponseEntity<?> generateEmployeeSummaryReport(@Valid @RequestBody ReportRequest request) {
        try {
            log.info("📊 [高级报表] 开始生成员工汇总报表: 类型={}, 名称={}", request.getReportType(), request.getReportName());
            byte[] reportData = advancedReportService.generateEmployeeSummaryReport(request);
            log.info("✅ [高级报表] 员工汇总报表生成成功: 文件大小={} bytes", reportData.length);
            return createFileResponse(reportData, request.getReportName() + "_employee_summary", request.getReportType());
        } catch (Exception e) {
            log.error("❌ [高级报表] 员工汇总报表生成失败: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
            return createErrorResponse(e, "员工汇总报表", request);
        }
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<?> getDashboardStats() {
        try {
            log.info("📊 [仪表板] 获取统计数据");
            DashboardStatsDTO stats = advancedReportService.getDashboardStats();
            log.info("✅ [仪表板] 统计数据获取成功: 员工数={}, 部门数={}", stats.getTotalEmployees(), stats.getTotalDepartments());
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("❌ [仪表板] 统计数据获取失败: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取仪表板数据失败");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("exceptionType", e.getClass().getSimpleName());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    private ResponseEntity<Resource> createFileResponse(byte[] data, String baseFilename, String reportType) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String originalFilename = String.format("%s_%s.%s", baseFilename.replaceAll("\\s+", "_"), timestamp, getFileExtension(reportType));

        String asciiFilename = "report_" + timestamp + "." + getFileExtension(reportType);
        String encodedFilename = URLEncoder.encode(originalFilename, StandardCharsets.UTF_8)
                .replace("+", "%20");

        ByteArrayResource resource = new ByteArrayResource(data);

        return ResponseEntity.ok()
                .contentType(getMediaType(reportType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        String.format("attachment; filename=\"%s\"; filename*=UTF-8''%s",
                                asciiFilename,
                                encodedFilename))
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(data.length))
                .body(resource);
    }
    
    private ResponseEntity<?> createErrorResponse(Exception e, String reportTypeName, ReportRequest request) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", reportTypeName + "生成失败");
        errorResponse.put("message", e.getMessage());
        errorResponse.put("exceptionType", e.getClass().getSimpleName());
        errorResponse.put("reportType", request.getReportType());
        errorResponse.put("reportName", request.getReportName());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    private MediaType getMediaType(String reportType) {
        switch (reportType.toUpperCase()) {
            case "PDF":
                return MediaType.APPLICATION_PDF;
            case "HTML":
                return MediaType.TEXT_HTML;
            case "XLS":
            case "EXCEL":
                return MediaType.APPLICATION_OCTET_STREAM;
            case "CSV":
                return MediaType.TEXT_PLAIN;
            default:
                return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    private String getFileExtension(String reportType) {
        switch (reportType.toUpperCase()) {
            case "PDF": return "pdf";
            case "HTML": return "html";
            case "XLS":
            case "EXCEL": return "xlsx";
            case "CSV": return "csv";
            default: return "dat";
        }
    }
}