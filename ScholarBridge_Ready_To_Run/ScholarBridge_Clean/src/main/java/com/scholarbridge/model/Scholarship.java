package com.scholarbridge.model;

/** One scholarship and its eligibility requirements. */
public class Scholarship {
    private final int id;
    private final String name;
    private final String provider;
    private final double minimumMarks;
    private final double maximumIncome;
    private final String eligibleCourse;
    private final double amount;
    private final String deadline;

    public Scholarship(int id, String name, String provider, double minimumMarks,
                       double maximumIncome, String eligibleCourse, double amount, String deadline) {
        this.id = id;
        this.name = name;
        this.provider = provider;
        this.minimumMarks = minimumMarks;
        this.maximumIncome = maximumIncome;
        this.eligibleCourse = eligibleCourse;
        this.amount = amount;
        this.deadline = deadline;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getProvider() { return provider; }
    public double getMinimumMarks() { return minimumMarks; }
    public double getMaximumIncome() { return maximumIncome; }
    public String getEligibleCourse() { return eligibleCourse; }
    public double getAmount() { return amount; }
    public String getDeadline() { return deadline; }

    public boolean isEligible(Student student) {
        boolean courseMatches = eligibleCourse == null || eligibleCourse.isBlank()
                || eligibleCourse.equalsIgnoreCase("Any")
                || eligibleCourse.equalsIgnoreCase(student.getCourse());
        return student.getMarks() >= minimumMarks
                && student.getAnnualIncome() <= maximumIncome
                && courseMatches;
    }
}
