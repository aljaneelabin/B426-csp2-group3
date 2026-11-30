package com.joysistvi.employeemanagement.view;

import com.joysistvi.employeemanagement.model.Attendance;
import com.joysistvi.employeemanagement.service.AttendanceService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class AttendanceView {

    /** Accepts 8:30 and 08:30. STRICT so values such as 24:00 or 08:75 are rejected. */
    private static final DateTimeFormatter TIME_INPUT =
            DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_DISPLAY = DateTimeFormatter.ofPattern("HH:mm");
    private static final String NO_TIME = "--:--";

    private final AttendanceService attendanceService;
    private final Scanner scanner;

    public AttendanceView(AttendanceService attendanceService, Scanner scanner) {
        this.attendanceService = attendanceService;
        this.scanner = scanner;
    }

    // ------------------------------------------------------------------
    // HR menu: works on any employee
    // ------------------------------------------------------------------

    public void showMenu() {
        while (true) {
            ConsoleUtil.clearScreen();
            ConsoleUtil.printHeader("ATTENDANCE MENU");
            System.out.println("1. Record Time-In");
            System.out.println("2. Record Time-Out");
            System.out.println("3. View All Attendance");
            System.out.println("4. View Attendance by Employee ID");
            System.out.println("5. Mark Absent");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleTimeIn();
                    case "2" -> handleTimeOut();
                    case "3" -> printAttendanceList(attendanceService.viewAllAttendance(), true);
                    case "4" -> handleViewByEmployee();
                    case "5" -> handleMarkAbsent();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (RuntimeException e) {
                System.out.println("\nSomething went wrong: " + e.getMessage());
            }

            ConsoleUtil.pause(scanner);
        }
    }

    private void handleTimeIn() {
        Integer empId = promptEmployeeId();
        if (empId == null) {
            return;
        }
        LocalDate date = promptDate();
        if (date == null) {
            return;
        }
        LocalTime timeIn = promptTime("Time-In");
        if (timeIn == null) {
            return;
        }

        System.out.println(attendanceService.recordTimeIn(empId, date, timeIn));
    }

    private void handleTimeOut() {
        Integer empId = promptEmployeeId();
        if (empId == null) {
            return;
        }
        LocalDate date = promptDate();
        if (date == null) {
            return;
        }
        LocalTime timeOut = promptTime("Time-Out");
        if (timeOut == null) {
            return;
        }

        System.out.println(attendanceService.recordTimeOut(empId, date, timeOut));
    }

    private void handleMarkAbsent() {
        Integer empId = promptEmployeeId();
        if (empId == null) {
            return;
        }
        LocalDate date = promptDate();
        if (date == null) {
            return;
        }

        System.out.println(attendanceService.markAbsent(empId, date));
    }

    private void handleViewByEmployee() {
        Integer empId = promptEmployeeId();
        if (empId != null) {
            printAttendanceList(attendanceService.viewAttendanceByEmployee(empId), true);
        }
    }

    // ------------------------------------------------------------------
    // Employee self-service: called from the Employee Dashboard in Main
    // ------------------------------------------------------------------

    /** Time in right now (today's date, current time). */
    public void timeIn(int employeeId) {
        System.out.println("\n" + attendanceService.clockIn(employeeId));
    }

    /** Time out right now (today's date, current time). */
    public void timeOut(int employeeId) {
        System.out.println("\n" + attendanceService.clockOut(employeeId));
    }

    /** The logged-in employee's own records, newest first. */
    public void showMyHistory(int employeeId) {
        printAttendanceList(attendanceService.viewAttendanceByEmployee(employeeId), false);
    }

    /** One line for the dashboard header: has the employee timed in / out today? */
    public void showTodayStatus(int employeeId) {
        String label = "Today (" + LocalDate.now() + "): ";
        try {
            System.out.println(label + describeToday(attendanceService.getTodayRecord(employeeId)));
        } catch (RuntimeException e) {
            System.out.println(label + "status unavailable (" + e.getMessage() + ")");
        }
    }

    private String describeToday(Attendance today) {
        if (today == null) {
            return "You have not timed in yet.";
        }
        if (today.getTimeIn() == null) {
            return "Marked " + today.getStatus() + " (no time-in recorded).";
        }

        String text = "Timed in at " + formatTime(today.getTimeIn()) + " (" + today.getStatus() + ")";
        if (today.getTimeOut() == null) {
            return text + ", not timed out yet.";
        }
        return text + ", timed out at " + formatTime(today.getTimeOut()) + ".";
    }

    // ------------------------------------------------------------------
    // Input helpers: each returns null (after telling the user why) on bad input
    // ------------------------------------------------------------------

    private Integer promptEmployeeId() {
        System.out.print("Enter Employee ID: ");
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Employee ID.");
            return null;
        }
    }

    /** Pressing Enter without typing anything means today. */
    private LocalDate promptDate() {
        System.out.print("Attendance Date (YYYY-MM-DD, or press Enter for today): ");
        String text = scanner.nextLine().trim();
        if (text.isEmpty()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use YYYY-MM-DD.");
            return null;
        }
    }

    private LocalTime promptTime(String label) {
        System.out.print(label + " (24-hour HH:mm, e.g. 08:30 or 17:00): ");
        try {
            return LocalTime.parse(scanner.nextLine().trim(), TIME_INPUT);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid time. Use 24-hour HH:mm, e.g. 08:30 or 17:00.");
            return null;
        }
    }

    // ------------------------------------------------------------------
    // Output helpers
    // ------------------------------------------------------------------

    /** HR sees the record ID, employee ID and name; an employee looking at their own history does not need them. */
    private void printAttendanceList(List<Attendance> list, boolean showEmployee) {
        ConsoleUtil.printHeader("Attendance Records");

        if (list.isEmpty()) {
            System.out.println("No attendance records found.");
            return;
        }

        String header = showEmployee
                ? String.format("%-4s | %-6s | %-18s | %-10s | %-7s | %-8s | %-8s | %s",
                "ID", "EmpID", "Employee", "Date", "Time-In", "Time-Out", "Worked", "Status")
                : String.format("%-10s | %-7s | %-8s | %-8s | %s",
                "Date", "Time-In", "Time-Out", "Worked", "Status");
        String divider = "-".repeat(header.length());

        System.out.println(divider);
        System.out.println(header);
        System.out.println(divider);

        for (Attendance a : list) {
            if (showEmployee) {
                System.out.printf("%-4d | %-6d | %-18s | %-10s | %-7s | %-8s | %-8s | %s%n",
                        a.getAttendanceId(),
                        a.getEmployeeId(),
                        ConsoleUtil.truncate(a.getEmployeeName(), 18),
                        a.getAttendanceDate(),
                        formatTimeOrDash(a.getTimeIn()),
                        formatTimeOrDash(a.getTimeOut()),
                        formatWorked(a),
                        a.getStatus());
            } else {
                System.out.printf("%-10s | %-7s | %-8s | %-8s | %s%n",
                        a.getAttendanceDate(),
                        formatTimeOrDash(a.getTimeIn()),
                        formatTimeOrDash(a.getTimeOut()),
                        formatWorked(a),
                        a.getStatus());
            }
        }

        System.out.println(divider);
    }

    private String formatTime(LocalTime time) {
        return time.format(TIME_DISPLAY);
    }

    /** A missing time (Absent row, or not timed out yet) shows as dashes instead of crashing or printing "null". */
    private String formatTimeOrDash(LocalTime time) {
        return time == null ? NO_TIME : formatTime(time);
    }

    private String formatWorked(Attendance a) {
        long minutes = a.getWorkedMinutes();
        if (minutes < 0) {
            return "--";
        }
        return (minutes / 60) + "h " + String.format("%02d", minutes % 60) + "m";
    }
}
