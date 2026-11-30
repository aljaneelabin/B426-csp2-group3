package com.joysistvi.employeemanagement.view;

import com.joysistvi.employeemanagement.model.Leave;
import com.joysistvi.employeemanagement.service.LeaveService;
import com.joysistvi.employeemanagement.service.LeaveServiceImpl;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import com.joysistvi.employeemanagement.view.ConsoleUtil;

public class LeaveView {
    private final LeaveService leaveService;
    private final Scanner scanner;

    public LeaveView(LeaveService leaveService, Scanner scanner) {
        this.leaveService = leaveService;
        this.scanner = scanner;
    }

    public void showMenu() {
        while (true) {
            ConsoleUtil.printHeader("LEAVE MENU");
            System.out.println("1. File Leave Request");
            System.out.println("2. View All Leave Requests");
            System.out.println("3. View Leave Requests by Employee ID");
            System.out.println("4. Approve Leave Request");
            System.out.println("5. Reject Leave Request");
            System.out.println("6. Edit Pending Leave Request");
            System.out.println("7. Search Leave Requests by Employee Name");
            System.out.println("8. Archive Leave Request");
            System.out.println("9. View Archived Leave Requests");
            System.out.println("10. Delete Archived Leave Request");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleFileLeave();
                case "2" -> printLeaves(leaveService.getAllLeaves());
                case "3" -> handleViewByEmployee();
                case "4" -> handleReviewLeave(true);
                case "5" -> handleReviewLeave(false);
                case "6" -> handleEditLeave();
                case "7" -> handleSearchByName();
                case "8" -> handleArchiveLeave();
                case "9" -> printLeaves(leaveService.getArchivedLeaves());
                case "10" -> handleDeleteArchivedLeave();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void handleFileLeave() {
        try {
            System.out.print("Enter Employee ID: ");
            int empId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Leave Type (e.g., Sick, Vacation, Emergency): ");
            String type = scanner.nextLine().trim();

            System.out.print("Start Date (YYYY-MM-DD): ");
            LocalDate start = LocalDate.parse(scanner.nextLine().trim());

            System.out.print("End Date (YYYY-MM-DD): ");
            LocalDate end = LocalDate.parse(scanner.nextLine().trim());

            System.out.print("Reason: ");
            String reason = scanner.nextLine().trim();

            System.out.println(leaveService.fileLeave(empId, type, start, end, reason));
        } catch (NumberFormatException e) {
            System.out.println("Invalid Employee ID.");
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use YYYY-MM-DD.");
        }
    }

    private void handleViewByEmployee() {
        try {
            System.out.print("Enter Employee ID: ");
            int empId = Integer.parseInt(scanner.nextLine().trim());
            printLeaves(leaveService.getLeavesByEmployee(empId));
        } catch (NumberFormatException e) {
            System.out.println("Invalid Employee ID.");
        }

    }

    private void handleReviewLeave(boolean approve) {
        List<Leave> pending = leaveService.getPendingLeaves();
        if (pending.isEmpty()) {
            System.out.println("No pending leave requests.");
            return;
        }
        printLeaves(pending);

        try {
            System.out.print("Enter Leave ID to " + (approve ? "approve" : "reject") + ": ");
            int leaveId = Integer.parseInt(scanner.nextLine().trim());

            if (approve) {
                System.out.println(leaveService.approveLeave(leaveId));
            } else {
                System.out.println(leaveService.rejectLeave(leaveId));
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid Leave ID.");
        }
    }

    private void handleEditLeave() {
        List<Leave> pending = leaveService.getPendingLeaves();
        if (pending.isEmpty()) {
            System.out.println("No pending leave requests to edit.");
            return;
        }
        printLeaves(pending);

        try {
            System.out.print("Enter Leave ID to edit: ");
            int leaveId = Integer.parseInt(scanner.nextLine().trim());

            Leave current = findById(pending, leaveId);
            if (current == null) {
                System.out.println("That Leave ID is not in the pending list.");
                return;
            }

            System.out.print("Leave Type [" + current.getLeaveType() + "]: ");
            String type = scanner.nextLine().trim();
            if (type.isEmpty()) {
                type = current.getLeaveType();
            }

            System.out.print("Start Date [" + current.getStartDate() + "]: ");
            String startText = scanner.nextLine().trim();
            LocalDate start = startText.isEmpty() ? current.getStartDate() : LocalDate.parse(startText);

            System.out.print("End Date [" + current.getEndDate() + "]: ");
            String endText = scanner.nextLine().trim();
            LocalDate end = endText.isEmpty() ? current.getEndDate() : LocalDate.parse(endText);

            System.out.print("Reason [" + current.getReason() + "]: ");
            String reason = scanner.nextLine().trim();
            if (reason.isEmpty()) {
                reason = current.getReason();
            }

            System.out.println(leaveService.updateLeave(leaveId, type, start, end, reason));
        } catch (NumberFormatException e) {
            System.out.println("Invalid Leave ID.");
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use YYYY-MM-DD.");
        }
    }

    private void handleSearchByName() {
        System.out.print("Enter employee name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        printLeaves(leaveService.searchLeavesByEmployeeName(name));
    }

    private void handleArchiveLeave() {
        List<Leave> leaves = leaveService.getAllLeaves();
        if (leaves.isEmpty()) {
            System.out.println("No leave records to archive.");
            return;
        }
        printLeaves(leaves);

        try {
            System.out.print("Enter Leave ID to archive: ");
            int leaveId = Integer.parseInt(scanner.nextLine().trim());
            System.out.println(leaveService.archiveLeave(leaveId));
        } catch (NumberFormatException e) {
            System.out.println("Invalid Leave ID.");
        }
    }

    private void handleDeleteArchivedLeave() {
        List<Leave> archived = leaveService.getArchivedLeaves();
        if (archived.isEmpty()) {
            System.out.println("No archived leave requests.");
            return;
        }
        printLeaves(archived);

        try {
            System.out.print("Enter Leave ID to delete permanently: ");
            int leaveId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("This cannot be undone. Type YES to confirm: ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("YES")) {
                System.out.println("Cancelled.");
                return;
            }
            System.out.println(leaveService.deleteArchivedLeave(leaveId));
        } catch (NumberFormatException e) {
            System.out.println("Invalid Leave ID.");
        }
    }

    private Leave findById(List<Leave> leaves, int leaveId) {
        for (Leave l : leaves) {
            if (l.getId() == leaveId) {
                return l;
            }
        }
        return null;
    }

    private void printLeaves(List<Leave> leaves) {
        ConsoleUtil.printHeader("Leave Records");

        if (leaves.isEmpty()) {
            System.out.println("No leave records found.");
            return;
        }

        ConsoleUtil.printDivider();

        System.out.printf(
                "%-4s | %-6s | %-18s | %-10s | %-10s | %-10s | %-5s | %-10s | %s%n",
                "ID", "EmpID", "Employee", "Type",
                "Start", "End", "Days", "Status", "Reason"
        );

        ConsoleUtil.printDivider();

        for (Leave l : leaves) {
            System.out.printf(
                    "%-4d | %-6d | %-18s | %-10s | %-10s | %-10s | %-5d | %-10s | %s%n",
                    l.getId(),
                    l.getEmployeeId(),
                    l.getEmployeeName(),
                    l.getLeaveType(),
                    l.getStartDate(),
                    l.getEndDate(),
                    l.getDays(),
                    l.getStatus(),
                    l.getReason()
            );
        }

        ConsoleUtil.printDivider();
    }

}