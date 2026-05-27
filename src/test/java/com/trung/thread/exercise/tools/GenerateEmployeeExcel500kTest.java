package com.trung.thread.exercise.tools;

import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

class GenerateEmployeeExcel500kTest {

    @Test
    void generate500k() throws IOException {
        Path outDir = Path.of("test-data");
        Files.createDirectories(outDir);
        Path file = outDir.resolve("employees-random-500000.xlsx");

        String[] firstNames = {"An", "Binh", "Cuong", "Dung", "Giang", "Hanh", "Khanh", "Linh", "Minh", "Nam", "Phuong", "Quang", "Trang", "Vy"};
        String[] lastNames = {"Nguyen", "Tran", "Le", "Pham", "Hoang", "Phan", "Vu", "Vo", "Dang", "Bui"};

        Random random = new Random();
        // Window size 500 d? gi?m RAM khi t?o file l?n
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(500)) {
            workbook.setCompressTempFiles(true);
            var sheet = workbook.createSheet("employees");
            var header = sheet.createRow(0);
            header.createCell(0).setCellValue("code");
            header.createCell(1).setCellValue("fullName");
            header.createCell(2).setCellValue("email");

            for (int i = 1; i <= 500_000; i++) {
                String first = firstNames[random.nextInt(firstNames.length)];
                String last = lastNames[random.nextInt(lastNames.length)];
                String fullName = last + " " + first;
                String code = String.format("EMP%06d", i);
                String email = (last + "." + first + i + "@example.com").toLowerCase();

                var row = sheet.createRow(i);
                row.createCell(0).setCellValue(code);
                row.createCell(1).setCellValue(fullName);
                row.createCell(2).setCellValue(email);

                if (i % 100_000 == 0) {
                    System.out.println("Generated rows: " + i);
                }
            }

            try (OutputStream os = Files.newOutputStream(file)) {
                workbook.write(os);
            }

            workbook.dispose();
        }

        System.out.println("Generated: " + file.toAbsolutePath());
    }
}
