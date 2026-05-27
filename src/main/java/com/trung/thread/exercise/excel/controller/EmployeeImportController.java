package com.trung.thread.exercise.excel.controller;

import com.trung.thread.exercise.excel.service.ExcelImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeImportController {

    private final ExcelImportService excelImportService;

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> importEmployees(@RequestParam("file") MultipartFile file,
                                               @RequestParam(defaultValue = "1000") int batchSize,
                                               @RequestParam(defaultValue = "8") int threads)
            throws IOException, InterruptedException {
        return excelImportService.importEmployees(file, batchSize, threads);
    }
}
