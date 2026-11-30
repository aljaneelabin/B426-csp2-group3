package com.joysistvi.employeemanagement.service;

import com.joysistvi.employeemanagement.model.Attendance;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AttendanceService {

    /** HR: record a time-in for any employee on any (non-future) date. */
    String recordTimeIn(int employeeId, LocalDate attendanceDate, LocalTime timeIn);

    /** HR: record a time-out for any employee on any (non-future) date. */
    String recordTimeOut(int employeeId, LocalDate attendanceDate, LocalTime timeOut);

    /** HR: mark an employee absent for a date that has no record yet. */
    String markAbsent(int employeeId, LocalDate attendanceDate);

    /** Employee self-service: time in right now (today's date, current time). */
    String clockIn(int employeeId);

    /** Employee self-service: time out right now (today's date, current time). */
    String clockOut(int employeeId);

    /** Today's record for the employee, or null if there is none. */
    Attendance getTodayRecord(int employeeId);

    List<Attendance> viewAllAttendance();

    List<Attendance> viewAttendanceByEmployee(int employeeId);
}
