package com.example.question2_student_api.controller.student;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.question2_student_api.model.student.Student;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private List<Student> students = new ArrayList<>();

    public StudentController() {
        students.add(new Student(1L, "Alice", "Iradukunda", "alice.iradukunda@ur.ac.rw", "Computer Science", 3.8));
        students.add(new Student(2L, "Eric", "Niyonzima", "eric.niyonzima@aukigali.rw", "Business Administration", 3.2));
        students.add(new Student(3L, "Diane", "Uwase", "diane.uwase@ur.ac.rw", "Computer Science", 3.6));
        students.add(new Student(4L, "Jean", "Habimana", "jean.habimana@auca.ac.rw", "Information Systems", 3.4));
        students.add(new Student(5L, "Claudine", "Mukamana", "claudine.mukamana@ulterwandan.rw", "Civil Engineering", 3.9));
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return new ResponseEntity<>(students, HttpStatus.OK);
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long studentId) {
        return students.stream()
                .filter(student -> student.getStudentId().equals(studentId))
                .findFirst()
                .map(student -> new ResponseEntity<>(student, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/major/{major}")
    public ResponseEntity<List<Student>> getStudentsByMajor(@PathVariable String major) {
        List<Student> result = students.stream()
                .filter(student -> student.getMajor().equalsIgnoreCase(major))
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/filter")
    public ResponseEntity<List<Student>> filterStudentsByGpa(@RequestParam("gpa") Double minGpa) {
        List<Student> result = students.stream()
                .filter(student -> student.getGpa() >= minGpa)
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Student> registerStudent(@RequestBody Student student) {
        students.add(student);
        return new ResponseEntity<>(student, HttpStatus.CREATED);
    }

    @PutMapping("/{studentId}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long studentId, @RequestBody Student updatedStudent) {
        for (int i = 0; i < students.size(); i++) {
            Student existing = students.get(i);
            if (existing.getStudentId().equals(studentId)) {
                existing.setFirstName(updatedStudent.getFirstName());
                existing.setLastName(updatedStudent.getLastName());
                existing.setEmail(updatedStudent.getEmail());
                existing.setMajor(updatedStudent.getMajor());
                existing.setGpa(updatedStudent.getGpa());
                return new ResponseEntity<>(existing, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
