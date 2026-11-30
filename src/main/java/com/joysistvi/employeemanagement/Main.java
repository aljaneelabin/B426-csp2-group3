package com.joysistvi.employeemanagement;

import com.joysistvi.employeemanagement.config.DbConnection;
import com.joysistvi.employeemanagement.model.Attendance;
import com.joysistvi.employeemanagement.model.Employee;
import com.joysistvi.employeemanagement.model.Leave;
import com.joysistvi.employeemanagement.model.User;
import com.joysistvi.employeemanagement.repository.*;
import com.joysistvi.employeemanagement.service.*;
import com.joysistvi.employeemanagement.view.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.time.LocalTime;

public class Main {

    private final Scanner scanner;
    private final UserService userService;
    private final DepartmentView departmentView;
    private final PositionView positionView;
    private final AttendanceView attendanceView;
    private final LeaveView leaveView;
    private final UserView userView;
    private final EmployeeView employeeView;
    private final EmployeeRepository employeeRepository;
    private final LeaveService leaveService;
    private final AttendanceService attendanceService;

    public Main(Scanner scanner, UserService userService, DepartmentView departmentView, PositionView positionView,
                AttendanceView attendanceView, LeaveView leaveView, UserView userView, EmployeeView employeeView,
                EmployeeRepository employeeRepository, LeaveService leaveService, AttendanceService attendanceService) {
        this.scanner = scanner;
        this.userService = userService;
        this.departmentView = departmentView;
        this.positionView = positionView;
        this.attendanceView = attendanceView;
        this.leaveView = leaveView;
        this.userView = userView;
        this.employeeView = employeeView;
        this.employeeRepository = employeeRepository;
        this.leaveService = leaveService;
        this.attendanceService = attendanceService;
    }

    public static void main(String[] args) {
        DbConnection dbConnection = new DbConnection();
        Scanner scanner = new Scanner(System.in);


        DepartmentService departmentService = new DepartmentServiceImpl(new DepartmentRepositoryImpl());
        DepartmentView departmentView = new DepartmentView(departmentService, scanner);


        PositionService positionService = new PositionServiceImpl(new PositionRepositoryImpl());
        PositionView positionView = new PositionView(positionService, scanner);


        UserService userService = new UserServiceImpl(new UserRepositoryImpl());
        UserView userView = new UserView(userService, scanner);


        EmployeeRepository employeeRepository = new EmployeeRepositoryImpl(dbConnection);
        EmployeeService employeeService = new EmployeeServiceImpl(employeeRepository);
        EmployeeView employeeView = new EmployeeView(employeeService, scanner);

        AttendanceService attendanceService = new AttendanceServiceImpl(new AttendanceRepositoryImpl(dbConnection), employeeService);
        AttendanceView attendanceView = new AttendanceView(attendanceService, scanner);

        LeaveService leaveService = new LeaveServiceImpl(new LeaveRepositoryImpl(dbConnection), employeeRepository);
        LeaveView leaveView = new LeaveView(leaveService, scanner);

        Main app = new Main(scanner, userService, departmentView, positionView, attendanceView, leaveView,
                userView, employeeView, employeeRepository, leaveService, attendanceService);
        app.run();

        scanner.close();
    }

    public void run() {

        try {

            while (true) {
                User currentUser = showAuthMenuAndAuthenticate();
                if (currentUser == null) {
                    System.out.println("\nExiting Employee Management System. Goodbye!");
                    break;
                }

                System.out.println("\nWelcome, " + currentUser.getUsername() + " (" + currentUser.getRole() + ")!");
                pause();


                if ("Admin".equalsIgnoreCase(currentUser.getRole())) {
                    adminDashboard(currentUser);
                } else if ("HR Staff".equalsIgnoreCase(currentUser.getRole())) {
                    hrDashboard(currentUser);
                } else {
                    employeeDashboard(currentUser);
                }

                System.out.println("\nLogged out " + currentUser.getUsername() + ".");
                pause();
            }
        } catch (NoSuchElementException e) {

            System.out.println("\n\nInput closed. Exiting Employee Management System. Goodbye!");
        }
    }

    private void adminDashboard(User currentUser) {
        while (true) {
            clearScreen();
            ConsoleUtil.printHeader("Admin Dashboard");
            System.out.println("Logged in as: " + currentUser.getUsername() + "   Role: " + currentUser.getRole());
            System.out.println("1. User Accounts");
            System.out.println("0. Logout");

            int choice = promptForInt("Choice: ");
            try {
                switch (choice) {
                    case 1 -> userView.showMenu();
                    case 0 -> {
                        return;
                    }
                    default -> {
                        System.out.println("Invalid choice. Please try again.");
                        pause();
                    }
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (RuntimeException e) {
                System.out.println("\nSomething went wrong: " + e.getMessage());
                pause();
            }
        }
    }

    private void hrDashboard(User currentUser) {
        while (true) {
            clearScreen();
            ConsoleUtil.printHeader("HR Staff Dashboard");
            System.out.println("Logged in as: " + currentUser.getUsername() + "   Role: " + currentUser.getRole());
            System.out.println("1. Employees");
            System.out.println("2. Departments");
            System.out.println("3. Positions");
            System.out.println("4. Attendance");
            System.out.println("5. Leave Requests" + pendingLeaveLabel());
            System.out.println("0. Logout");

            int choice = promptForInt("Choice: ");
            try {
                switch (choice) {
                    case 1 -> employeeView.showMenu();
                    case 2 -> departmentView.showMenu();
                    case 3 -> positionView.showMenu();
                    case 4 -> attendanceView.showMenu();
                    case 5 -> leaveView.showMenu();
                    case 0 -> {
                        return;
                    }
                    default -> {
                        System.out.println("Invalid choice. Please try again.");
                        pause();
                    }
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (RuntimeException e) {
                System.out.println("\nSomething went wrong: " + e.getMessage());
                pause();
            }
        }
    }

    private void employeeDashboard(User currentUser) {
        int employeeId = currentUser.getEmployeeId();

        while (true) {
            clearScreen();
            ConsoleUtil.printHeader("Employee Dashboard");
            System.out.println("Logged in as: " + currentUser.getUsername() + "   Role: " + currentUser.getRole());
            System.out.println("1. My Profile");
            System.out.println("2. Time-In");
            System.out.println("3. Time-Out");
            System.out.println("4. My Attendance");
            System.out.println("5. Request Leave");
            System.out.println("6. My Leave Requests");
            System.out.println("0. Logout");

            int choice = promptForInt("Choice: ");
            try {
                if (choice == 0) {
                    return;
                }
                if (choice < 0 || choice > 6) {
                    System.out.println("Invalid choice. Please try again.");
                } else if (employeeId <= 0) {
                    System.out.println("\nThis account is not linked to an employee record. Ask an Admin to link it.");
                } else {
                    switch (choice) {
                        case 1 -> showMyProfile(employeeId);
                        case 2 -> employeeTimeIn(employeeId);
                        case 3 -> employeeTimeOut(employeeId);
                        case 4 -> showMyAttendance(employeeId);
                        case 5 -> requestLeave(employeeId);
                        case 6 -> showMyLeaves(employeeId);
                    }
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (RuntimeException e) {
                System.out.println("\nSomething went wrong: " + e.getMessage());
            }
            pause();
        }
    }

    private void showMyProfile(int employeeId) {
        Employee employee = employeeRepository.findEmployeeById(employeeId);
        if (employee == null) {
            System.out.println("\nEmployee record not found.");
            return;
        }
        employeeView.showProfile(employee, "MY PROFILE");
    }

    private void showMyAttendance(int employeeId) {
        List<Attendance> records = attendanceService.viewAttendanceByEmployee(employeeId);
        System.out.println("\n----- My Attendance -----");
        if (records.isEmpty()) {
            System.out.println("No attendance records found.");
            return;
        }
        System.out.printf("%-4s %-10s %-8s %-8s %-8s%n", "ID", "Date", "Time In", "Time Out", "Status");
        for (Attendance a : records) {
            String timeOut = a.getTimeOut() == 0 ? "--:--" : String.valueOf(a.getTimeOut());
            System.out.printf("%-4d %-10d %-8d %-8s %-8s%n",
                    a.getAttendanceId(), a.getAttendanceDate(), a.getTimeIn(), timeOut, a.getStatus());
        }
    }

    private void employeeTimeIn(int employeeId) {
        LocalDate today = LocalDate.now();
        LocalTime currentTime = LocalTime.now();

        int attendanceDate = Integer.parseInt(today.toString().replace("-", ""));
        int timeIn = currentTime.getHour() * 100 + currentTime.getMinute();

        System.out.println("\nRecording your Time-In...");
        System.out.println(attendanceService.recordTimeIn(employeeId, attendanceDate, timeIn));
    }

    private void employeeTimeOut(int employeeId) {
        LocalDate today = LocalDate.now();
        LocalTime currentTime = LocalTime.now();

        int attendanceDate = Integer.parseInt(today.toString().replace("-", ""));
        int timeOut = currentTime.getHour() * 100 + currentTime.getMinute();

        System.out.println("\nRecording your Time-Out...");
        System.out.println(attendanceService.recordTimeOut(employeeId, attendanceDate, timeOut));
    }

    private void requestLeave(int employeeId) {
        System.out.println("\n=== REQUEST LEAVE ===");
        String type = ConsoleUtil.promptForString(scanner, "Leave type (Sick / Vacation / Emergency): ").trim();

        try {
            LocalDate start = LocalDate.parse(ConsoleUtil.promptForString(scanner, "Start date (YYYY-MM-DD): ").trim());
            LocalDate end = LocalDate.parse(ConsoleUtil.promptForString(scanner, "End date (YYYY-MM-DD): ").trim());
            String reason = ConsoleUtil.promptForString(scanner, "Reason: ").trim();

            System.out.println("\n" + leaveService.fileLeave(employeeId, type, start, end, reason));
        } catch (DateTimeParseException e) {
            System.out.println("\nInvalid date format. Use YYYY-MM-DD.");
        }
    }

    private void showMyLeaves(int employeeId) {
        List<Leave> leaves = leaveService.getLeavesByEmployee(employeeId);
        System.out.println("\n----- My Leave Requests -----");
        if (leaves.isEmpty()) {
            System.out.println("No leave requests found.");
            return;
        }
        System.out.printf("%-4s %-16s %-10s %-10s %-5s %-9s%n", "ID", "Type", "Start", "End", "Days", "Status");
        for (Leave l : leaves) {
            System.out.printf("%-4d %-16s %-10s %-10s %-5d %-9s%n",
                    l.getId(), ConsoleUtil.truncate(l.getLeaveType(), 16), l.getStartDate(), l.getEndDate(),
                    l.getDays(), l.getStatus());
        }
    }

    private User showAuthMenuAndAuthenticate() {
        while (true) {
            clearScreen();
            System.out.println();
            System.out.println("************************************************************");
            System.out.println("*                                                          *");
            System.out.println("*                 EMPLOYEE MANAGEMENT SYSTEM               *");
            System.out.println("*                                                          *");
            System.out.println("*                         Welcome!                         *");
            System.out.println("*                                                          *");
            System.out.println("************************************************************");
            System.out.println();
            System.out.println("[1] Login");
            System.out.println("[0] Exit");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1:
                    clearScreen();

                    User loggedInUser = promptLogin();

                    if (loggedInUser != null) {
                        clearScreen();
                        return loggedInUser;
                    }
                    pause();
                    break;

                case 0:
                    return null;
                default:
                    System.out.println("Invalid option. Please try again.");
                    pause();
                    break;
            }
        }
    }

    private User promptLogin() {
        System.out.println("************************************************************");
        System.out.println("*                        LOGIN                             *");
        System.out.println("************************************************************");
        String username = ConsoleUtil.promptForString(scanner, "Enter username: ");
        String password = ConsoleUtil.promptForString(scanner, "Enter password: ");

        try {
            return userService.login(username, password);
        } catch (RuntimeException e) {
            System.out.println("\nLogin failed: " + e.getMessage());
            return null;
        }
    }

    private String pendingLeaveLabel() {
        try {
            int pending = leaveService.getPendingLeaves().size();
            return pending > 0 ? "   (" + pending + " pending)" : "";
        } catch (RuntimeException e) {
            return "";
        }
    }

    private int promptForInt(String promptMessage) {
        return ConsoleUtil.promptForInt(scanner, promptMessage);
    }

    private void pause() {
        ConsoleUtil.pause(scanner);
    }

    private void clearScreen() {
        ConsoleUtil.clearScreen();
    }
}
