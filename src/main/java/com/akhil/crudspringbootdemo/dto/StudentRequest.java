package com.akhil.crudspringbootdemo.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * @author akhil
 **/

@Getter
@Setter

public class StudentRequest {
    private String name;
    private int rollNo;
    private String email;
    private int age;
    private String course;
}
