package com.capstone.web.utils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Apache POI helper: read test data from Excel, write result tables to Excel. */
public final class ExcelUtil {

    private ExcelUtil() { }

    /** Reads a sheet from the classpath. Row 1 = column names, every other row = one data record. */
    public static List<Map<String, String>> readSheet(String classpathLocation, String sheetName) {
        try (InputStream in = ExcelUtil.class.getClassLoader().getResourceAsStream(classpathLocation)) {
            if (in == null) {
                throw new IllegalStateException("Excel file not found on classpath: " + classpathLocation);
            }
            try (Workbook workbook = new XSSFWorkbook(in)) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    throw new IllegalStateException("Sheet not found: " + sheetName);
                }
                DataFormatter formatter = new DataFormatter();
                Row header = sheet.getRow(0);
                List<String> keys = new ArrayList<>();
                for (Cell cell : header) {
                    keys.add(formatter.formatCellValue(cell).trim());
                }
                List<Map<String, String>> rows = new ArrayList<>();
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) {
                        continue;
                    }
                    Map<String, String> record = new LinkedHashMap<>();
                    boolean hasData = false;
                    for (int c = 0; c < keys.size(); c++) {
                        String value = formatter.formatCellValue(row.getCell(c)).trim();
                        hasData |= !value.isEmpty();
                        record.put(keys.get(c), value);
                    }
                    if (hasData) {
                        rows.add(record);
                    }
                }
                return rows;
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Writes several sheets to one .xlsx file. The first String[] of every sheet is the header row. */
    public static void write(Path file, Map<String, List<String[]>> sheets) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Font bold = workbook.createFont();
            bold.setBold(true);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(bold);

            for (Map.Entry<String, List<String[]>> entry : sheets.entrySet()) {
                Sheet sheet = workbook.createSheet(entry.getKey());
                int rowIndex = 0;
                int columns = 0;
                for (String[] values : entry.getValue()) {
                    Row row = sheet.createRow(rowIndex);
                    columns = Math.max(columns, values.length);
                    for (int c = 0; c < values.length; c++) {
                        Cell cell = row.createCell(c);
                        cell.setCellValue(values[c]);
                        if (rowIndex == 0) {
                            cell.setCellStyle(headerStyle);
                        }
                    }
                    rowIndex++;
                }
                for (int c = 0; c < columns; c++) {
                    sheet.autoSizeColumn(c);
                }
            }
            Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(file)) {
                workbook.write(out);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
