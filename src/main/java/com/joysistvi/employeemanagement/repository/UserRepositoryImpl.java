package com.joysistvi.employeemanagement.repository;

import com.joysistvi.employeemanagement.config.DbConnection;
import com.joysistvi.employeemanagement.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepositoryImpl implements UserRepository {

    private final DbConnection dbConnection = new DbConnection();

    @Override
    public boolean save(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password, role, employee_id, is_archived) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.connect();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setString(1, user.getUsername());
            preparedStatement.setString(2, user.getPassword());
            preparedStatement.setString(3, user.getRole());
            if (user.getEmployeeId() <= 0) {
                preparedStatement.setNull(4, Types.INTEGER);
            } else {
                preparedStatement.setInt(4, user.getEmployeeId());
            }
            preparedStatement.setBoolean(5, user.isArchived());
            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT user_id, username, password, role, employee_id, is_archived FROM users ORDER BY user_id ASC";
        try (Connection conn = dbConnection.connect();
             PreparedStatement preparedStatement = conn.prepareStatement(sql);
             ResultSet resultStatement = preparedStatement.executeQuery()) {
            while (resultStatement.next()) {
                list.add(mapRow(resultStatement));
            }
        }
        return list;
    }

    @Override
    public List<User> findByArchived(boolean archived) throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT user_id, username, password, role, employee_id, is_archived "
                + "FROM users WHERE is_archived = ? ORDER BY user_id ASC";
        try (Connection conn = dbConnection.connect();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setBoolean(1, archived);
            try (ResultSet resultStatement = preparedStatement.executeQuery()) {
                while (resultStatement.next()) {
                    list.add(mapRow(resultStatement));
                }
            }
        }
        return list;
    }

    @Override
    public User findById(int userId) throws SQLException {
        String sql = "SELECT user_id, username, password, role, employee_id, is_archived FROM users WHERE user_id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            try (ResultSet resultStatement = preparedStatement.executeQuery()) {
                return resultStatement.next() ? mapRow(resultStatement) : null;
            }
        }
    }

    @Override
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password, role, employee_id, is_archived FROM users WHERE username = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setString(1, username.trim());
            try (ResultSet resultStatement = preparedStatement.executeQuery()) {
                return resultStatement.next() ? mapRow(resultStatement) : null;
            }
        }
    }

    @Override
    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = dbConnection.connect();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setString(1, username.trim());
            try (ResultSet resultStatement = preparedStatement.executeQuery()) {
                return resultStatement.next();
            }
        }
    }

    @Override
    public boolean updateRole(int userId, String role) throws SQLException {
        String sql = "UPDATE users SET role = ? WHERE user_id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setString(1, role);
            preparedStatement.setInt(2, userId);
            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updatePassword(int userId, String newPassword) throws SQLException {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setString(1, newPassword);
            preparedStatement.setInt(2, userId);
            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateArchivedStatus(int userId, boolean archived) throws SQLException {
        String sql = "UPDATE users SET is_archived = ? WHERE user_id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setBoolean(1, archived);
            preparedStatement.setInt(2, userId);
            return preparedStatement.executeUpdate() > 0;
        }
    }

    private User mapRow(ResultSet resultStatement) throws SQLException {
        return new User(
                resultStatement.getInt("user_id"),
                resultStatement.getString("username"),
                resultStatement.getString("password"),
                resultStatement.getString("role"),
                resultStatement.getInt("employee_id"),
                resultStatement.getBoolean("is_archived")
        );
    }
}
