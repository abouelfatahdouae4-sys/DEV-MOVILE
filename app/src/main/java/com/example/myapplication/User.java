package com.example.myapplication;

import java.io.Serializable;

public class User implements Serializable {
    private String name;
    private String firstName;
    private int age;
    private double weight;
    private double height;
    private String gender;

    // Constructeur vide requis pour Firebase
    public User() {
    }

    public User(String name, String firstName, int age, double weight, double height, String gender) {
        this.name = name;
        this.firstName = firstName;
        this.age = age;
        this.weight = weight;
        this.height = height;
        this.gender = gender;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
}
