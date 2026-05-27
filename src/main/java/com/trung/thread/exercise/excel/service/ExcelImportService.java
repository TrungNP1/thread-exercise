package com.trung.thread.exercise.excel.service;

import com.trung.thread.exercise.excel.entity.Employee;
import com.trung.thread.exercise.excel.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExcelImportService {

    private final EmployeeRepository employeeRepository;

    public Map<String, Object> importEmployees(MultipartFile file, int batchSize, int threadPoolSize)
            throws IOException, InterruptedException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File excel is empty");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("batchSize must be > 0");
        }
        if (threadPoolSize <= 0) {
            throw new IllegalArgumentException("threads must be > 0");
        }

        long startedAt = System.currentTimeMillis();
        List<Employee> employees = parseExcel(file.getInputStream());
        int totalRows = employees.size();
        if (totalRows == 0) {
            return Map.of(
                    "message", "No data rows found",
                    "totalRows", 0,
                    "savedRows", 0,
                    "failedRows", 0
            );
        }

        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        List<List<Employee>> batches = splitBatches(employees, batchSize);
        CountDownLatch latch = new CountDownLatch(batches.size());
        AtomicInteger savedRows = new AtomicInteger(0);
        AtomicInteger failedRows = new AtomicInteger(0);

        for (int i = 0; i < batches.size(); i++) {
            List<Employee> batch = batches.get(i);
            int batchNo = i + 1;
            executor.submit(() -> {
                try {
                    employeeRepository.saveAll(batch);
                    savedRows.addAndGet(batch.size());
                    log.info("[{}] Batch {}/{} saved {} rows",
                            Thread.currentThread().getName(), batchNo, batches.size(), batch.size());
                } catch (Exception ex) {
                    failedRows.addAndGet(batch.size());
                    log.error("[{}] Batch {}/{} failed: {}",
                            Thread.currentThread().getName(), batchNo, batches.size(), ex.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.MINUTES);

        long durationMs = System.currentTimeMillis() - startedAt;
        return Map.of(
                "message", "Import completed",
                "totalRows", totalRows,
                "savedRows", savedRows.get(),
                "failedRows", failedRows.get(),
                "batchSize", batchSize,
                "threads", threadPoolSize,
                "durationMs", durationMs
        );
    }

    private List<Employee> parseExcel(InputStream inputStream) throws IOException {
        List<Employee> employees = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    continue;
                }
                Employee employee = new Employee();
                employee.setCode(getCellString(row.getCell(0)));
                employee.setFullName(getCellString(row.getCell(1)));
                employee.setEmail(getCellString(row.getCell(2)));
                employees.add(employee);
            }
        }
        return employees;
    }

    private List<List<Employee>> splitBatches(List<Employee> employees, int batchSize) {
        List<List<Employee>> batches = new ArrayList<>();
        for (int i = 0; i < employees.size(); i += batchSize) {
            int end = Math.min(i + batchSize, employees.size());
            batches.add(employees.subList(i, end));
        }
        return batches;
    }

    private String getCellString(Cell cell) {
        if (cell == null) {
            return null;
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> null;
        };
    }

}
