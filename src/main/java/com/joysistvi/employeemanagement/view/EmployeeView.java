package com.joysistvi.employeemanagement.view;

import com.joysistvi.employeemanagement.model.Employee;
import com.joysistvi.employeemanagement.service.EmployeeService;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class EmployeeView {
    private static final int WIDTH = 76;
    private static final int PAGE_SIZE = 10;
    private static final int DEFAULT_LEAVE_CREDITS = 10;
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";


    private interface Check {
        String error(String input);
    }

    // Thrown when the user types 'cancel' at a prompt, so we can leave the whole form at once.
    private static class CancelledException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        CancelledException() {
            super(null, null, false, false);
        }
    }

    private final EmployeeService service;
    private final Scanner scanner;

    public EmployeeView(EmployeeService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public EmployeeView(EmployeeService service) {
        this(service, new Scanner(System.in));
    }

    public void showMenu() {
        int page = 1;

        while (true) {
            ConsoleUtil.clearScreen();

            List<Employee> employees = service.getAllEmployees();
            int totalPages = Math.max(1, (int) Math.ceil(employees.size() / (double) PAGE_SIZE));
            page = Math.min(Math.max(page, 1), totalPages);

            banner("EMPLOYEES", "Page " + page + " of " + totalPages + "  |  " + employees.size() + " records");
            int from = (page - 1) * PAGE_SIZE;
            int to = Math.min(from + PAGE_SIZE, employees.size());
            printTable(employees.subList(from, to));

            System.out.println();
            System.out.println("  [A]dd  [V]iew  [E]dit  [D]Archive  [S]earch" + (totalPages > 1 ? "  [N]ext  [P]rev" : "") + "  [B]ack");
            System.out.println();
            String choice = ask("  Select option: ").toLowerCase();

            try {
                switch (choice) {
                    case "a" -> {
                        addEmployee();
                        ConsoleUtil.pause(scanner);
                    }
                    case "v" -> {
                        viewEmployee();
                        ConsoleUtil.pause(scanner);
                    }
                    case "e" -> {
                        editEmployee();
                        ConsoleUtil.pause(scanner);
                    }
                    case "d" -> {
                        archiveEmployee();
                        ConsoleUtil.pause(scanner);
                    }
                    case "s" -> {
                        searchEmployees();
                        ConsoleUtil.pause(scanner);
                    }
                    case "n" -> page++;
                    case "p" -> page--;
                    case "b" -> {
                        return;
                    }
                    default -> {
                        System.out.println("  Invalid option. Please try again.");
                        ConsoleUtil.pause(scanner);
                    }
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (RuntimeException e) {
                System.out.println("\n  Error: " + e.getMessage());
                ConsoleUtil.pause(scanner);
            }
        }
    }

    private void addEmployee() {
        ConsoleUtil.clearScreen();
        banner("ADD EMPLOYEE", null);
        System.out.println("  (Type 'cancel' at any prompt to return to the menu)");
        System.out.println("  Press Enter to skip optional fields.\n");

        Employee employee;
        try {
            employee = readEmployee(null);
        } catch (CancelledException e) {
            System.out.println("\n  Action cancelled. Nothing was saved.");
            return;
        }

        if (confirm("\n  Save this employee? [Y/N]: ")) {
            service.addEmployee(employee);
            System.out.println("\n  Employee saved successfully.");
        } else {
            System.out.println("\n  Cancelled. Nothing was saved.");
        }
    }

    private void viewEmployee() {
        int id = promptId("  Employee ID to view");
        if (id < 0) {
            return;
        }
        showProfile(service.getEmployeeById(id), "EMPLOYEE DETAILS");
    }

    private void editEmployee() {
        int id = promptId("  Employee ID to edit");
        if (id < 0) {
            return;
        }
        Employee current = service.getEmployeeById(id);

        ConsoleUtil.clearScreen();
        banner("EDIT EMPLOYEE", "Employee ID " + current.getId());
        System.out.println("  (Type 'cancel' at any prompt to return to the menu)");
        System.out.println("  Press Enter to keep the value in [brackets].\n");

        Employee updated;
        try {
            updated = readEmployee(current);
        } catch (CancelledException e) {
            System.out.println("\n  Action cancelled. Nothing was changed.");
            return;
        }

        if (confirm("\n  Save changes? [Y/N]: ")) {
            service.updateEmployee(updated);
            System.out.println("\n  Employee updated successfully.");
        } else {
            System.out.println("\n  Cancelled. Nothing was changed.");
        }
    }

    private void archiveEmployee() {
        int id = promptId("  Employee ID to archive");
        if (id < 0) {
            return;
        }
        Employee employee = service.getEmployeeById(id);

        if (confirm("\n  Archive " + displayName(employee) + "? [Y/N]: ")) {
            service.archiveEmployee(id);
            System.out.println("\n  Employee archived successfully.");
        } else {
            System.out.println("\n  Cancelled. Nothing was archived.");
        }
    }

    private void searchEmployees() {
        String keyword = ask("  Enter name to search (blank to cancel): ");
        if (keyword.isEmpty()) {
            return;
        }

        List<Employee> matches = service.searchEmployeesByName(keyword);

        ConsoleUtil.clearScreen();
        banner("SEARCH EMPLOYEES", "Keyword: " + ConsoleUtil.truncate(keyword, 40) + "  |  " + matches.size() + " found");
        printTable(matches);
    }


    public void showProfile(Employee employee, String title) {
        banner(title, null);
        row("Employee ID", String.valueOf(employee.getId()));
        row("Name", employee.getFullName());
        row("Birthday", String.valueOf(employee.getBirthday()));
        row("Contact number", employee.getContactNumber());
        row("Email", employee.getEmail());
        row("Address", employee.getAddress());
        row("Department", nameOrId(employee.getDepartmentName(), employee.getDepartmentId()));
        row("Position", nameOrId(employee.getPositionName(), employee.getPositionId()));
        row("Hire date", String.valueOf(employee.getHireDate()));
        row("Status", employee.getEmploymentStatus());
        row("Leave credits", String.valueOf(employee.getLeaveCredits()));
    }


    private Employee readEmployee(Employee base) {
        boolean edit = base != null;

        String firstName = field("First name", edit ? base.getFirstName() : null, true, null);
        String middleName = field("Middle name", edit && !isBlank(base.getMiddleName()) ? base.getMiddleName() : null, false, null);
        String lastName = field("Last name", edit ? base.getLastName() : null, true, null);

        LocalDate birthday = LocalDate.parse(field("Birthday", edit ? base.getBirthday().toString() : null, true, this::checkBirthday));
        String contact = field("Contact number", edit ? base.getContactNumber() : null, true, this::checkPhone);
        String email = field("Email", edit ? base.getEmail() : null, true, this::checkEmail);
        LocalDate hireDate = LocalDate.parse(field("Hire date", edit ? base.getHireDate().toString() : null, true,
                in -> checkHireDate(in, birthday)));
        int departmentId = Integer.parseInt(field("Department ID", edit ? String.valueOf(base.getDepartmentId()) : null, true, this::checkPositiveInt));
        int positionId = Integer.parseInt(field("Position ID", edit ? String.valueOf(base.getPositionId()) : null, true, this::checkPositiveInt));
        String address = field("Address", edit ? base.getAddress() : null, true, null);
        String status = field("Status", edit ? base.getEmploymentStatus() : null, true, null);
        int credits = Integer.parseInt(field("Leave credits",
                String.valueOf(edit ? base.getLeaveCredits() : DEFAULT_LEAVE_CREDITS), true, this::checkNonNegativeInt));

        String middle = middleName.isEmpty() ? null : middleName;

        if (!edit) {
            return new Employee(0, firstName, middle, lastName, birthday, contact, email, hireDate,
                    departmentId, positionId, address, status, credits, false);
        }

        base.setFirstName(firstName);
        base.setMiddleName(middle);
        base.setLastName(lastName);
        base.setBirthday(birthday);
        base.setContactNumber(contact);
        base.setEmail(email);
        base.setHireDate(hireDate);
        base.setDepartmentId(departmentId);
        base.setPositionId(positionId);
        base.setAddress(address);
        base.setEmploymentStatus(status);
        base.setLeaveCredits(credits);
        return base;
    }


    private String field(String label, String current, boolean required, Check check) {
        while (true) {
            String prompt = current == null
                    ? String.format("  %-16s: ", label)
                    : String.format("  %-16s[%s]: ", label, current);
            String input = ask(prompt);

            if (input.equalsIgnoreCase("cancel")) {
                throw new CancelledException();
            }

            if (input.isEmpty()) {
                if (current != null) {
                    return current;
                }
                if (!required) {
                    return "";
                }
                System.out.println("  This field cannot be empty. Please try again.");
                continue;
            }

            String error = check == null ? null : check.error(input);
            if (error == null) {
                return input;
            }
            System.out.println("  " + error);
        }
    }


    private String checkBirthday(String input) {
        try {
            if (LocalDate.parse(input).isAfter(LocalDate.now())) {
                return "Birthday cannot be in the future.";
            }
            return null;
        } catch (DateTimeException e) {
            return "Invalid date. Please use YYYY-MM-DD.";
        }
    }

    private String checkHireDate(String input, LocalDate birthday) {
        try {
            LocalDate hireDate = LocalDate.parse(input);
            if (hireDate.isAfter(LocalDate.now())) {
                return "Hire date cannot be in the future.";
            }
            if (hireDate.isBefore(birthday)) {
                return "Hire date cannot be earlier than the birthday.";
            }
            return null;
        } catch (DateTimeException e) {
            return "Invalid date. Please use YYYY-MM-DD.";
        }
    }

    private String checkPhone(String input) {
        return input.matches("^09\\d{9}$") ? null : "Invalid contact number. Enter 11 digits starting with 09.";
    }

    private String checkEmail(String input) {
        return input.matches(EMAIL_REGEX) ? null : "Invalid email format. Please enter a valid email.";
    }

    private String checkPositiveInt(String input) {
        try {
            return Integer.parseInt(input) > 0 ? null : "Please enter a number greater than zero.";
        } catch (NumberFormatException e) {
            return "Invalid input. Please enter a valid number.";
        }
    }

    private String checkNonNegativeInt(String input) {
        try {
            return Integer.parseInt(input) >= 0 ? null : "Leave credits cannot be negative.";
        } catch (NumberFormatException e) {
            return "Invalid input. Please enter a valid number.";
        }
    }


    private void banner(String title, String subtitle) {
        String line = "+" + "=".repeat(WIDTH) + "+";
        System.out.println();
        System.out.println(line);
        System.out.println("|" + center(title) + "|");
        if (subtitle != null) {
            System.out.println("|" + center(subtitle) + "|");
        }
        System.out.println(line);
        System.out.println();
    }

    private String center(String text) {
        String t = ConsoleUtil.truncate(text, WIDTH);
        int pad = WIDTH - t.length();
        int left = pad / 2;
        return " ".repeat(left) + t + " ".repeat(pad - left);
    }

    private void row(String label, String value) {
        System.out.printf("  %-16s: %s%n", label, value == null ? "" : value);
    }

    private void printTable(List<Employee> employees) {
        String rule = "  " + "-".repeat(WIDTH - 4);

        System.out.printf("  %4s  %-20s%-18s%-14s%-8s%5s%n", "ID", "Name", "Department", "Position", "Status", "Leave");
        System.out.println(rule);

        if (employees.isEmpty()) {
            System.out.println("  No employees found.");
        }
        for (Employee e : employees) {
            System.out.printf("  %4d  %-20s%-18s%-14s%-8s%5d%n",
                    e.getId(),
                    ConsoleUtil.truncate(displayName(e), 19),
                    ConsoleUtil.truncate(nameOrId(e.getDepartmentName(), e.getDepartmentId()), 17),
                    ConsoleUtil.truncate(nameOrId(e.getPositionName(), e.getPositionId()), 13),
                    ConsoleUtil.truncate(e.getEmploymentStatus(), 7),
                    e.getLeaveCredits());
        }
        System.out.println(rule);
    }


    private String displayName(Employee e) {
        String middle = isBlank(e.getMiddleName()) ? "" : e.getMiddleName().trim().charAt(0) + ". ";
        return e.getFirstName() + " " + middle + e.getLastName();
    }

    private String nameOrId(String name, int id) {
        return isBlank(name) ? "ID " + id : name;
    }

    private boolean isBlank(String text) {
        return text == null || text.isBlank();
    }


    private String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private boolean confirm(String prompt) {
        while (true) {
            String answer = ask(prompt);
            if (answer.equalsIgnoreCase("y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("n") || answer.equalsIgnoreCase("cancel")) {
                return false;
            }
            System.out.println("  Please enter Y or N.");
        }
    }


    private int promptId(String label) {
        while (true) {
            String input = ask(label + " (blank to cancel): ");
            if (input.isEmpty()) {
                return -1;
            }
            String error = checkPositiveInt(input);
            if (error == null) {
                return Integer.parseInt(input);
            }
            System.out.println("  " + error);
        }

    }
}