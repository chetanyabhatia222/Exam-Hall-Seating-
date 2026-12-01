package com.examseating.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import com.examseating.exception.DuplicateRecordException;
import com.examseating.exception.InsufficientCapacityException;
import com.examseating.exception.InvalidInputException;
import com.examseating.exception.RecordNotFoundException;
import com.examseating.model.ExamHall;
import com.examseating.model.Student;

/**
 * Manages examination halls, students, seat allocation, and search operations.
 * Demonstrates HashSet, HashMap, ArrayList, Custom Exceptions, and Java Streams.
 */
public class SeatingManager {
    private List<ExamHall> halls;
    private List<Student> students;
    private HashSet<String> hallIds;
    private HashMap<String, Student> studentMap;

    public SeatingManager() {
        this.halls = new ArrayList<>();
        this.students = new ArrayList<>();
        this.hallIds = new HashSet<>();
        this.studentMap = new HashMap<>();
    }

    public List<ExamHall> getHalls() {
        return halls;
    }

    public List<Student> getStudents() {
        return students;
    }

    /**
     * Registers a new examination hall after validating inputs and uniqueness.
     */
    public void registerHall(String hallId, String hallName, int rows, int columns, int capacity)
            throws InvalidInputException, DuplicateRecordException {
        if (hallId == null || hallId.trim().isEmpty() || hallName == null || hallName.trim().isEmpty()) {
            throw new InvalidInputException("Hall ID and Hall Name cannot be empty.");
        }
        if (rows <= 0 || columns <= 0 || capacity <= 0) {
            throw new InvalidInputException("Rows, columns, and capacity must be greater than zero.");
        }
        if (capacity > rows * columns) {
            throw new InvalidInputException(
                    "Capacity (" + capacity + ") cannot exceed total seats (" + (rows * columns) + ").");
        }

        String normalizedId = hallId.trim().toUpperCase();
        if (hallIds.contains(normalizedId)) {
            throw new DuplicateRecordException("Hall ID '" + normalizedId + "' is already registered.");
        }

        ExamHall hall = new ExamHall(normalizedId, hallName.trim(), rows, columns, capacity);
        halls.add(hall);
        hallIds.add(normalizedId);
    }

    /**
     * Registers a new student with a unique roll number.
     */
    public void registerStudent(String rollNumber, String name, String department)
            throws InvalidInputException, DuplicateRecordException {
        if (rollNumber == null || rollNumber.trim().isEmpty()
                || name == null || name.trim().isEmpty()
                || department == null || department.trim().isEmpty()) {
            throw new InvalidInputException("Roll number, name, and department cannot be empty.");
        }

        String normalizedRoll = rollNumber.trim().toUpperCase();
        if (studentMap.containsKey(normalizedRoll)) {
            throw new DuplicateRecordException("Student with Roll No '" + normalizedRoll + "' already exists.");
        }

        Student student = new Student(normalizedRoll, name.trim(), department.trim().toUpperCase());
        students.add(student);
        studentMap.put(normalizedRoll, student);
    }

    /**
     * Automatically allocates seats to all registered students across available halls.
     */
    public int allocateSeats() throws InvalidInputException, InsufficientCapacityException {
        if (halls.isEmpty()) {
            throw new InvalidInputException("No examination halls registered.");
        }
        if (students.isEmpty()) {
            throw new InvalidInputException("No students registered.");
        }

        int totalCapacity = getTotalCapacity();
        if (students.size() > totalCapacity) {
            throw new InsufficientCapacityException(
                    "Not enough seats! Students: " + students.size() + ", Total Capacity: " + totalCapacity);
        }

        for (ExamHall hall : halls) {
            hall.clearSeats();
        }
        for (Student student : students) {
            student.clearSeat();
        }

        int allocatedCount = 0;
        int hallIndex = 0;

        for (Student student : students) {
            while (hallIndex < halls.size() && !halls.get(hallIndex).assignNextAvailableSeat(student)) {
                hallIndex++;
            }
            if (student.isAllocated()) {
                allocatedCount++;
            }
        }
        return allocatedCount;
    }

    /**
     * Searches for a student in O(1) time using HashMap.
     */
    public Student searchStudentByRollNumber(String rollNumber) throws RecordNotFoundException {
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            throw new RecordNotFoundException("Please enter a valid roll number.");
        }
        Student student = studentMap.get(rollNumber.trim().toUpperCase());
        if (student == null) {
            throw new RecordNotFoundException("No student found with Roll No: " + rollNumber.trim().toUpperCase());
        }
        return student;
    }

    /**
     * Finds a hall by its ID.
     */
    public ExamHall getHallById(String hallId) throws RecordNotFoundException {
        if (hallId == null || hallId.trim().isEmpty()) {
            throw new RecordNotFoundException("Please enter a valid Hall ID.");
        }
        String target = hallId.trim().toUpperCase();
        for (ExamHall hall : halls) {
            if (hall.getHallId().equals(target)) {
                return hall;
            }
        }
        throw new RecordNotFoundException("No hall found with ID: " + target);
    }

    /**
     * Uses Java Streams to get students assigned to a hall, sorted by roll number.
     */
    public List<Student> getStudentsInHallSorted(String hallId) {
        String target = hallId.trim().toUpperCase();
        return students.stream()
                .filter(s -> target.equals(s.getAssignedHallId()))
                .sorted(Comparator.comparing(Student::getRollNumber))
                .collect(Collectors.toList());
    }

    /**
     * Uses Java Streams to calculate total capacity across all halls.
     */
    public int getTotalCapacity() {
        return halls.stream()
                .mapToInt(ExamHall::getCapacity)
                .sum();
    }

    /**
     * Uses Java Streams to calculate total occupied seats across all halls.
     */
    public int getTotalOccupiedSeats() {
        return halls.stream()
                .mapToInt(ExamHall::getOccupiedCount)
                .sum();
    }

    /**
     * Uses Java Streams to find students who do not have a seat yet.
     */
    public List<Student> getUnallocatedStudents() {
        return students.stream()
                .filter(s -> !s.isAllocated())
                .collect(Collectors.toList());
    }

    /**
     * Clears all stored halls and students (used before loading from file).
     */
    public void clearAll() {
        halls.clear();
        students.clear();
        hallIds.clear();
        studentMap.clear();
    }
}
