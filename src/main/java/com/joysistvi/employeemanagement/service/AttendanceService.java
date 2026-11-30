package com.joysistvi.employeemanagement.service;

import com.joysistvi.employeemanagement.model.Attendance;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AttendanceService {

    String recordTimeIn(int employeeId, LocalDate attendanceDate, LocalTime timeIn);

    String recordTimeOut(int employeeId, LocalDate attendanceDate, LocalTime timeOut);

    String markAbsent(int employeeId, LocalDate attendanceDate);

    String clockIn(int employeeId);

    String clockOut(int employeeId);

    Attendance getTodayRecord(int employeeId);

    List<Attendance> viewAllAttendance();

    List<Attendance> viewAttendanceByEmployee(int employeeId);
}
