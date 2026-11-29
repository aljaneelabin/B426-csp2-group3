package com.joysistvi.employeemanagement.service;

import com.joysistvi.employeemanagement.config.DbConnection;
import com.joysistvi.employeemanagement.model.Employee;
import com.joysistvi.employeemanagement.model.Leave;
import com.joysistvi.employeemanagement.repository.EmployeeRepository;
import com.joysistvi.employeemanagement.repository.EmployeeRepositoryImpl;
import com.joysistvi.employeemanagement.repository.LeaveRepository;
import com.joysistvi.employeemanagement.repository.LeaveRepositoryImpl;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class LeaveServiceImpl implements LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;

    // Keeps "new LeaveServiceImpl()" working: it connects through the real repositories.
    public LeaveServiceImpl() {
        this(new LeaveRepositoryImpl(new DbConnection()), new EmployeeRepositoryImpl(new DbConnection()));
    }

    public LeaveServiceImpl(LeaveRepository leaveRepository, EmployeeRepository employeeRepository) {
        this.leaveRepository = leaveRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public String fileLeave(int employeeId, String leaveType, LocalDate startDate, LocalDate endDate, String reason) {
        String error = validateRequest(employeeId, leaveType, startDate, endDate, reason, 0);
        if (error != null) {
            return error;
        }

        Leave leave = new Leave(employeeId, leaveType.trim(), startDate, endDate, reason.trim());
        if (leaveRepository.addLeave(leave)) {
            return "Leave request submitted (Status: Pending).";
        }
        return "Could not submit the leave request. Please try again.";
    }

    @Override
    public List<Leave> getAllLeaves() {
        return leaveRepository.findAllActiveLeaves();
    }

    @Override
    public List<Leave> getLeavesByEmployee(int employeeId) {
        return leaveRepository.findLeavesByEmployeeId(employeeId);
    }

    @Override
    public List<Leave> getPendingLeaves() {
        return leaveRepository.findPendingLeaves();
    }

    @Override
    public String approveLeave(int leaveId) {
        Leave leave = new Leave();
        leave.setId(leaveId);
        if (leaveRepository.approveLeave(leave)) {
            return "Leave request approved. The leave days were deducted from the employee's credits.";
        }
        return "Could not approve. The request is not pending, or the employee does not have enough leave credits.";
    }

    @Override
    public String rejectLeave(int leaveId) {
        Leave leave = new Leave();
        leave.setId(leaveId);
        if (leaveRepository.rejectLeave(leave)) {
            return "Leave request rejected.";
        }
        return "Could not reject. The request was not found or is not pending.";
    }

    @Override
    public String updateLeave(int leaveId, String leaveType, LocalDate startDate, LocalDate endDate, String reason) {
        Leave existing = findPendingLeave(leaveId);
        if (existing == null) {
            return "Only pending leave requests can be edited. Check the Leave ID.";
        }

        String error = validateRequest(existing.getEmployeeId(), leaveType, startDate, endDate, reason, leaveId);
        if (error != null) {
            return error;
        }

        Leave leave = new Leave();
        leave.setId(leaveId);
        leave.setLeaveType(leaveType.trim());
        leave.setStartDate(startDate);
        leave.setEndDate(endDate);
        leave.setReason(reason.trim());

        if (leaveRepository.updateLeave(leave)) {
            return "Leave request updated.";
        }
        return "Could not update. The request was not found or is no longer pending.";
    }

    @Override
    public List<Leave> searchLeavesByEmployeeName(String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }
        return leaveRepository.searchLeavesByEmployeeName(name.trim());
    }

    @Override
    public String archiveLeave(int leaveId) {
        Leave leave = new Leave();
        leave.setId(leaveId);
        if (leaveRepository.archiveLeave(leave)) {
            return "Leave request archived.";
        }
        return "Could not archive. The request was not found.";
    }

    @Override
    public List<Leave> getArchivedLeaves() {
        return leaveRepository.findAllArchivedLeaves();
    }

    @Override
    public String deleteArchivedLeave(int leaveId) {
        Leave leave = new Leave();
        leave.setId(leaveId);
        if (leaveRepository.deleteArchivedLeave(leave)) {
            return "Leave request permanently deleted.";
        }
        return "Could not delete. Only archived leave requests can be deleted.";
    }

    private Leave findPendingLeave(int leaveId) {
        for (Leave leave : leaveRepository.findPendingLeaves()) {
            if (leave.getId() == leaveId) {
                return leave;
            }
        }
        return null;
    }



    private String validateRequest(int employeeId, String leaveType, LocalDate startDate, LocalDate endDate,
                                   String reason, int ignoreLeaveId) {
        if (employeeId <= 0) {
            return "Employee ID must be greater than 0.";
        }

        if (leaveType == null || leaveType.isBlank()) {
            return "Leave type is required.";
        }

        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            return "End date cannot be before start date.";
        }

        if (reason == null || reason.isBlank()) {
            return "Please provide a reason for the leave.";
        }

        Employee employee = employeeRepository.findEmployeeById(employeeId);
        if (employee == null || employee.isArchived()) {
            return "Employee ID " + employeeId + " was not found.";
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if (days > employee.getLeaveCredits()) {
            return "Not enough leave credits. Requested: " + days + " day(s), available: "
                    + employee.getLeaveCredits() + ".";
        }


        List<Leave> toCheck = new ArrayList<>(leaveRepository.findLeavesByEmployeeId(employeeId));
        for (Leave archived : leaveRepository.findAllArchivedLeaves()) {
            if (archived.getEmployeeId() == employeeId && "Approved".equalsIgnoreCase(archived.getStatus())) {
                toCheck.add(archived);
            }
        }

        for (Leave other : toCheck) {
            boolean sameRequest = other.getId() == ignoreLeaveId;
            boolean rejected = "Rejected".equalsIgnoreCase(other.getStatus());
            boolean overlaps = !startDate.isAfter(other.getEndDate()) && !endDate.isBefore(other.getStartDate());
            if (!sameRequest && !rejected && overlaps) {
                return "This overlaps with leave request #" + other.getId() + " ("
                        + other.getStartDate() + " to " + other.getEndDate() + ", " + other.getStatus() + ").";
            }
        }

        return null;
    }
}