package com.example;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

@Route("")
public class StudentView extends VerticalLayout {
    private final StudentService studentService;
    private final Grid<Student> grid = new Grid<>(Student.class, false);
    private final TextField nameField = new TextField("Student name");
    private final TextField emailField = new TextField("Email");
    private final TextField majorField = new TextField("Major");
    private Student selectedStudent;

    public StudentView(StudentService studentService) {
        this.studentService = studentService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        add(new H2("Student Management System"));

        grid.addColumn(Student::getId).setHeader("ID");
        grid.addColumn(Student::getName).setHeader("Name");
        grid.addColumn(Student::getEmail).setHeader("Email");
        grid.addColumn(Student::getMajor).setHeader("Major");
        grid.setWidthFull();
        grid.asSingleSelect().addValueChangeListener(event -> {
            selectedStudent = event.getValue();
            if (selectedStudent != null) {
                nameField.setValue(selectedStudent.getName());
                emailField.setValue(selectedStudent.getEmail());
                majorField.setValue(selectedStudent.getMajor());
            }
        });

        HorizontalLayout form = new HorizontalLayout(nameField, emailField, majorField);
        form.setWidthFull();
        HorizontalLayout buttons = new HorizontalLayout(
                new Button("Add Student", event -> addStudent()),
                new Button("Update Student", event -> updateStudent()),
                new Button("Delete Student", event -> deleteStudent()),
                new Button("Clear", event -> clearForm()));
        add(form, buttons, grid);
        refreshGrid();
    }

    private void addStudent() {
        try {
            studentService.create(formStudent());
            refreshGrid();
            clearForm();
            Notification.show("Student added successfully!");
        } catch (IllegalArgumentException exception) {
            Notification.show(exception.getMessage());
        }
    }

    private void updateStudent() {
        if (selectedStudent == null) {
            Notification.show("Select a student to update.");
            return;
        }
        try {
            Student updated = studentService.update(selectedStudent.getId(), formStudent());
            if (updated == null) {
                Notification.show("Student no longer exists.");
            } else {
                refreshGrid();
                clearForm();
                Notification.show("Student updated successfully!");
            }
        } catch (IllegalArgumentException exception) {
            Notification.show(exception.getMessage());
        }
    }

    private void deleteStudent() {
        if (selectedStudent == null) {
            Notification.show("Select a student to delete.");
            return;
        }
        studentService.delete(selectedStudent.getId());
        refreshGrid();
        clearForm();
        Notification.show("Student deleted successfully!");
    }

    private Student formStudent() {
        return new Student(0L, nameField.getValue(), emailField.getValue(), majorField.getValue());
    }

    private void clearForm() {
        nameField.clear();
        emailField.clear();
        majorField.clear();
        grid.deselectAll();
        selectedStudent = null;
    }

    private void refreshGrid() {
        grid.setItems(studentService.findAll(null));
    }
}
