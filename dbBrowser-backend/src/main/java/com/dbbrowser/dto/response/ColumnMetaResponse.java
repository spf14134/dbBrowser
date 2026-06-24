package com.dbbrowser.dto.response;

public class ColumnMetaResponse {
    private String columnName;
    private String dataType;
    private String typeName;
    private Integer columnSize;
    private Integer decimalDigits;
    private String isNullable;
    private String isAutoIncrement;
    private String defaultValue;
    private String columnDef;
    private Integer ordinalPosition;

    public ColumnMetaResponse() {}
    public ColumnMetaResponse(String columnName, String dataType, String typeName, Integer columnSize,
                              Integer decimalDigits, String isNullable, String isAutoIncrement,
                              String defaultValue, String columnDef, Integer ordinalPosition) {
        this.columnName = columnName;
        this.dataType = dataType;
        this.typeName = typeName;
        this.columnSize = columnSize;
        this.decimalDigits = decimalDigits;
        this.isNullable = isNullable;
        this.isAutoIncrement = isAutoIncrement;
        this.defaultValue = defaultValue;
        this.columnDef = columnDef;
        this.ordinalPosition = ordinalPosition;
    }

    public String getColumnName() { return columnName; }
    public void setColumnName(String columnName) { this.columnName = columnName; }
    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public Integer getColumnSize() { return columnSize; }
    public void setColumnSize(Integer columnSize) { this.columnSize = columnSize; }
    public Integer getDecimalDigits() { return decimalDigits; }
    public void setDecimalDigits(Integer decimalDigits) { this.decimalDigits = decimalDigits; }
    public String getIsNullable() { return isNullable; }
    public void setIsNullable(String isNullable) { this.isNullable = isNullable; }
    public String getIsAutoIncrement() { return isAutoIncrement; }
    public void setIsAutoIncrement(String isAutoIncrement) { this.isAutoIncrement = isAutoIncrement; }
    public String getDefaultValue() { return defaultValue; }
    public void setDefaultValue(String defaultValue) { this.defaultValue = defaultValue; }
    public String getColumnDef() { return columnDef; }
    public void setColumnDef(String columnDef) { this.columnDef = columnDef; }
    public Integer getOrdinalPosition() { return ordinalPosition; }
    public void setOrdinalPosition(Integer ordinalPosition) { this.ordinalPosition = ordinalPosition; }
}
