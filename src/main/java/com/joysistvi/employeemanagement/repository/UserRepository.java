package com.joysistvi.employeemanagement.repository;

import com.joysistvi.employeemanagement.model.User;
import java.sql.SQLException;
import java.util.List;

public interface UserRepository {
    boolean save(User user) throws SQLException;
    List<User> findAll() throws SQLException;
    List<User> findByArchived(boolean archived) throws SQLException;
    User findById(int userId) throws SQLException;
    User findByUsername(String username) throws SQLException;
    boolean existsByUsername(String username) throws SQLException;
    boolean updateRole(int userId, String role) throws SQLException;
    boolean updatePassword(int userId, String newPassword) throws SQLException;
    boolean updateArchivedStatus(int userId, boolean archived) throws SQLException;
}
