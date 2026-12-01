package com.examseating.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import com.examseating.exception.DuplicateRecordException;
import com.examseating.exception.InvalidInputException;
import com.examseating.exception.RecordNotFoundException;
import com.examseating.model.ExamHall;
import com.examseating.model.Student;

/**
 * Handles saving and loading hall/student records and exporting attendance lists.
 */
public class FileManager {
    private static final String DATA_DIR = "data";
    private static final String HALLS_FILE = DATA_DIR + File.separator + "halls.txt";
    private static final String STUDENTS_FILE = DATA_DIR + File.separator + "students.txt";

    /**
     * Saves all examination halls and students to text files.
     */
    public void saveRecords(SeatingManager manager) throws IOException {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HALLS_FILE))) {
            for (ExamHall hall : manager.getHalls()) {
                writer.write(hall.getHallId() + "|" + hall.getHallName() + "|"
                        + hall.getRows() + "|" + hall.getColumns() + "|" + hall.getCapacity());
                writer.newLine();
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STUDENTS_FILE))) {
            for (Student student : manager.getStudents()) {
                String hallId = student.isAllocated() ? student.getAssignedHallId() : "NONE";
                writer.write(student.getRollNumber() + "|" + student.getName() + "|"
                        + student.getDepartment() + "|" + hallId + "|"
                        + student.getAssignedRow() + "|" + student.getAssignedCol());
                writer.newLine();
            }
        }
    }

    /**
     * Loads examination halls and students from text files into the manager.
     */
    public void loadRecords(SeatingManager manager)
            throws IOException, InvalidInputException, DuplicateRecordException, RecordNotFoundException {
        File hallsFile = new File(HALLS_FILE);
        File studentsFile = new File(STUDENTS_FILE);

        if (!hallsFile.exists() || !studentsFile.exists()) {
            throw new IOException("Saved data files not found in '" + DATA_DIR + "' folder.");
        }

        manager.clearAll();

        try (BufferedReader reader = new BufferedReader(new FileReader(hallsFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length == 5) {
                    String hallId = parts[0];
                    String hallName = parts[1];
                    int rows = Integer.parseInt(parts[2]);
                    int columns = Integer.parseInt(parts[3]);
                    int capacity = Integer.parseInt(parts[4]);
                    manager.registerHall(hallId, hallName, rows, columns, capacity);
                }
            }
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(studentsFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length == 6) {
                    String roll = parts[0];
                    String name = parts[1];
                    String dept = parts[2];
                    String hallId = parts[3];
                    int row = Integer.parseInt(parts[4]);
                    int col = Integer.parseInt(parts[5]);

                    manager.registerStudent(roll, name, dept);
                    if (!"NONE".equals(hallId) && row > 0 && col > 0) {
                        Student student = manager.searchStudentByRollNumber(roll);
                        ExamHall hall = manager.getHallById(hallId);
                        hall.placeStudentAt(student, row, col);
                    }
                }
            }
        }
    }

    /**
     * Exports a hall-wise attendance list to a text file and returns the file path.
     */
    public String exportAttendanceList(ExamHall hall, List<Student> students) throws IOException {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String filePath = DATA_DIR + File.separator + "attendance_" + hall.getHallId() + ".txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("ATTENDANCE SHEET - HALL " + hall.getHallId() + " (" + hall.getHallName() + ")");
            writer.newLine();
            writer.write("======================================================================");
            writer.newLine();
            writer.write(String.format("%-12s %-20s %-10s %-12s %-12s",
                    "Roll No", "Student Name", "Dept", "Seat", "Signature"));
            writer.newLine();
            writer.write("----------------------------------------------------------------------");
            writer.newLine();

            for (Student s : students) {
                String seat = "R" + s.getAssignedRow() + "-C" + s.getAssignedCol();
                writer.write(String.format("%-12s %-20s %-10s %-12s %-12s",
                        s.getRollNumber(), s.getName(), s.getDepartment(), seat, "________"));
                writer.newLine();
            }
        }
        return filePath;
    }
}
