package com.MyPath.S_B.Exceptions;

import java.util.List;

public class FormatResponse<T> {
    public final T Data;
    public  final String status;
    public final List<ErrorItem> errors;
    public FormatResponse(List<ErrorItem> errors) {
        this.errors = errors;
        this.Data = null;
        this.status = "ERROR";
    }
    public FormatResponse(T data) {
        this.errors = null;
        this.Data = data;
        this.status = "SUCCESS";
    }
}

record ErrorItem(String message) {
}
