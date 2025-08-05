// File: com/mycompany/busreservationproject/User.java
package com.mycompany.busreservationproject;

public class User {
    private String fullName;
    private String mobileNumber;
    private String email;
    private String city;
    private int age;
    private String password; // In a real app, hash this password!
    private String type; // e.g., "cus" for customer

    public User(String fullName, String mobileNumber, String email, String city, int age, String password, String type) {
        this.fullName = fullName;
        this.mobileNumber = mobileNumber;
        this.email = email;
        this.city = city;
        this.age = age;
        this.password = password;
        this.type = type;
    }

    // Getters for all fields
    public String getFullName() {
        return fullName;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getCity() {
        return city;
    }

    public int getAge() {
        return age;
    }

    public String getPassword() {
        return password;
    }

    public String getType() {
        return type;
    }

    // No setters here for registration data, as it's typically set once.
    // If you need to allow updates later, add setters with validation.
}