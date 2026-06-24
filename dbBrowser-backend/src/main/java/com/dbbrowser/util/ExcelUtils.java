package com.dbbrowser.util;



import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public class ExcelUtils {

    public static String generateTempFileName(String originalFilename) {
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + ext;
    }

    public static boolean isExcelFile(MultipartFile file) {
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();
        return (contentType != null && (
                contentType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") ||
                contentType.equals("application/vnd.ms-excel")))
                || (filename != null && (filename.endsWith(".xlsx") || filename.endsWith(".xls")));
    }
}
