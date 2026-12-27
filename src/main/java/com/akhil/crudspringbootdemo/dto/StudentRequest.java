package com.akhil.crudspringbootdemo.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author akhil
 **/

@Getter
@Setter
public class StudentRequest {

    @NotBlank(message = "Name cannot be blank/empty or null")
    @Size(min = 1, max = 50)
    private String name;

    @NotNull(message = "Roll no is required.")
    @Positive(message = "Roll No has be a positive number.")
    private Integer rollNo;

    @NotBlank(message = "Email is required.")
    @Email(message = "Please enter a valid email.")
    private String email;

    @Min(value = 18, message = "Age cannot be less than 18")
    private int age;

    @NotBlank(message = "Course is required.")
    private String course;
}
