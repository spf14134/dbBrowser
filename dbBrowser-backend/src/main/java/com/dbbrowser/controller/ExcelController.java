package com.dbbrowser.controller;



import com.dbbrowser.dto.response.QueryResultResponse;
import com.dbbrowser.dto.response.ApiResponse;
import com.dbbrowser.exception.DatabaseException;
import com.dbbrowser.service.ExcelService;
import javax.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/excel")
public class ExcelController {

    private final ExcelService excelService;

    public ExcelController(ExcelService excelService) {
        this.excelService = excelService;
    }

    @PostMapping("/import")
    public ApiResponse<QueryResultResponse> importExcel(@RequestParam("file") MultipartFile file) {
        try {
            byte[] data = file.getBytes();
            QueryResultResponse result = excelService.importFromExcel(data);
            return ApiResponse.success("Import preview loaded", result);
        } catch (IOException e) {
            throw new DatabaseException("File read failed: " + e.getMessage());
        }
    }

    @GetMapping("/export")
    public void exportExcel(@RequestParam String connectionName,
                            @RequestParam String sql,
                            HttpServletResponse response) throws IOException {
        byte[] excelData = excelService.exportToExcel(connectionName, sql);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=query_result.xlsx");
        response.getOutputStream().write(excelData);
        response.getOutputStream().flush();
    }
}
