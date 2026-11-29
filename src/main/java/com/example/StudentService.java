package com.example;

import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class StudentService {
    private final Map<Long, Student> students = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public StudentService() {
        create(new Student(0L, "Ali Karimov", "ali@example.com", "Computer Engineering"));
        create(new Student(0L, "John Smith", "john@example.com", "Artificial Intelligence"));
    }

    public List<Student> findAll(String name) {
        return students.values().stream()
                .filter(student -> name == null || name.isBlank()
                        || student.getName().toLowerCase().contains(name.trim().toLowerCase()))
                .sorted(Comparator.comparingLong(Student::getId))
                .toList();
    }

    public Student findById(long id) {
        return students.get(id);
    }

    public Student create(Student input) {
        validate(input);
        Student student = new Student(nextId.getAndIncrement(), clean(input.getName()),
                clean(input.getEmail()), clean(input.getMajor()));
        students.put(student.getId(), student);
        return student;
    }

    public Student update(long id, Student input) {
        validate(input);
        if (!students.containsKey(id)) {
            return null;
        }
        Student updated = new Student(id, clean(input.getName()), clean(input.getEmail()), clean(input.getMajor()));
        students.put(id, updated);
        return updated;
    }

    public boolean delete(long id) {
        return students.remove(id) != null;
    }

    public long count() {
        return students.size();
    }

    // Used to isolate API tests while keeping the production API intentionally small.
    void clear() {
        students.clear();
    }

    private static void validate(Student student) {
        if (student == null || blank(student.getName()) || blank(student.getEmail()) || blank(student.getMajor())) {
            throw new IllegalArgumentException("Name, email, and major are required.");
        }
        String email = student.getEmail().trim();
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Email must be a valid email address.");
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private static String clean(String value) {
        return value.trim();
    }
}
