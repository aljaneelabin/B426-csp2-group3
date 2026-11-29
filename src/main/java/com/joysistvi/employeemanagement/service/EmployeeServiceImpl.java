package com.joysistvi.employeemanagement.service;

import com.joysistvi.employeemanagement.model.Employee;
import com.joysistvi.employeemanagement.repository.EmployeeRepository;

import java.util.List;

public class EmployeeServiceImpl implements EmployeeService {


    public EmployeeServiceImpl(EmployeeRepository repository) {
    }

    @Override
    public void addEmployee(Employee employee) {
    }

    @Override
    public List<Employee> getAllEmployees() {
        return null;
    }

    @Override
    public Employee getEmployeeById(int employeeId) {
        return null;
    }

    @Override
    public void updateEmployee(Employee employee) {

    }

    @Override
    public void archiveEmployee(int employeeId) {

    }
}
