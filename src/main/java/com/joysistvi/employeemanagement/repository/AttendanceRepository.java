package com.joysistvi.employeemanagement.repository;

import com.joysistvi.employeemanagement.model.Attendance;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AttendanceRepository {

    boolean save(Attendance attendance) throws SQLException;

    boolean updateTimeIn(int attendanceId, LocalTime timeIn, String status) throws SQLException;

    boolean updateTimeOut(int attendanceId, LocalTime timeOut) throws SQLException;

    Attendance findByEmployeeAndDate(int employeeId, LocalDate attendanceDate) throws SQLException;

    List<Attendance> findAll() throws SQLException;

    List<Attendance> findByEmployeeId(int employeeId) throws SQLException;
}
