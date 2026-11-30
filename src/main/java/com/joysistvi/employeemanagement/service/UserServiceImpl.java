package com.joysistvi.employeemanagement.service;

import com.joysistvi.employeemanagement.config.DbConnection;
import com.joysistvi.employeemanagement.model.User;
import com.joysistvi.employeemanagement.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public class UserServiceImpl implements UserService {
    private static final List<String> VALID_ROLES = Arrays.asList("Employee", "HR Staff", "Admin");
    private final UserRepository repository;

    public UserServiceImpl(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        try {
            User user = repository.findByUsername(username.trim());
            if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
                throw new IllegalArgumentException("Invalid username or password.");
            }
            if (user.isArchived()) {
                throw new IllegalStateException("This account is archived. Contact an Admin to restore it.");
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public void createUser(int employeeId, String username, String password, String role) {
        if (employeeId < 0) {
            throw new IllegalArgumentException("Employee ID cannot be negative.");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (password == null || password.trim().length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        String normalizedRole = normalizeRole(role);

        try {
            String cleanUsername = username.trim();
            if (repository.existsByUsername(cleanUsername)) {
                throw new IllegalArgumentException("Username '" + cleanUsername + "' is already taken.");
            }
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
            repository.save(new User(0, cleanUsername, hashedPassword, normalizedRole, employeeId, false));
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public List<User> getAllUsers() {
        try {
            return repository.findAll();
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public List<User> getActiveUsers() {
        try {
            return repository.findByArchived(false);
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public List<User> getArchivedUsers() {
        try {
            return repository.findByArchived(true);
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public User getUserById(int userId) {
        try {
            User user = repository.findById(userId);
            if (user == null) {
                throw new IllegalArgumentException("User ID " + userId + " not found.");
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public boolean isUsernameTaken(String username) {
        try {
            return repository.existsByUsername(username.trim());
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public void updateUserRole(int userId, String newRole) {
        String normalizedRole = normalizeRole(newRole);
        try {
            User existing = repository.findById(userId);
            if (existing == null) {
                throw new IllegalArgumentException("User ID " + userId + " not found.");
            }
            if (existing.isArchived()) {
                throw new IllegalStateException("Cannot update role of an archived user. Restore the account first.");
            }
            repository.updateRole(userId, normalizedRole);
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public void resetPassword(int userId, String newPassword) {
        if (newPassword == null || newPassword.trim().length() < 4) {
            throw new IllegalArgumentException("New password must be at least 4 characters.");
        }
        try {
            User existing = repository.findById(userId);
            if (existing == null) {
                throw new IllegalArgumentException("User ID " + userId + " not found.");
            }
            if (existing.isArchived()) {
                throw new IllegalStateException("Cannot reset password of an archived user. Restore the account first.");
            }
            String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            repository.updatePassword(userId, hashedPassword);
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public void archiveUser(int userId) {
        try {
            User existing = repository.findById(userId);
            if (existing == null) {
                throw new IllegalArgumentException("User ID " + userId + " not found.");
            }
            if (existing.isArchived()) {
                throw new IllegalStateException("User '" + existing.getUsername() + "' is already archived.");
            }
            repository.updateArchivedStatus(userId, true);
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public void restoreUser(int userId) {
        try {
            User existing = repository.findById(userId);
            if (existing == null) {
                throw new IllegalArgumentException("User ID " + userId + " not found.");
            }
            if (!existing.isArchived()) {
                throw new IllegalStateException("User '" + existing.getUsername() + "' is already active.");
            }
            repository.updateArchivedStatus(userId, false);
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    private String normalizeRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role cannot be empty.");
        }
        for (String valid : VALID_ROLES) {
            if (valid.equalsIgnoreCase(role.trim())) {
                return valid;
            }
        }
        throw new IllegalArgumentException("Invalid role. Allowed roles: Employee, HR Staff, Admin.");
    }
}
