package com.dbbrowser.controller;



import com.dbbrowser.dto.response.*;
import com.dbbrowser.exception.DatabaseException;
import com.dbbrowser.service.MetadataService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/metadata")
public class MetadataController {

    private final MetadataService metadataService;

    public MetadataController(MetadataService metadataService) {
        this.metadataService = metadataService;
    }

    @GetMapping("/schema/{connectionName}")
    public ApiResponse<SchemaMetaResponse> getSchema(@PathVariable String connectionName) {
        SchemaMetaResponse schema = metadataService.getSchema(connectionName);
        return ApiResponse.success(schema);
    }

    @GetMapping("/catalogs/{connectionName}")
    public ApiResponse<List<String>> getCatalogs(@PathVariable String connectionName) {
        return ApiResponse.success(metadataService.getCatalogs(connectionName));
    }

    @GetMapping("/schemas/{connectionName}")
    public ApiResponse<List<String>> getSchemas(@PathVariable String connectionName) {
        return ApiResponse.success(metadataService.getSchemas(connectionName));
    }

    @GetMapping("/table/{connectionName}/{tableName}")
    public ApiResponse<TableMetaResponse> getTable(@PathVariable String connectionName,
                                                    @PathVariable String tableName) {
        TableMetaResponse meta = metadataService.getTableMeta(connectionName, tableName);
        return ApiResponse.success(meta);
    }
}
