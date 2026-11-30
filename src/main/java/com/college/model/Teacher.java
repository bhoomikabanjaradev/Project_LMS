
package com.college.model;

public class Teacher extends User {   //now   Teacher also has its own prop : dept. and sub.

    private String department;
    private String subject;

    // Constructor
    public Teacher(
            int userId,
            String name,
            String email,
            String department,
            String subject) {

        super(userId, name, email);

        this.department = department;
        this.subject = subject;
    }

    // Getters
    public String getDepartment() {
        return department;
    }

    public String getSubject() {
        return subject;
    }

    // Method overriding //runtime Polmorphism 
    @Override
    public String getRole() {
        return "Teacher";
    }

    // Teacher-specific method
    public void displayTeacherDetails() {

        displayProfile();

        System.out.println("Department: " + department);
        System.out.println("Subject: " + subject);
    }
}
