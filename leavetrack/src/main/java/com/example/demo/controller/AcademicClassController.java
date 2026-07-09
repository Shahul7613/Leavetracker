package com.example.demo.controller;

import com.example.demo.entity.AcademicClass;
import com.example.demo.service.AcademicClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class AcademicClassController {

    private final AcademicClassService classService;

    @PostMapping
    public ResponseEntity<AcademicClass> createClass(@RequestParam String className, Principal principal) {
        return ResponseEntity.ok(classService.createClass(className, principal.getName()));
    }

    @GetMapping
    public ResponseEntity<List<AcademicClass>> getAllClasses() {
        return ResponseEntity.ok(classService.getAll());
    }
}
