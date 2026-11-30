package com.joysistvi.employeemanagement;

import com.joysistvi.employeemanagement.repository.UserRepository;
import com.joysistvi.employeemanagement.repository.UserRepositoryImpl;
import com.joysistvi.employeemanagement.service.UserService;
import com.joysistvi.employeemanagement.service.UserServiceImpl;

public class PasswordMigrate {

    public static void main(String[] args) {

        UserRepository repository = new UserRepositoryImpl();
        UserService service = new UserServiceImpl(repository);

        service.resetPassword(1, "admin123");
        service.resetPassword(2, "hrstaff123");
        service.resetPassword(3, "employee1");
        service.resetPassword(4, "employee2");

        System.out.println("All existing passwords successfully hashed!");
    }
}
