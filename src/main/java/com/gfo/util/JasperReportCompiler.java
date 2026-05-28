package com.gfo.util;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperReport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.InputStream;

@Slf4j
@Component
public class JasperReportCompiler {

    @PostConstruct
    public void compileAllReports() {
        log.info("🚀 [JasperReports Compiler] Starting pre-compilation of all report templates...");
        
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:reports/*.jrxml");
            
            log.info("   Found {} JRXML template(s) to compile", resources.length);
            
            int successCount = 0;
            int failCount = 0;
            
            for (Resource resource : resources) {
                String filename = resource.getFilename();
                if (filename == null || !filename.endsWith(".jrxml")) {
                    continue;
                }
                
                String reportName = filename.replace(".jrxml", "");
                log.info("📝 Compiling: {}", filename);
                
                try (InputStream inputStream = resource.getInputStream()) {
                    JasperReport jasperReport = JasperCompileManager.compileReport(inputStream);
                    
                    File outputDir = new File("target/classes/reports");
                    outputDir.mkdirs();
                    
                    File outputFile = new File(outputDir, reportName + ".jasper");
                    net.sf.jasperreports.engine.util.JRSaver.saveObject(jasperReport, outputFile);
                    
                    log.info("✅ Compilation successful: {} -> {}.jasper ({} bytes)", 
                        filename, reportName, outputFile.length());
                    successCount++;
                    
                } catch (Exception e) {
                    log.error("❌ Compilation failed: {} - Error: {}", filename, e.getMessage());
                    log.error("   Stack trace:", e);
                    failCount++;
                }
            }
            
            log.info("🎉 [JasperReports Compiler] Compilation complete! Success: {}, Failed: {}", successCount, failCount);
            
        } catch (Exception e) {
            log.error("💥 [JasperReports Compiler] Error during pre-compilation: {}", e.getMessage(), e);
        }
    }
}
