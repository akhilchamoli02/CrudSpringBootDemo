package com.akhil.crudspringbootdemo.controller;

import com.akhil.crudspringbootdemo.dto.StudentRequest;
import com.akhil.crudspringbootdemo.dto.StudentResponse;
import com.akhil.crudspringbootdemo.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author akhil
 **/

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody StudentRequest studentRequest) {

        StudentResponse response = studentService.createStudent(studentRequest);
        return ResponseEntity.
                status(HttpStatus.CREATED).
                body(response);

    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(@PathVariable Long id) {
        StudentResponse response = studentService.getStudentById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents() {
        List<StudentResponse> studentResponseList= studentService.getAllStudents();
        return ResponseEntity.ok(studentResponseList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudent(@PathVariable Long id, @Valid
                                                 @RequestBody StudentRequest studentRequest) {

        StudentResponse updatedStudentResponse = studentService.updateStudent(id, studentRequest);

        return ResponseEntity.ok(updatedStudentResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {

        studentService.deleteStudent(id);
        return ResponseEntity.ok("Student Deleted");

    }

    @PatchMapping("/{id}")
    public ResponseEntity<String> softDelete(@PathVariable Long id){
        studentService.softDelete(id) ;
        return ResponseEntity.ok("Student Marked Deleted");
    }
}
