package com.joysistvi.employeemanagement.repository;

import com.joysistvi.employeemanagement.model.Attendance;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AttendanceRepository {

    /** Inserts a new attendance row. Times may be null (used for Absent rows). */
    boolean save(Attendance attendance) throws SQLException;

    /** Fills in the time-in of a row that has none yet (an Absent row). */
    boolean updateTimeIn(int attendanceId, LocalTime timeIn, String status) throws SQLException;

    /** Fills in the time-out of a row that has a time-in but no time-out yet. */
    boolean updateTimeOut(int attendanceId, LocalTime timeOut) throws SQLException;

    /** Finds the row for that employee and date, archived or not (the table has a unique key on both). */
    Attendance findByEmployeeAndDate(int employeeId, LocalDate attendanceDate) throws SQLException;

    /** Active rows, newest date first. */
    List<Attendance> findAll() throws SQLException;

    /** Active rows for one employee, newest date first. */
    List<Attendance> findByEmployeeId(int employeeId) throws SQLException;
}
