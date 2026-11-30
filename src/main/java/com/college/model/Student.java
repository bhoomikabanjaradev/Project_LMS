
package com.college.model;

public class Student extends User { //inherritance  as extends keyword ..

    //Encapsulation
    private String registrationNumber;
    private int semester;

    // Constructor
    public Student(
            int userId,
            String name,
            String email,
            String registrationNumber,
            int semester) {

        super(userId, name, email);  //This calls the parent class constructor ..either by default without super bhi ho jata h 

        this.registrationNumber = registrationNumber;
        this.semester = semester;
    }

    // Getter methods
    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public int getSemester() {
        return semester;
    }

    // Overriding abstract method
    @Override
    public String getRole() {
        return "Student";
    }

    // Student-specific method
    public void displayStudentDetails() {
        displayProfile();

        System.out.println(
            "Registration Number: " + registrationNumber
        );

        System.out.println("Semester: " + semester);
    }
}
