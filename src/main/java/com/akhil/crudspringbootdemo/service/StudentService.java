package com.akhil.crudspringbootdemo.service;

import com.akhil.crudspringbootdemo.entity.Student;
import com.akhil.crudspringbootdemo.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author akhil
 **/

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student createStudent(Student student) {
        student.setDeleted(false);
        student.setId(null);
        return studentRepository.save(student);
    }

    public Student getStudentById(Long id) {

        return studentRepository.findByIdAndDeletedIsFalse(id).orElse(null);

    }

    public List<Student> getAllStudents() {
        return studentRepository.findAllByDeletedIsFalse();
    }

    public Student updateStudent(Long id, Student student) {

        Optional<Student> studentFound = studentRepository.findByIdAndDeletedIsFalse(id);

        if (studentFound.isEmpty()) {
            return null;
        }
        Student newStudent = studentFound.get();

        newStudent.setName(student.getName());
        newStudent.setAge(student.getAge());
        newStudent.setCourse(student.getCourse());
        newStudent.setEmail(student.getEmail());
        newStudent.setRollNo(student.getRollNo());

        return studentRepository.save(newStudent);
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
