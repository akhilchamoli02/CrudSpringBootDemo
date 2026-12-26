package com.akhil.crudspringbootdemo.controller;

import com.akhil.crudspringbootdemo.dto.StudentRequest;
import com.akhil.crudspringbootdemo.dto.StudentResponse;
import com.akhil.crudspringbootdemo.entity.Student;
import com.akhil.crudspringbootdemo.mapper.StudentMapper;
import com.akhil.crudspringbootdemo.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @author akhil
 **/

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final StudentMapper studentMapper;

    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(@RequestBody StudentRequest studentRequest) {

        Student student = studentService.createStudent(studentMapper.mapToEntity(studentRequest));
        return ResponseEntity.
                status(HttpStatus.CREATED).
                body(studentMapper.mapToResponse(student));

    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);
        return student == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(studentMapper.mapToResponse(student));
    }

    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents() {

        List<Student> studentList = studentService.getAllStudents();
        List<StudentResponse> studentResponseList = new ArrayList<>();
        for(Student student: studentList){
            studentResponseList.add(studentMapper.mapToResponse(student));
        }
        return ResponseEntity.ok(studentResponseList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudent(@PathVariable Long id,
                                                 @RequestBody StudentRequest studentRequest) {
        Student updatedStudent = studentService.updateStudent(id, studentMapper.updateEntity(studentRequest));

        if (updatedStudent == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(studentMapper.mapToResponse(updatedStudent));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        return studentService.deleteStudent(id) ? ResponseEntity.ok("Student Deleted") : ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<String> softDelete(@PathVariable Long id){
        return studentService.softDelete(id) ? ResponseEntity.ok("Student Marked Deleted") :
                ResponseEntity.notFound().build();
    }
}
