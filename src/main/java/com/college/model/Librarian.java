
package com.college.model;
//note : three child classes:
// Student
// Teacher
// Librarian
// All inherit from User, but each has its own role and additional information.
public class Librarian extends User {   

    private String employeeId;
    private String shift;

    // Constructor
    public Librarian(
            int userId,
            String name,
            String email,
            String employeeId,
            String shift) {

        super(userId, name, email);

        this.employeeId = employeeId;
        this.shift = shift;
    }

    // Getters
    public String getEmployeeId() {
        return employeeId;
    }

    public String getShift() {
        return shift;
    }

    // Method overriding
    @Override
    public String getRole() {
        return "Librarian";
    }

    // Librarian-specific method
    public void displayLibrarianDetails() {

        displayProfile();

        System.out.println("Employee ID: " + employeeId);
        System.out.println("Shift: " + shift);
    }
}
