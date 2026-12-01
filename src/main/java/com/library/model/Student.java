package com.library.model;

public class Student extends Person {

    private String rollNumber;
    private String phone;

    // Existing constructor (login ke liye)
    public Student(int id, String name, String email, String rollNumber) {
        super(id, name, email);
        this.rollNumber = rollNumber;
    }

    // New constructor (student records ke liye)
    public Student(int id, String name, String email,
                   String rollNumber, String phone) {

        super(id, name, email);
        this.rollNumber = rollNumber;
        this.phone = phone;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String getRole() {
        return "Student";
    }
}