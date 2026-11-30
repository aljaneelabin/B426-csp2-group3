package com.joysistvi.employeemanagement.service;

import com.joysistvi.employeemanagement.model.Attendance;
import com.joysistvi.employeemanagement.repository.AttendanceRepository;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DateTimeException;

public class AttendanceServiceImpl implements AttendanceService {
    private static final int NO_TIME_OUT = 0;
    private static final int LATE_THRESHOLD = 900; // e.g., 0900 (9:00 AM) if using HHmm int format

    private final AttendanceRepository attendanceRepository;
    private final EmployeeService employeeService;

    public AttendanceServiceImpl(
            AttendanceRepository attendanceRepository,
            EmployeeService employeeService) {

        this.attendanceRepository = attendanceRepository;
        this.employeeService = employeeService;
    }

    private boolean isValidDateAndTime(int attendanceDate, int time) {
        try {
            int year = attendanceDate / 10000;
            int month = (attendanceDate / 100) % 100;
            int day = attendanceDate % 100;

            int hour = time / 100;
            int minute = time % 100;

            LocalDate.of(year, month, day);
            LocalTime.of(hour, minute);

            return true;
        } catch (DateTimeException e) {
            return false;
        }
    }

    @Override
    public String recordTimeIn(int employeeId, int attendanceDate, int timeIn) {
        try {
            employeeService.getEmployeeById(employeeId);
        } catch (IllegalArgumentException e) {
            return "Employee ID " + employeeId + " was not found.";
        }

        if (!isValidDateAndTime(attendanceDate, timeIn)) {
            return "Invalid attendance date or time.";
        }

        Optional<Attendance> existing = Optional.ofNullable(attendanceRepository.findByEmployeeAndDate(employeeId, attendanceDate));
        if (existing.isPresent()) {
            return "Time-in already recorded for Employee #" + employeeId + " on " + attendanceDate + ".";
        }

        String status = timeIn > LATE_THRESHOLD ? "LATE" : "PRESENT";

        Attendance record = new Attendance(0, employeeId, attendanceDate, timeIn, NO_TIME_OUT, status);

        boolean saved = attendanceRepository.saveTimeIn(record);
        return saved
                ? "Time-in recorded at " + timeIn + " (" + status + ")."
                : "Failed to record time-in.";
    }

    @Override
    public String recordTimeOut(int employeeId, int attendanceDate, int timeOut) {
        try {
            employeeService.getEmployeeById(employeeId);
        } catch (IllegalArgumentException e) {
            return "Employee ID " + employeeId + " was not found.";
        }
        if (!isValidDateAndTime(attendanceDate, timeOut)) {
            return "Invalid attendance date or time.";
        }

        Optional<Attendance> existingOpt = Optional.ofNullable(attendanceRepository.findByEmployeeAndDate(employeeId, attendanceDate));
        if (existingOpt.isEmpty()) {
            return "No time-in record found for Employee #" + employeeId + " on " + attendanceDate + ".";
        }

        Attendance record = existingOpt.get();
        if (record.getTimeOut() != NO_TIME_OUT) {
            return "Time-out already recorded at " + record.getTimeOut() + ".";
        }

        if (timeOut < record.getTimeIn()) {
            return "Time-out cannot be earlier than time-in.";
        }

        record.setTimeOut(timeOut);
        boolean updated = attendanceRepository.updateTimeOut(employeeId, attendanceDate, timeOut);
        return updated
                ? "Time-out recorded at " + timeOut + "."
                : "Failed to record time-out.";
    }

    @Override
    public List<Attendance> viewAllAttendance() {
        return attendanceRepository.findAll();
    }

    @Override
    public List<Attendance> viewAttendanceByEmployee(int employeeId) {
        return attendanceRepository.findByEmployeeId(employeeId);
    }
}