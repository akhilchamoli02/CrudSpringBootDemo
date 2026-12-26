package com.akhil.crudspringbootdemo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author akhil
 **/

@Entity
@Getter
@Setter
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int rollNo;

    @Column(unique = true)
    private String email;

    private int age;
    private String course;
    private boolean deleted;
}

