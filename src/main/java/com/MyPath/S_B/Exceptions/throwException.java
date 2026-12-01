package com.MyPath.S_B.Exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class throwException extends RuntimeException {
    private String message;
    private int code;

    public static throwException Global(String message, int code) {
        return new throwException(message,code);
    }
}
