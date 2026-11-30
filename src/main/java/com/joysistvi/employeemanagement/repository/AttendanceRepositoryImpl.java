package com.joysistvi.employeemanagement.repository;

import com.joysistvi.employeemanagement.config.DbConnection;
import com.joysistvi.employeemanagement.model.Attendance;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Date;
import java.sql.Time;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AttendanceRepositoryImpl implements AttendanceRepository {

    private final DbConnection dbConnection;

    public AttendanceRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean saveTimeIn(Attendance attendance) {
        String sql = "INSERT INTO attendance "
                + "(employee_id, attendance_date, time_in, time_out, attendance_status, is_archived) "
                + "VALUES (?, ?, ?, NULL, ?, 0)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            int dateValue = attendance.getAttendanceDate();

            LocalDate localDate = LocalDate.of(
                    dateValue / 10000,
                    (dateValue / 100) % 100,
                    dateValue % 100
            );

            int timeValue = attendance.getTimeIn();

            LocalTime localTime = LocalTime.of(
                    timeValue / 100,
                    timeValue % 100
            );

            pstmt.setInt(1, attendance.getEmployeeId());
            pstmt.setDate(2, Date.valueOf(localDate));
            pstmt.setTime(3, Time.valueOf(localTime));
            pstmt.setString(4, attendance.getStatus());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        attendance.setAttendanceId(keys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException | RuntimeException e) {
            System.out.println("Error saving attendance: " + e.getMessage());
        }

        return false;
    }

    @Override
    public boolean updateTimeOut(int employeeId, int attendanceDate, int timeOut) {

        String sql = "UPDATE attendance "
                + "SET time_out = ? "
                + "WHERE employee_id = ? "
                + "AND attendance_date = ? "
                + "AND time_out IS NULL "
                + "AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int timeValue = timeOut;

            LocalTime localTime = LocalTime.of(
                    timeValue / 100,
                    timeValue % 100
            );

            int dateValue = attendanceDate;

            LocalDate localDate = LocalDate.of(
                    dateValue / 10000,
                    (dateValue / 100) % 100,
                    dateValue % 100
            );

            pstmt.setTime(1, Time.valueOf(localTime));
            pstmt.setInt(2, employeeId);
            pstmt.setDate(3, Date.valueOf(localDate));

            return pstmt.executeUpdate() > 0;

        } catch (SQLException | RuntimeException e) {
            System.out.println("Error updating attendance time-out: " + e.getMessage());
        }

        return false;
    }

    @Override
    public Attendance findByEmployeeAndDate(int employeeId, int attendanceDate) {

        String sql = "SELECT * FROM attendance "
                + "WHERE employee_id = ? "
                + "AND attendance_date = ? "
                + "AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int dateValue = attendanceDate;

            LocalDate localDate = LocalDate.of(
                    dateValue / 10000,
                    (dateValue / 100) % 100,
                    dateValue % 100
            );

            pstmt.setInt(1, employeeId);
            pstmt.setDate(2, Date.valueOf(localDate));

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    Attendance attendance = new Attendance(
                            rs.getInt("attendance_id"),
                            rs.getInt("employee_id"),
                            attendanceDate,
                            rs.getTime("time_in") == null ? 0 :
                                    rs.getTime("time_in").toLocalTime().getHour() * 100
                                            + rs.getTime("time_in").toLocalTime().getMinute(),
                            rs.getTime("time_out") == null ? 0 :
                                    rs.getTime("time_out").toLocalTime().getHour() * 100
                                            + rs.getTime("time_out").toLocalTime().getMinute(),
                            rs.getString("attendance_status")
                    );

                    return attendance;
                }

            }

        } catch (SQLException | RuntimeException e) {
            System.out.println("Error finding attendance: " + e.getMessage());
        }

        return null;
    }

    @Override
    public List<Attendance> findAll() {

        List<Attendance> result = new ArrayList<>();

        String sql = "SELECT * FROM attendance WHERE is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                java.sql.Date sqlDate = rs.getDate("attendance_date");
                LocalDate localDate = sqlDate.toLocalDate();

                int attendanceDate = localDate.getYear() * 10000
                        + localDate.getMonthValue() * 100
                        + localDate.getDayOfMonth();

                Time timeIn = rs.getTime("time_in");
                Time timeOut = rs.getTime("time_out");

                int timeInValue = timeIn == null ? 0 :
                        timeIn.toLocalTime().getHour() * 100
                                + timeIn.toLocalTime().getMinute();

                int timeOutValue = timeOut == null ? 0 :
                        timeOut.toLocalTime().getHour() * 100
                                + timeOut.toLocalTime().getMinute();

                Attendance attendance = new Attendance(
                        rs.getInt("attendance_id"),
                        rs.getInt("employee_id"),
                        attendanceDate,
                        timeInValue,
                        timeOutValue,
                        rs.getString("attendance_status")
                );

                result.add(attendance);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving attendance: " + e.getMessage());
        }

        return result;
    }

    @Override
    public List<Attendance> findByEmployeeId(int employeeId) {

        List<Attendance> result = new ArrayList<>();

        String sql = "SELECT * FROM attendance "
                + "WHERE employee_id = ? "
                + "AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, employeeId);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    java.sql.Date sqlDate = rs.getDate("attendance_date");
                    LocalDate localDate = sqlDate.toLocalDate();

                    int attendanceDate = localDate.getYear() * 10000
                            + localDate.getMonthValue() * 100
                            + localDate.getDayOfMonth();

                    Time timeIn = rs.getTime("time_in");
                    Time timeOut = rs.getTime("time_out");

                    int timeInValue = timeIn == null ? 0 :
                            timeIn.toLocalTime().getHour() * 100
                                    + timeIn.toLocalTime().getMinute();

                    int timeOutValue = timeOut == null ? 0 :
                            timeOut.toLocalTime().getHour() * 100
                                    + timeOut.toLocalTime().getMinute();

                    Attendance attendance = new Attendance(
                            rs.getInt("attendance_id"),
                            rs.getInt("employee_id"),
                            attendanceDate,
                            timeInValue,
                            timeOutValue,
                            rs.getString("attendance_status")
                    );

                    result.add(attendance);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving employee attendance: " + e.getMessage());
        }

        return result;
    }
}