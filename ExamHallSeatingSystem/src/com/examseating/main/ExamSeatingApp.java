package com.examseating.main;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import com.examseating.exception.DuplicateRecordException;
import com.examseating.exception.InsufficientCapacityException;
import com.examseating.exception.InvalidInputException;
import com.examseating.exception.RecordNotFoundException;
import com.examseating.model.ExamHall;
import com.examseating.model.Person;
import com.examseating.model.Reportable;
import com.examseating.model.Student;
import com.examseating.service.FileManager;
import com.examseating.service.SeatingManager;

/**
 * Console-based menu-driven entry point for JAVA-P077:
 * Exam Hall Seating Arrangement Generator.
 */
public class ExamSeatingApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final SeatingManager manager = new SeatingManager();
    private static final FileManager fileManager = new FileManager();

    public static void main(String[] args) {
        System.out.println("===================================================");
        System.out.println("  JAVA-P077: Exam Hall Seating Arrangement System  ");
        System.out.println("===================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> handleRegisterHall();
                case 2 -> handleRegisterStudent();
                case 3 -> handleAllocateSeats();
                case 4 -> handleDisplaySeating();
                case 5 -> handleSearchStudent();
                case 6 -> handleAttendanceList();
                case 7 -> handleSaveRecords();
                case 8 -> handleLoadRecords();
                case 9 -> handleViewSummary();
                case 0 -> {
                    running = false;
                    System.out.println("Exiting application. Goodbye!");
                }
                default -> System.out.println("Invalid choice. Please select between 0 and 9.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n------------------- MAIN MENU -------------------");
        System.out.println("1. Register Examination Hall");
        System.out.println("2. Register Student");
        System.out.println("3. Automatically Allocate Seats");
        System.out.println("4. Display Hall-wise Seating Arrangement");
        System.out.println("5. Search Student by Roll Number");
        System.out.println("6. Generate Hall-wise Attendance List");
        System.out.println("7. Save Records to File");
        System.out.println("8. Load Records from File");
        System.out.println("9. View System Summary");
        System.out.println("0. Exit");
        System.out.println("-------------------------------------------------");
    }

    private static void handleRegisterHall() {
        System.out.print("Enter Hall ID (e.g., H101): ");
        String hallId = scanner.nextLine();
        System.out.print("Enter Hall Name (e.g., Main Block A): ");
        String hallName = scanner.nextLine();
        int rows = readInt("Enter number of rows: ");
        int cols = readInt("Enter number of columns: ");
        int capacity = readInt("Enter seating capacity: ");

        try {
            manager.registerHall(hallId, hallName, rows, cols, capacity);
            System.out.println("Examination hall registered successfully.");
        } catch (InvalidInputException | DuplicateRecordException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleRegisterStudent() {
        System.out.print("Enter Roll Number (e.g., CS101): ");
        String roll = scanner.nextLine();
        System.out.print("Enter Student Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Department (e.g., CSE): ");
        String dept = scanner.nextLine();

        try {
            manager.registerStudent(roll, name, dept);
            System.out.println("Student registered successfully.");
        } catch (InvalidInputException | DuplicateRecordException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleAllocateSeats() {
        try {
            int count = manager.allocateSeats();
            System.out.println("Seat allocation completed! Total students seated: " + count);
        } catch (InvalidInputException | InsufficientCapacityException e) {
            System.out.println("Allocation failed: " + e.getMessage());
            System.out.println("Tip: Register halls (1) & students (2) first, or load saved records (8).");
        }
    }

    private static void handleDisplaySeating() {
        if (manager.getHalls().isEmpty()) {
            System.out.println("No examination halls registered yet.");
            return;
        }
        System.out.print("Enter Hall ID (or type ALL to view every hall): ");
        String input = scanner.nextLine().trim();

        if ("ALL".equalsIgnoreCase(input)) {
            for (ExamHall hall : manager.getHalls()) {
                hall.displaySeatingChart();
            }
        } else {
            try {
                ExamHall hall = manager.getHallById(input);
                hall.displaySeatingChart();
            } catch (RecordNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void handleSearchStudent() {
        System.out.print("Enter Roll Number to search: ");
        String roll = scanner.nextLine();

        try {
            // Polymorphism: Student object referenced through abstract Person class
            Person person = manager.searchStudentByRollNumber(roll);
            System.out.println("Student Found -> " + person.getDetails());
        } catch (RecordNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleAttendanceList() {
        if (manager.getHalls().isEmpty()) {
            System.out.println("No examination halls registered yet.");
            return;
        }
        System.out.print("Enter Hall ID for attendance list: ");
        String hallId = scanner.nextLine();

        try {
            ExamHall hall = manager.getHallById(hallId);
            List<Student> hallStudents = manager.getStudentsInHallSorted(hall.getHallId());

            System.out.println("\n=== Attendance List: " + hall.getHallId() + " (" + hall.getHallName() + ") ===");
            if (hallStudents.isEmpty()) {
                System.out.println("No students allocated to this hall.");
                return;
            }

            System.out.printf("%-12s %-20s %-10s %-10s%n", "Roll No", "Name", "Dept", "Seat");
            System.out.println("------------------------------------------------------");
            for (Student s : hallStudents) {
                String seat = "R" + s.getAssignedRow() + "-C" + s.getAssignedCol();
                System.out.printf("%-12s %-20s %-10s %-10s%n",
                        s.getRollNumber(), s.getName(), s.getDepartment(), seat);
            }

            String savedPath = fileManager.exportAttendanceList(hall, hallStudents);
            System.out.println("Attendance sheet exported to: " + savedPath);
        } catch (RecordNotFoundException | IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleSaveRecords() {
        if (manager.getHalls().isEmpty() && manager.getStudents().isEmpty()) {
            System.out.println("Nothing to save. Please register halls or students first.");
            return;
        }
        try {
            fileManager.saveRecords(manager);
            System.out.println("All hall and student records saved successfully to 'data/' folder.");
        } catch (IOException e) {
            System.out.println("Failed to save records: " + e.getMessage());
        }
    }

    private static void handleLoadRecords() {
        try {
            fileManager.loadRecords(manager);
            System.out.println("Records loaded successfully! Halls: "
                    + manager.getHalls().size() + ", Students: " + manager.getStudents().size());
        } catch (IOException | InvalidInputException | DuplicateRecordException | RecordNotFoundException e) {
            System.out.println("Failed to load records: " + e.getMessage());
        }
    }

    private static void handleViewSummary() {
        System.out.println("\n=== System Summary ===");
        System.out.println("Total Halls: " + manager.getHalls().size()
                + " | Total Capacity: " + manager.getTotalCapacity()
                + " | Total Occupied: " + manager.getTotalOccupiedSeats());
        System.out.println("Total Students: " + manager.getStudents().size()
                + " | Unallocated Students: " + manager.getUnallocatedStudents().size());

        System.out.println("\n--- Halls ---");
        for (ExamHall hall : manager.getHalls()) {
            printReport(hall);
        }

        System.out.println("\n--- Students ---");
        for (Student student : manager.getStudents()) {
            printReport(student);
        }
    }

    /**
     * Demonstrates interface polymorphism using Reportable.
     */
    private static void printReport(Reportable item) {
        System.out.println(" * " + item.generateSummary());
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter an integer.");
            }
        }
    }
}
