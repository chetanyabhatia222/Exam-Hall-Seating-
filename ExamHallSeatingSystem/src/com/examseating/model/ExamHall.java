package com.examseating.model;

/**
 * Represents an examination hall with a 2D seating grid.
 */
public class ExamHall implements Reportable {
    private String hallId;
    private String hallName;
    private int rows;
    private int columns;
    private int capacity;
    private Student[][] seats;
    private int occupiedCount;

    public ExamHall(String hallId, String hallName, int rows, int columns, int capacity) {
        this.hallId = hallId;
        this.hallName = hallName;
        this.rows = rows;
        this.columns = columns;
        this.capacity = capacity;
        this.seats = new Student[rows][columns];
        this.occupiedCount = 0;
    }

    public String getHallId() {
        return hallId;
    }

    public String getHallName() {
        return hallName;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getOccupiedCount() {
        return occupiedCount;
    }

    public Student[][] getSeats() {
        return seats;
    }

    /**
     * Clears all assigned seats in this hall.
     */
    public void clearSeats() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                seats[r][c] = null;
            }
        }
        occupiedCount = 0;
    }

    /**
     * Assigns the student to the next empty seat if capacity allows.
     */
    public boolean assignNextAvailableSeat(Student student) {
        if (occupiedCount >= capacity) {
            return false;
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (seats[r][c] == null) {
                    seats[r][c] = student;
                    student.assignSeat(hallId, r + 1, c + 1);
                    occupiedCount++;
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Places a student at a specific 1-based row and column (used when loading from file).
     */
    public boolean placeStudentAt(Student student, int rowNumber, int colNumber) {
        int r = rowNumber - 1;
        int c = colNumber - 1;
        if (r < 0 || r >= rows || c < 0 || c >= columns || seats[r][c] != null || occupiedCount >= capacity) {
            return false;
        }
        seats[r][c] = student;
        student.assignSeat(hallId, rowNumber, colNumber);
        occupiedCount++;
        return true;
    }

    /**
     * Prints the 2D seating chart for this examination hall.
     */
    public void displaySeatingChart() {
        System.out.println("\n--- Seating Chart: " + hallId + " (" + hallName + ") ---");
        System.out.println("Occupied: " + occupiedCount + " / " + capacity
                + " | Grid: " + rows + "x" + columns);
        System.out.println();

        System.out.print("       ");
        for (int c = 0; c < columns; c++) {
            System.out.printf("Col %-8d", c + 1);
        }
        System.out.println();

        for (int r = 0; r < rows; r++) {
            System.out.printf("Row %-2d ", r + 1);
            for (int c = 0; c < columns; c++) {
                String label = (seats[r][c] == null) ? "[EMPTY]" : "[" + seats[r][c].getRollNumber() + "]";
                System.out.printf("%-12s", label);
            }
            System.out.println();
        }
    }

    @Override
    public String generateSummary() {
        return "Hall ID: " + hallId + " | Name: " + hallName + " | Size: " + rows + "x" + columns
                + " | Capacity: " + capacity + " | Occupied: " + occupiedCount;
    }
}
