package com.joysistvi.employeemanagement;

import com.joysistvi.employeemanagement.repository.UserRepositoryImpl;
import com.joysistvi.employeemanagement.service.UserService;
import com.joysistvi.employeemanagement.service.UserServiceImpl;

public class PasswordMigrate {

    public static void main(String[] args) {
        String username = "hr2";          // change this
        String password = "hr123";    // change this (at least 4 characters)
        int employeeId = 0;               // 0 = not linked to an employee (same as UserView)

        UserService service = new UserServiceImpl(new UserRepositoryImpl());
        try {
            service.createUser(employeeId, username, password, "HR Staff");
            System.out.println("HR account '" + username + "' created. You can log in now.");
        } catch (RuntimeException e) {
            System.out.println("Could not create account: " + e.getMessage());
        }
    }
}