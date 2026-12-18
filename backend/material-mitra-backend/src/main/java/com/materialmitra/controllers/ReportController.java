package com.materialmitra.controllers;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.dto.ReportResponse;
import com.materialmitra.service.ReportService;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/circularity")
    public ReportResponse circularity(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String category) {

        return reportService.build(from, to, category);
    }

    @GetMapping("/circularity.csv")
    public ResponseEntity<String> circularityCsv(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String category) {

        return csvResponse(reportService.reportCsv(from, to, category),
                "circularity-report.csv");
    }

    @GetMapping("/exchanges.csv")
    public ResponseEntity<String> exchangesCsv(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String category) {

        return csvResponse(reportService.exchangesCsv(from, to, category),
                "exchange-records.csv");
    }

    private ResponseEntity<String> csvResponse(String csv, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .contentType(new MediaType("text", "csv",
                        java.nio.charset.StandardCharsets.UTF_8))
                .body(csv);
    }
}
