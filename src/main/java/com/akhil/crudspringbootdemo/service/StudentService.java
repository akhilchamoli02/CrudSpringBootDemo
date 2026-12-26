package com.akhil.crudspringbootdemo.service;

import com.akhil.crudspringbootdemo.dto.StudentRequest;
import com.akhil.crudspringbootdemo.dto.StudentResponse;
import com.akhil.crudspringbootdemo.entity.Student;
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

        Student student =  studentRepository.findByIdAndDeletedIsFalse(id).orElse(null);

        return student == null ? null : studentMapper.mapToResponse(student);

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

        Student student = studentRepository.findByIdAndDeletedIsFalse(id).orElse(null);
        if(student == null){
            return null;
        }

        studentMapper.updateEntity(studentRequest, student);
        studentRepository.save(student);
        return studentMapper.mapToResponse(student);
    }

    public boolean deleteStudent(Long id) {

        boolean isStudent = studentRepository.existsById(id);

        if (!isStudent) {
            return false;
        }

        studentRepository.deleteById(id);

        return true;
    }

    public boolean softDelete(Long id){

        Optional<Student> studentFound = studentRepository.findByIdAndDeletedIsFalse(id);
        if(studentFound.isEmpty()){
            return false;
        }

        Student student = studentFound.get();
        student.setDeleted(true);

        studentRepository.save(student);
        return true;
    }

}
