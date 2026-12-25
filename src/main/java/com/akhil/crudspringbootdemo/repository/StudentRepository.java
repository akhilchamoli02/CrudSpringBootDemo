package com.akhil.crudspringbootdemo.repository;

import com.akhil.crudspringbootdemo.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author Akhil
 **/

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
}
