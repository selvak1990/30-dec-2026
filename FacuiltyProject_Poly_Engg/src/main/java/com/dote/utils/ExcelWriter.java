package com.dote.utils;


import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.dote.model.Faculty;

public class ExcelWriter {
    private static final String[] HEADERS =
        {"Faculty Id", "Name", "Department", "Profile Completion %", "Status", "Status Type"};

    public static Path write(List<Faculty> data, String outputDir, String fileName) throws Exception {
        Path dir = Paths.get(outputDir);
        Files.createDirectories(dir);
        Path file = dir.resolve(fileName);

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Faculty Report");
            CellStyle bold = wb.createCellStyle();
            Font f = wb.createFont(); f.setBold(true); bold.setFont(f);

            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(HEADERS[i]);
                c.setCellStyle(bold);
            }
            int r = 1;
            for (Faculty fac : data) {
                Row row = sheet.createRow(r++);
                String[] v = fac.toRow();
                for (int i = 0; i < v.length; i++) row.createCell(i).setCellValue(v[i]);
            }
            for (int i = 0; i < HEADERS.length; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream out = new FileOutputStream(file.toFile())) { wb.write(out); }
        }
        return file;
    }
}