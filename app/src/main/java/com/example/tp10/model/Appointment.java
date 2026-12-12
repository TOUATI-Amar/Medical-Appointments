package com.example.tp10.model;

import java.io.Serializable;

public class Appointment implements Serializable {
    private long id;
    private String lastName;
    private String firstName;
    private String email;
    private String phone;
    private int age;
    private String sex;
    private String date;

    public Appointment(long id, String lastName, String firstName, String email, String phone, int age, String sex, String date) {
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
        this.email = email;
        this.phone = phone;
        this.age = age;
        this.sex = sex;
        this.date = date;
    }

    public long getId() {
        return id;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public int getAge() {
        return age;
    }

    public String getSex() {
        return sex;
    }

    public String getDate() {
        return date;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName + " (" + age + " yrs, " + sex + ") - " + date;
    }
}
