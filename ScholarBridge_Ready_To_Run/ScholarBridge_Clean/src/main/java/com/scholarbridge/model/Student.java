package com.scholarbridge.model;

/** Student details used for scholarship eligibility checks. */
public class Student {
    private final String name;
    private final String email;
    private final String course;
    private final double marks;
    private final double annualIncome;

    public Student(String name, String email, String course, double marks, double annualIncome) {
        this.name = name;
        this.email = email;
        this.course = course;
        this.marks = marks;
        this.annualIncome = annualIncome;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getCourse() { return course; }
    public double getMarks() { return marks; }
    public double getAnnualIncome() { return annualIncome; }
}
