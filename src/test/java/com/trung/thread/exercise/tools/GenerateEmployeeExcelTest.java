package com.trung.thread.exercise.tools;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

class GenerateEmployeeExcelTest {

    @Test
    void generate() throws IOException {
        Path outDir = Path.of("test-data");
        Files.createDirectories(outDir);
        Path file = outDir.resolve("employees-random-1000.xlsx");

        String[] firstNames = {"An", "Binh", "Cuong", "Dung", "Giang", "Hanh", "Khanh", "Linh", "Minh", "Nam", "Phuong", "Quang", "Trang", "Vy"};
        String[] lastNames = {"Nguyen", "Tran", "Le", "Pham", "Hoang", "Phan", "Vu", "Vo", "Dang", "Bui"};

        Random random = new Random();
        try (var workbook = new XSSFWorkbook()) {
            var sheet = workbook.createSheet("employees");
            var header = sheet.createRow(0);
            header.createCell(0).setCellValue("code");
            header.createCell(1).setCellValue("fullName");
            header.createCell(2).setCellValue("email");

            for (int i = 1; i <= 1000; i++) {
                String first = firstNames[random.nextInt(firstNames.length)];
                String last = lastNames[random.nextInt(lastNames.length)];
                String fullName = last + " " + first;
                String code = String.format("EMP%05d", i);
                String email = (last + "." + first + i + "@example.com").toLowerCase();

                var row = sheet.createRow(i);
                row.createCell(0).setCellValue(code);
                row.createCell(1).setCellValue(fullName);
                row.createCell(2).setCellValue(email);
            }

            try (OutputStream os = Files.newOutputStream(file)) {
                workbook.write(os);
            }
        }

        System.out.println("Generated: " + file.toAbsolutePath());
    }
}
