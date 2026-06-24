package com.dbbrowser.service;



import com.dbbrowser.dto.response.QueryResultResponse;
import com.dbbrowser.exception.DatabaseException;
import com.dbbrowser.exception.QueryExecutionException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.*;
import java.util.*;

@Service
public class ExcelService {

    private final QueryService queryService;

    public ExcelService(QueryService queryService) {
        this.queryService = queryService;
    }

    public byte[] exportToExcel(String connectionName, String sql) {
        QueryResultResponse result = queryService.executeQuery(connectionName, sql);

        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Query Result");
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < result.getColumns().size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(result.getColumns().get(i));
                cell.setCellStyle(headerStyle);
            }

            for (int r = 0; r < result.getRows().size(); r++) {
                Row row = sheet.createRow(r + 1);
                Map<String, Object> dataRow = result.getRows().get(r);
                for (int c = 0; c < result.getColumns().size(); c++) {
                    Cell cell = row.createCell(c);
                    Object value = dataRow.get(result.getColumns().get(c));
                    setCellValue(cell, value);
                    cell.setCellStyle(dataStyle);
                }
            }

            for (int i = 0; i < result.getColumns().size(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();

        } catch (IOException e) {
            throw new DatabaseException("Failed to export Excel: " + e.getMessage(), e);
        }
    }

    public QueryResultResponse importFromExcel(byte[] excelData) {
        try (Workbook workbook = WorkbookFactory.create(new java.io.ByteArrayInputStream(excelData))) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new DatabaseException("Excel file is empty or has no headers");
            }

            int colCount = headerRow.getLastCellNum();
            List<String> columns = new ArrayList<>();
            for (int i = 0; i < colCount; i++) {
                Cell cell = headerRow.getCell(i);
                columns.add(cell != null ? cell.toString() : "COL_" + i);
            }

            List<Map<String, Object>> rows = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                Map<String, Object> dataRow = new LinkedHashMap<>();
                for (int c = 0; c < colCount; c++) {
                    Cell cell = row.getCell(c);
                    dataRow.put(columns.get(c), getCellValue(cell));
                }
                rows.add(dataRow);
            }

            return new QueryResultResponse(columns, rows, rows.size(), 0L);

        } catch (IOException e) {
            throw new DatabaseException("Failed to import Excel: " + e.getMessage(), e);
        }
    }

    private Object getCellValue(Cell cell) {
        if (cell == null) return null;
        CellType type = cell.getCellType();
        if (type == CellType.STRING) {
            return cell.getStringCellValue();
        } else if (type == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                return cell.getDateCellValue();
            }
            return cell.getNumericCellValue();
        } else if (type == CellType.BOOLEAN) {
            return cell.getBooleanCellValue();
        } else if (type == CellType.FORMULA) {
            return cell.getCachedFormulaResultType() == CellType.NUMERIC
                    ? cell.getNumericCellValue() : cell.getStringCellValue();
        }
        return null;
    }

    private void setCellValue(Cell cell, Object value) {
        if (value == null) {
            cell.setBlank();
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof java.util.Date) {
            cell.setCellValue((java.util.Date) value);
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else {
            cell.setCellValue(value.toString());
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
}
