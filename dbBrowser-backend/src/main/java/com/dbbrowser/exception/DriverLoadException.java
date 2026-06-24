package com.dbbrowser.exception;



public class DriverLoadException extends RuntimeException {
    public DriverLoadException(String msg) { super(msg); }
    public DriverLoadException(String msg, Throwable cause) { super(msg, cause); }
}
