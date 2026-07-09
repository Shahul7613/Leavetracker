package com.example.demo.service;

import com.example.demo.entity.AcademicClass;
import com.example.demo.entity.SchoolUser;
import com.example.demo.repository.AcademicClassRepository;
import com.example.demo.repository.SchoolUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AcademicClassService {

    private final AcademicClassRepository classRepository;
    private final SchoolUserRepository userRepository;

    public AcademicClass createClass(String className, String teacherUsername) {
        SchoolUser teacher = userRepository.findByUsername(teacherUsername)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        AcademicClass academicClass = new AcademicClass();
        academicClass.setClassName(className);
        academicClass.setTeacher(teacher);
        return classRepository.save(academicClass);
    }

    public List<AcademicClass> getAll() {
        return classRepository.findAll();
    }
}
