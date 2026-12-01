package com.examseating.model;

/**
 * Represents a student appearing for an examination.
 * Demonstrates inheritance (extends Person) and interface implementation (Reportable).
 */
public class Student extends Person implements Reportable {
    private String rollNumber;
    private String department;
    private String assignedHallId;
    private int assignedRow;
    private int assignedCol;

    public Student(String rollNumber, String name, String department) {
        super(name);
        this.rollNumber = rollNumber;
        this.department = department;
        clearSeat();
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getDepartment() {
        return department;
    }

    public String getAssignedHallId() {
        return assignedHallId;
    }

    public int getAssignedRow() {
        return assignedRow;
    }

    public int getAssignedCol() {
        return assignedCol;
    }

    public boolean isAllocated() {
        return assignedHallId != null;
    }

    public void assignSeat(String hallId, int row, int col) {
        this.assignedHallId = hallId;
        this.assignedRow = row;
        this.assignedCol = col;
    }

    public void clearSeat() {
        this.assignedHallId = null;
        this.assignedRow = -1;
        this.assignedCol = -1;
    }

    @Override
    public String getDetails() {
        String seatInfo = isAllocated()
                ? "Hall " + assignedHallId + " (Row " + assignedRow + ", Col " + assignedCol + ")"
                : "Not Allocated";
        return "Roll No: " + rollNumber + " | Name: " + getName()
                + " | Dept: " + department + " | Seat: " + seatInfo;
    }

    @Override
    public String generateSummary() {
        return getDetails();
    }
}
