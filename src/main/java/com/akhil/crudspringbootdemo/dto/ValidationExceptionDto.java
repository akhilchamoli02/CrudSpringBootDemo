package com.akhil.crudspringbootdemo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author akhil
 **/

@Getter
@Setter
@AllArgsConstructor
public class ValidationExceptionDto {
    private LocalDateTime timeStamp;
    int statusCode;
    String error;
    String message;
    String path;
    Map<String,String> fieldErrors;
}
