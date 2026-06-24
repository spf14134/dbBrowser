package com.dbbrowser.dto.response;




import java.util.List;



public class SchemaMetaResponse {
    private String catalog;
    private String schema;
    private List<String> tables;
    private List<String> views;

    public SchemaMetaResponse() {}
    public SchemaMetaResponse(String catalog, String schema, List<String> tables, List<String> views) {
        this.catalog = catalog; this.schema = schema; this.tables = tables; this.views = views;
    }

    public String getCatalog() { return catalog; }
    public void setCatalog(String catalog) { this.catalog = catalog; }
    public String getSchema() { return schema; }
    public void setSchema(String schema) { this.schema = schema; }
    public List<String> getTables() { return tables; }
    public void setTables(List<String> tables) { this.tables = tables; }
    public List<String> getViews() { return views; }
    public void setViews(List<String> views) { this.views = views; }
}
