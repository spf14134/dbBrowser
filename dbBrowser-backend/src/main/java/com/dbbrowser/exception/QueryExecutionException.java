package com.dbbrowser.exception;



public class QueryExecutionException extends RuntimeException {
    public QueryExecutionException(String msg) { super(msg); }
    public QueryExecutionException(String msg, Throwable cause) { super(msg, cause); }
}
