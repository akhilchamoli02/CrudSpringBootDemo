package com.akhil.crudspringbootdemo.mapper;

import com.akhil.crudspringbootdemo.dto.StudentRequest;
import com.akhil.crudspringbootdemo.dto.StudentResponse;
import com.akhil.crudspringbootdemo.entity.Student;
import org.springframework.stereotype.Component;


/**
 * @author akhil
 **/

@Component
public class StudentMapper {

    public Student mapToEntity(StudentRequest studentRequest){

        Student student = new Student();
        student.setName(studentRequest.getName());
        student.setAge(studentRequest.getAge());
        student.setRollNo(studentRequest.getRollNo());
        student.setEmail(studentRequest.getEmail());
        student.setCourse(studentRequest.getCourse());
        student.setDeleted(false);
        return student;
    }


    public StudentResponse mapToResponse(Student student){

        StudentResponse studentResponse = new StudentResponse();

        studentResponse.setId(student.getId());
        studentResponse.setName(student.getName());
        studentResponse.setAge(student.getAge());
        studentResponse.setRollNo(student.getRollNo());
        studentResponse.setEmail(student.getEmail());
        studentResponse.setCourse(student.getCourse());
        return studentResponse;
    }

    public Student updateEntity(StudentRequest studentRequest){

        Student student = new Student();
        student.setName(studentRequest.getName());
        student.setAge(studentRequest.getAge());
        student.setRollNo(studentRequest.getRollNo());
        student.setEmail(studentRequest.getEmail());
        student.setCourse(studentRequest.getCourse());
        return student;
    }
}
