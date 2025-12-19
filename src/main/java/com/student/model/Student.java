package com.student.model;

import java.time.LocalDateTime;

public class Student {
    private int studentID;
    private String firstName;
    private String lastName;
    private String latinName;
    private String gender;
    private LocalDateTime dob;
    private String pob;
    private String address;
    private String phone;
    private String email;

    // Constructors
    public Student() {}

    public Student(int studentID, String firstName, String lastName, String latinName,
                   String gender, LocalDateTime dob, String pob, String address,
                   String phone, String email) {
        this.studentID = studentID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.latinName = latinName;
        this.gender = gender;
        this.dob = dob;
        this.pob = pob;
        this.address = address;
        this.phone = phone;
        this.email = email;
    }

    // Getters and Setters
    public int getStudentID() { return studentID; }
    public void setStudentID(int studentID) { this.studentID = studentID; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getLatinName() { return latinName; }
    public void setLatinName(String latinName) { this.latinName = latinName; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public LocalDateTime getDob() { return dob; }
    public void setDob(LocalDateTime dob) { this.dob = dob; }

    public String getPob() { return pob; }
    public void setPob(String pob) { this.pob = pob; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return studentID + ": " + firstName + " " + lastName + " (" + latinName + ")";
    }
}