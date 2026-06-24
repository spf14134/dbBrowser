package com.dbbrowser.util;



public class SqlUtils {

    public static boolean isSelectQuery(String sql) {
        String trimmed = sql.trim().toUpperCase();
        return trimmed.startsWith("SELECT") || trimmed.startsWith("SHOW") ||
               trimmed.startsWith("DESC") || trimmed.startsWith("DESCRIBE") ||
               trimmed.startsWith("EXPLAIN");
    }

    public static boolean isDmlQuery(String sql) {
        String trimmed = sql.trim().toUpperCase();
        return trimmed.startsWith("INSERT") || trimmed.startsWith("UPDATE") ||
               trimmed.startsWith("DELETE") || trimmed.startsWith("MERGE");
    }

    public static boolean isDDLQuery(String sql) {
        String trimmed = sql.trim().toUpperCase();
        return trimmed.startsWith("CREATE") || trimmed.startsWith("DROP") ||
               trimmed.startsWith("ALTER") || trimmed.startsWith("TRUNCATE");
    }
}
