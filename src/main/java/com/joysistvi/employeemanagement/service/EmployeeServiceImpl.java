package com.joysistvi.employeemanagement.service;

import com.joysistvi.employeemanagement.model.Employee;
import com.joysistvi.employeemanagement.repository.EmployeeRepository;

import java.time.LocalDate;
import java.util.List;

public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;

    }

    @Override
    public void addEmployee(Employee employee) {
        validate(employee);

        employee.setFirstName(employee.getFirstName().trim());
        employee.setLastName(employee.getLastName().trim());
        employee.setEmail(employee.getEmail().trim());

        if (!repository.addEmployee(employee)) {
            throw new IllegalStateException("Could not save the employee. Check that the Department ID and "
                    + "Position ID exist and that the email is not already used.");
        }
    }

    @Override
    public List<Employee> getAllEmployees() {
        return repository.findAllActiveEmployees();
    }

    @Override
    public Employee getEmployeeById(int employeeId) {
        if (employeeId <= 0) {
            throw new IllegalArgumentException("Employee ID must be greater than 0.");
        }

        Employee employee = repository.findEmployeeById(employeeId);
        if (employee == null || employee.isArchived()) {
            throw new IllegalArgumentException("Employee ID " + employeeId + " was not found.");
        }
        return employee;
    }

    @Override
    public void updateEmployee(Employee employee) {
        validate(employee);
        getEmployeeById(employee.getId());   // throws if the employee is missing or archived

        employee.setFirstName(employee.getFirstName().trim());
        employee.setLastName(employee.getLastName().trim());
        employee.setEmail(employee.getEmail().trim());

        if (!repository.updateEmployee(employee)) {
            throw new IllegalStateException("Could not update the employee. Check that the Department ID and "
                    + "Position ID exist and that the email is not already used.");
        }
    }

    @Override
    public void archiveEmployee(int employeeId) {
        Employee employee = getEmployeeById(employeeId);

        if (!repository.archiveEmployee(employee)) {
            throw new IllegalStateException("Could not archive the employee. Please try again.");
        }
    }

    @Override
    public List<Employee> searchEmployeesByName(String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }
        return repository.searchEmployeesByName(name.trim());
    }

    private void validate(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee details are required.");
        }
        if (employee.getFirstName() == null || employee.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name is required.");
        }
        if (employee.getLastName() == null || employee.getLastName().isBlank()) {
            throw new IllegalArgumentException("Last name is required.");
        }
        if (employee.getBirthday() == null || employee.getBirthday().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Birthday is required and cannot be in the future.");
        }
        if (employee.getHireDate() == null || employee.getHireDate().isAfter(LocalDate.now())
                || employee.getHireDate().isBefore(employee.getBirthday())) {
            throw new IllegalArgumentException("Hire date must be after the birthday and not in the future.");
        }
        if (employee.getContactNumber() == null || !employee.getContactNumber().matches("^09\\d{9}$")) {
            throw new IllegalArgumentException("Contact number must be 11 digits starting with 09.");
        }
        if (employee.getEmail() == null || !employee.getEmail().trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("A valid email is required.");
        }
        if (employee.getDepartmentId() <= 0) {
            throw new IllegalArgumentException("Department ID must be greater than 0.");
        }
        if (employee.getPositionId() <= 0) {
            throw new IllegalArgumentException("Position ID must be greater than 0.");
        }
        if (employee.getAddress() == null || employee.getAddress().isBlank()) {
            throw new IllegalArgumentException("Address is required.");
        }
        if (employee.getEmploymentStatus() == null || employee.getEmploymentStatus().isBlank()) {
            throw new IllegalArgumentException("Employment status is required.");
        }
        if (employee.getLeaveCredits() < 0) {
            throw new IllegalArgumentException("Leave credits cannot be negative.");
        }

    }
}
