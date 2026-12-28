package com.akhil.crudspringbootdemo.service;

import com.akhil.crudspringbootdemo.dto.StudentRequest;
import com.akhil.crudspringbootdemo.dto.StudentResponse;
import com.akhil.crudspringbootdemo.entity.Student;
import com.akhil.crudspringbootdemo.exception.ResourceNotFoundException;
import com.akhil.crudspringbootdemo.mapper.StudentMapper;
import com.akhil.crudspringbootdemo.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author akhil
 **/

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    public StudentResponse createStudent(StudentRequest studentRequest) {

        Student student =  studentRepository.save(studentMapper.mapToEntity(studentRequest));
        return studentMapper.mapToResponse(student);
    }

    public StudentResponse getStudentById(Long id) {

        Student student =  studentRepository.
                findByIdAndDeletedIsFalse(id).
                orElseThrow(()-> new ResourceNotFoundException("Student with id "+id+" not found."));

        return studentMapper.mapToResponse(student);

    }

    public List<StudentResponse> getAllStudents() {
        List<Student> studentList = studentRepository.findAllByDeletedIsFalse();

        List<StudentResponse> studentResponseList = new ArrayList<>();
        for(Student student: studentList){
            studentResponseList.add(studentMapper.mapToResponse(student));
        }
        return studentResponseList;
    }

    public StudentResponse updateStudent(Long id, StudentRequest studentRequest){

      Student student = studentRepository.
                findByIdAndDeletedIsFalse(id).
                orElseThrow(()-> new ResourceNotFoundException("Student with id "+id+" not found."));

        studentMapper.updateEntity(studentRequest, student);

        studentRepository.save(student);

        return studentMapper.mapToResponse(student);
    }

    public void deleteStudent(Long id) {

        Student student = studentRepository.
                findById(id).
                orElseThrow(()-> new ResourceNotFoundException("Student with id "+id+" not found."));

        studentRepository.deleteById(id);
    }

    public void softDelete(Long id){

        Student student = studentRepository.
                findByIdAndDeletedIsFalse(id).
                orElseThrow(()-> new ResourceNotFoundException("Student with id "+id+" not found."));

        student.setDeleted(true);

        studentRepository.save(student);
    }

}
