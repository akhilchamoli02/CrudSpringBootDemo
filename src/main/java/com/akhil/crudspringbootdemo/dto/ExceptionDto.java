package com.akhil.crudspringbootdemo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * @author akhil
 **/

@Getter
@Setter
@AllArgsConstructor
public class ExceptionDto {

    private LocalDateTime timeStamp;
    int statusCode;
    String error;
    String message;
    String path;
}
