package com.joysistvi.employeemanagement.repository;

import com.joysistvi.employeemanagement.config.DbConnection;
import com.joysistvi.employeemanagement.model.Attendance;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AttendanceRepositoryImpl implements AttendanceRepository {

    private static final String SELECT_ATTENDANCE =
            "SELECT a.attendance_id, a.employee_id, CONCAT(e.first_name, ' ', e.last_name) AS employee_name, " +
                    "a.attendance_date, a.time_in, a.time_out, a.attendance_status, a.is_archived " +
                    "FROM attendance a " +
                    "JOIN employees e ON a.employee_id = e.employee_id ";

    private final DbConnection dbConnection;

    public AttendanceRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean save(Attendance attendance) throws SQLException {
        String sql = "INSERT INTO attendance "
                + "(employee_id, attendance_date, time_in, time_out, attendance_status, is_archived) "
                + "VALUES (?, ?, ?, ?, ?, 0)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, attendance.getEmployeeId());
            pstmt.setDate(2, Date.valueOf(attendance.getAttendanceDate()));
            setTimeOrNull(pstmt, 3, attendance.getTimeIn());
            setTimeOrNull(pstmt, 4, attendance.getTimeOut());
            pstmt.setString(5, attendance.getStatus());

            if (pstmt.executeUpdate() == 0) {
                return false;
            }
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    attendance.setAttendanceId(keys.getInt(1));
                }
            }
            return true;
        }
    }

    @Override
    public boolean updateTimeIn(int attendanceId, LocalTime timeIn, String status) throws SQLException {
        String sql = "UPDATE attendance SET time_in = ?, time_out = NULL, attendance_status = ? "
                + "WHERE attendance_id = ? AND time_in IS NULL AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setTime(1, Time.valueOf(timeIn));
            pstmt.setString(2, status);
            pstmt.setInt(3, attendanceId);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateTimeOut(int attendanceId, LocalTime timeOut) throws SQLException {
        String sql = "UPDATE attendance SET time_out = ? "
                + "WHERE attendance_id = ? AND time_in IS NOT NULL AND time_out IS NULL AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setTime(1, Time.valueOf(timeOut));
            pstmt.setInt(2, attendanceId);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public Attendance findByEmployeeAndDate(int employeeId, LocalDate attendanceDate) throws SQLException {
        String sql = SELECT_ATTENDANCE + "WHERE a.employee_id = ? AND a.attendance_date = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, employeeId);
            pstmt.setDate(2, Date.valueOf(attendanceDate));

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<Attendance> findAll() throws SQLException {
        String sql = SELECT_ATTENDANCE
                + "WHERE a.is_archived = 0 ORDER BY a.attendance_date DESC, a.employee_id ASC";

        List<Attendance> result = new ArrayList<>();
        try (Connection conn = dbConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    @Override
    public List<Attendance> findByEmployeeId(int employeeId) throws SQLException {
        String sql = SELECT_ATTENDANCE
                + "WHERE a.employee_id = ? AND a.is_archived = 0 ORDER BY a.attendance_date DESC";

        List<Attendance> result = new ArrayList<>();
        try (Connection conn = dbConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, employeeId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    private void setTimeOrNull(PreparedStatement pstmt, int index, LocalTime time) throws SQLException {
        if (time == null) {
            pstmt.setNull(index, Types.TIME);
        } else {
            pstmt.setTime(index, Time.valueOf(time));
        }
    }

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Time timeIn = rs.getTime("time_in");
        Time timeOut = rs.getTime("time_out");

        Attendance attendance = new Attendance(
                rs.getInt("attendance_id"),
                rs.getInt("employee_id"),
                rs.getDate("attendance_date").toLocalDate(),
                timeIn == null ? null : timeIn.toLocalTime(),
                timeOut == null ? null : timeOut.toLocalTime(),
                rs.getString("attendance_status")
        );
        attendance.setEmployeeName(rs.getString("employee_name"));
        attendance.setArchived(rs.getBoolean("is_archived"));
        return attendance;

    }
}
