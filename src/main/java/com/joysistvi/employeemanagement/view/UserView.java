package com.joysistvi.employeemanagement.view;

import com.joysistvi.employeemanagement.model.User;
import com.joysistvi.employeemanagement.repository.UserRepositoryImpl;
import com.joysistvi.employeemanagement.service.UserService;
import com.joysistvi.employeemanagement.service.UserServiceImpl;

import java.util.List;
import java.util.Scanner;

public class UserView {
    private final UserService service;
    private final Scanner scanner;

    public UserView(UserService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public UserView(UserService service) {
        this(service, new Scanner(System.in));
    }


    public void showMenu() {
        while (true) {
            ConsoleUtil.clearScreen();
            System.out.println("\n================ USER & ROLE MANAGEMENT ================");
            System.out.println("1. List Active User Accounts");
            System.out.println("2. Create User Account");
            System.out.println("3. Update User Role");
            System.out.println("4. Reset User Password");
            System.out.println("5. Archive User Account");
            System.out.println("6. View & Restore Archived Accounts");
            System.out.println("0. Back");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        listActiveUsers();
                        break;
                    case "2":
                        createUserAccount();
                        break;
                    case "3":
                        updateUserRole();
                        break;
                    case "4":
                        resetUserPassword();
                        break;
                    case "5":
                        archiveUserAccount();
                        break;
                    case "6":
                        restoreArchivedAccount();
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Invalid option. Please enter 0-6.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }

            ConsoleUtil.pause(scanner);
        }
    }

    private boolean listActiveUsers() {
        return renderUserTable(service.getActiveUsers(), "No active user accounts found.");
    }

    private boolean listArchivedUsers() {
        return renderUserTable(service.getArchivedUsers(), "No archived user accounts found.");
    }

    private boolean renderUserTable(List<User> users, String emptyMessage) {
        if (users.isEmpty()) {
            System.out.println(emptyMessage);
            return false;
        }
        System.out.println("\n------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-20s | %-12s | %-15s | %-12s | %-10s%n",
                "ID", "Username", "Password", "Role", "Employee ID", "Status");
        System.out.println("------------------------------------------------------------------------------------");
        for (User u : users) {
            String empDisplay = (u.getEmployeeId() > 0) ? String.valueOf(u.getEmployeeId()) : "N/A";
            String statusDisplay = u.isArchived() ? "Archived" : "Active";
            System.out.printf("%-6d | %-20s | %-12s | %-15s | %-12s | %-10s%n",
                    u.getUserId(), u.getUsername(), "********", u.getRole(), empDisplay, statusDisplay);
        }
        System.out.println("------------------------------------------------------------------------------------");
        return true;
    }

    private void createUserAccount() {
        System.out.println("(Type 'cancel' at any prompt to return to the menu)");

        String username;
        while (true) {
            System.out.print("Enter Username: ");
            username = scanner.nextLine().trim();
            if (username.equalsIgnoreCase("cancel")) {
                System.out.println("Action cancelled.");
                return;
            }
            if (username.isEmpty()) {
                System.out.println("Error: Username cannot be empty.");
                continue;
            }
            if (service.isUsernameTaken(username)) {
                System.out.println("Error: Username '" + username + "' is already taken.");
                continue;
            }
            break;
        }

        String password = promptValidPassword("Enter Password (min 4 characters): ");
        if (password == null) return;

        String role = promptValidRole();
        if (role == null) return;

        while (true) {
            System.out.print("Enter Employee ID (leave blank or 0 if system account): ");
            String empInput = scanner.nextLine().trim();
            if (empInput.equalsIgnoreCase("cancel")) {
                System.out.println("Action cancelled.");
                return;
            }

            int employeeId = 0;
            if (!empInput.isEmpty()) {
                try {
                    employeeId = Integer.parseInt(empInput);
                    if (employeeId < 0) {
                        System.out.println("Error: Employee ID cannot be negative.");
                        continue;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Error: Please enter a valid numeric Employee ID or leave blank.");
                    continue;
                }
            }

            try {
                service.createUser(employeeId, username, password, role);
                System.out.println("User account '" + username + "' (" + role + ") created successfully!");
                return;
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void updateUserRole() {
        if (!listActiveUsers()) return;
        System.out.println("(Type 'cancel' at any prompt to return to the menu)");

        User target = promptUserByArchiveState("Enter User ID to update role: ", false);
        if (target == null) return;

        System.out.println("Current Role for '" + target.getUsername() + "': " + target.getRole());
        String newRole = promptValidRole();
        if (newRole == null) return;

        service.updateUserRole(target.getUserId(), newRole);
        System.out.println("Role updated to '" + newRole + "' for user '" + target.getUsername() + "'.");
    }

    private void resetUserPassword() {
        if (!listActiveUsers()) return;
        System.out.println("(Type 'cancel' at any prompt to return to the menu)");

        User target = promptUserByArchiveState("Enter User ID to reset password: ", false);
        if (target == null) return;

        String newPassword = promptValidPassword("Enter New Password (min 4 characters): ");
        if (newPassword == null) return;

        service.resetPassword(target.getUserId(), newPassword);
        System.out.println("Password reset successfully for user '" + target.getUsername() + "'.");
    }

    private void archiveUserAccount() {
        if (!listActiveUsers()) return;
        System.out.println("(Type 'cancel' at any prompt to return to the menu)");

        User target = promptUserByArchiveState("Enter User ID to archive: ", false);
        if (target == null) return;

        while (true) {
            System.out.print("Are you sure you want to archive user '" + target.getUsername() + "'? (y/n): ");
            String confirm = scanner.nextLine().trim();
            if (confirm.equalsIgnoreCase("y")) {
                service.archiveUser(target.getUserId());
                System.out.println("User account '" + target.getUsername() + "' archived successfully!");
                return;
            } else if (confirm.equalsIgnoreCase("n") || confirm.equalsIgnoreCase("cancel")) {
                System.out.println("Archive cancelled.");
                return;
            } else {
                System.out.println("Error: Please enter 'y' or 'n'.");
            }
        }
    }

    private void restoreArchivedAccount() {
        if (!listArchivedUsers()) return;
        System.out.println("(Type 'cancel' at any prompt to return to the menu)");

        User target = promptUserByArchiveState("Enter User ID to restore: ", true);
        if (target == null) return;

        while (true) {
            System.out.print("Restore user account '" + target.getUsername() + "'? (y/n): ");
            String confirm = scanner.nextLine().trim();
            if (confirm.equalsIgnoreCase("y")) {
                service.restoreUser(target.getUserId());
                System.out.println("User account '" + target.getUsername() + "' restored to Active!");
                return;
            } else if (confirm.equalsIgnoreCase("n") || confirm.equalsIgnoreCase("cancel")) {
                System.out.println("Restore cancelled.");
                return;
            } else {
                System.out.println("Error: Please enter 'y' or 'n'.");
            }
        }
    }

    private User promptUserByArchiveState(String promptMessage, boolean expectedArchived) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("cancel")) {
                System.out.println("Action cancelled.");
                return null;
            }
            try {
                int id = Integer.parseInt(input);
                User user = service.getUserById(id);
                if (expectedArchived && !user.isArchived()) {
                    System.out.println("Error: User ID " + id + " is not archived.");
                    continue;
                }
                if (!expectedArchived && user.isArchived()) {
                    System.out.println("Error: User ID " + id + " is archived. Restore it first.");
                    continue;
                }
                return user;
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid numeric User ID.");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private String promptValidPassword(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);
            String password = scanner.nextLine();
            if (password.trim().equalsIgnoreCase("cancel")) {
                System.out.println("Action cancelled.");
                return null;
            }
            if (password.trim().length() < 4) {
                System.out.println("Error: Password must be at least 4 characters.");
                continue;
            }
            return password;
        }
    }

    private String promptValidRole() {
        while (true) {
            System.out.println("Select Role: [1] Employee  [2] HR Staff  [3] Admin");
            System.out.print("Enter choice (1-3 or role name): ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("cancel")) {
                System.out.println("Action cancelled.");
                return null;
            }
            switch (input.toLowerCase()) {
                case "1":
                case "employee":
                    return "Employee";
                case "2":
                case "hr staff":
                case "hr":
                    return "HR Staff";
                case "3":
                case "admin":
                    return "Admin";
                default:
                    System.out.println("Error: Invalid role. Choose 1 (Employee), 2 (HR Staff), or 3 (Admin).");
            }
        }
    }

}
