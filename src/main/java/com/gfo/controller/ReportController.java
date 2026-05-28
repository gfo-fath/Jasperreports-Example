package com.gfo.controller;

import com.gfo.dto.ReportRequest;
import com.gfo.service.ReportService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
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
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @PostMapping("/generate")
    public ResponseEntity<?> generateReport(@Valid @RequestBody ReportRequest request) {
        try {
            log.info("📊 开始生成报表: 类型={}, 名称={}", request.getReportType(), request.getReportName());
            
            byte[] reportData = reportService.generateReport(request);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String originalFilename = String.format("%s_%s.%s",
                request.getReportName().replaceAll("\\s+", "_"), timestamp, getFileExtension(request.getReportType()));

            String asciiFilename = "report_" + timestamp + "." + getFileExtension(request.getReportType());
            String encodedFilename = URLEncoder.encode(originalFilename, StandardCharsets.UTF_8)
                    .replace("+", "%20");

            ByteArrayResource resource = new ByteArrayResource(reportData);

            log.info("✅ 报表生成成功: 文件大小={} bytes, 文件名={}", reportData.length, originalFilename);

            return ResponseEntity.ok()
                    .contentType(getMediaType(request.getReportType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            String.format("attachment; filename=\"%s\"; filename*=UTF-8''%s",
                                    asciiFilename,
                                    encodedFilename))
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(reportData.length))
                    .body(resource);

        } catch (Exception e) {
            log.error("❌ 生成报表失败: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "报表生成失败");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("exceptionType", e.getClass().getSimpleName());
            errorResponse.put("reportType", request.getReportType());
            errorResponse.put("reportName", request.getReportName());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/preview")
    public ResponseEntity<String> previewReport(@Valid @RequestBody ReportRequest request) {
        try {
            // For HTML preview, return the HTML content directly
            if ("HTML".equalsIgnoreCase(request.getReportType())) {
                byte[] reportData = reportService.generateReport(request);
                String htmlContent = new String(reportData);
                return ResponseEntity.ok(htmlContent);
            } else {
                return ResponseEntity.badRequest().body("Preview only available for HTML format");
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error generating preview: " + e.getMessage());
        }
    }

    @GetMapping("/formats")
    public ResponseEntity<String[]> getSupportedFormats() {
        return ResponseEntity.ok(new String[]{"PDF", "HTML", "XLS", "CSV"});
    }

    private MediaType getMediaType(String reportType) {
        switch (reportType.toUpperCase()) {
            case "PDF":
                return MediaType.APPLICATION_PDF;
            case "HTML":
                return MediaType.TEXT_HTML;
            case "XLS":
            case "EXCEL":
                return MediaType.APPLICATION_OCTET_STREAM; // Excel files
            case "CSV":
                return MediaType.TEXT_PLAIN;
            default:
                return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    private String getFileExtension(String reportType) {
        switch (reportType.toUpperCase()) {
            case "PDF":
                return "pdf";
            case "HTML":
                return "html";
            case "XLS":
            case "EXCEL":
                return "xls";
            case "CSV":
                return "csv";
            default:
                return "dat";
        }
    }
}