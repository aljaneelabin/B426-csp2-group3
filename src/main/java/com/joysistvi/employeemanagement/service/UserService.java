package com.joysistvi.employeemanagement.service;

import com.joysistvi.employeemanagement.model.User;
import java.util.List;

public interface UserService {
    User login(String username, String password);
    void createUser(int employeeId, String username, String password, String role);
    List<User> getAllUsers();
    List<User> getActiveUsers();
    List<User> getArchivedUsers();
    User getUserById(int userId);
    boolean isUsernameTaken(String username);
    void updateUserRole(int userId, String newRole);
    void resetPassword(int userId, String newPassword);
    void archiveUser(int userId);
    void restoreUser(int userId);
}
