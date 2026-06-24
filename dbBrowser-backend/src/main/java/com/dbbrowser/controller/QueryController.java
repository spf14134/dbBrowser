package com.dbbrowser.controller;



import com.dbbrowser.dto.request.QueryRequest;
import com.dbbrowser.dto.response.QueryResultResponse;
import com.dbbrowser.dto.response.ApiResponse;
import com.dbbrowser.exception.QueryExecutionException;
import com.dbbrowser.service.QueryService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/query")
public class QueryController {

    private final QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }

    @PostMapping("/execute")
    public ApiResponse<QueryResultResponse> execute(@Valid @RequestBody QueryRequest request) {
        try {
            QueryResultResponse result = queryService.executeQuery(request.getConnectionName(), request.getSql());
            return ApiResponse.success("Query executed", result);
        } catch (QueryExecutionException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @PostMapping("/update")
    public ApiResponse<Integer> update(@Valid @RequestBody QueryRequest request) {
        int affected = queryService.executeUpdate(request.getConnectionName(), request.getSql());
        return ApiResponse.success("Update executed", affected);
    }

    @GetMapping("/history/{connectionName}")
    public ApiResponse<?> getHistory(@PathVariable String connectionName) {
        return ApiResponse.success(queryService.getHistory(connectionName));
    }
}
