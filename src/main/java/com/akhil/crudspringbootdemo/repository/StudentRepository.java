package com.akhil.crudspringbootdemo.repository;

import com.akhil.crudspringbootdemo.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @author Akhil
 **/

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByIdAndDeletedIsFalse(Long Id);

    List<Student> findAllByDeletedIsFalse();
}
