package com.joysistvi.employeemanagement.service;

import com.joysistvi.employeemanagement.config.DbConnection;
import com.joysistvi.employeemanagement.model.Attendance;
import com.joysistvi.employeemanagement.repository.AttendanceRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class AttendanceServiceImpl implements AttendanceService {

    /**
     * Anyone who times in AFTER this time is marked Late (08:00 on the dot is still Present).
     * Change this one value if your shift starts at a different time, e.g. LocalTime.of(9, 0).
     */
    public static final LocalTime WORK_START = LocalTime.of(8, 0);

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final String ARCHIVED_MESSAGE =
            "An archived attendance record already exists for that date. Restore or remove it first.";

    private final AttendanceRepository attendanceRepository;
    private final EmployeeService employeeService;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository, EmployeeService employeeService) {
        this.attendanceRepository = attendanceRepository;
        this.employeeService = employeeService;
    }

    @Override
    public String clockIn(int employeeId) {
        LocalDateTime now = LocalDateTime.now();
        return recordTimeIn(employeeId, now.toLocalDate(), now.toLocalTime());
    }

    @Override
    public String clockOut(int employeeId) {
        LocalDateTime now = LocalDateTime.now();
        return recordTimeOut(employeeId, now.toLocalDate(), now.toLocalTime());
    }

    @Override
    public String recordTimeIn(int employeeId, LocalDate attendanceDate, LocalTime timeIn) {
        String error = validateEmployee(employeeId);
        if (error == null) {
            error = validateDateAndTime(attendanceDate, timeIn);
        }
        if (error != null) {
            return error;
        }

        LocalTime time = timeIn.truncatedTo(ChronoUnit.MINUTES);
        String status = time.isAfter(WORK_START) ? Attendance.LATE : Attendance.PRESENT;

        try {
            Attendance existing = attendanceRepository.findByEmployeeAndDate(employeeId, attendanceDate);

            if (existing == null) {
                Attendance record = new Attendance(0, employeeId, attendanceDate, time, null, status);
                if (!attendanceRepository.save(record)) {
                    return "Failed to record time-in.";
                }
            } else if (existing.isArchived()) {
                return ARCHIVED_MESSAGE;
            } else if (existing.getTimeIn() != null) {
                return "Time-in already recorded at " + format(existing.getTimeIn()) + " on " + attendanceDate + ".";
            } else if (!attendanceRepository.updateTimeIn(existing.getAttendanceId(), time, status)) {
                // The date was marked Absent; the employee actually came in, so the row is updated.
                return "Failed to record time-in.";
            }
            return "Time-in recorded at " + format(time) + " on " + attendanceDate + " (" + status + ").";

        } catch (SQLException e) {
            return handleSqlError(e);
        }
    }

    @Override
    public String recordTimeOut(int employeeId, LocalDate attendanceDate, LocalTime timeOut) {
        String error = validateEmployee(employeeId);
        if (error == null) {
            error = validateDateAndTime(attendanceDate, timeOut);
        }
        if (error != null) {
            return error;
        }

        LocalTime time = timeOut.truncatedTo(ChronoUnit.MINUTES);

        try {
            Attendance existing = attendanceRepository.findByEmployeeAndDate(employeeId, attendanceDate);

            if (existing == null) {
                return "No time-in record found for Employee #" + employeeId + " on " + attendanceDate + ".";
            }
            if (existing.isArchived()) {
                return ARCHIVED_MESSAGE;
            }
            if (existing.getTimeIn() == null) {
                return "That date is marked " + existing.getStatus() + " and has no time-in. Record a time-in first.";
            }
            if (existing.getTimeOut() != null) {
                return "Time-out already recorded at " + format(existing.getTimeOut()) + " on " + attendanceDate + ".";
            }
            if (time.isBefore(existing.getTimeIn())) {
                return "Time-out cannot be earlier than the time-in (" + format(existing.getTimeIn()) + ").";
            }
            if (!attendanceRepository.updateTimeOut(existing.getAttendanceId(), time)) {
                return "Failed to record time-out.";
            }
            return "Time-out recorded at " + format(time) + " on " + attendanceDate + ".";

        } catch (SQLException e) {
            return handleSqlError(e);
        }
    }

    @Override
    public String markAbsent(int employeeId, LocalDate attendanceDate) {
        String error = validateEmployee(employeeId);
        if (error == null) {
            error = validateDate(attendanceDate);
        }
        if (error != null) {
            return error;
        }

        try {
            Attendance existing = attendanceRepository.findByEmployeeAndDate(employeeId, attendanceDate);

            if (existing != null) {
                if (existing.isArchived()) {
                    return ARCHIVED_MESSAGE;
                }
                return "Employee #" + employeeId + " already has a record on " + attendanceDate
                        + " (" + existing.getStatus() + ").";
            }
            Attendance record = new Attendance(0, employeeId, attendanceDate, null, null, Attendance.ABSENT);
            if (!attendanceRepository.save(record)) {
                return "Failed to mark the employee absent.";
            }
            return "Employee #" + employeeId + " marked Absent on " + attendanceDate + ".";

        } catch (SQLException e) {
            return handleSqlError(e);
        }
    }

    @Override
    public Attendance getTodayRecord(int employeeId) {
        try {
            Attendance record = attendanceRepository.findByEmployeeAndDate(employeeId, LocalDate.now());
            return (record == null || record.isArchived()) ? null : record;
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public List<Attendance> viewAllAttendance() {
        try {
            return attendanceRepository.findAll();
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    @Override
    public List<Attendance> viewAttendanceByEmployee(int employeeId) {
        try {
            return attendanceRepository.findByEmployeeId(employeeId);
        } catch (SQLException e) {
            throw new RuntimeException(DbConnection.friendlyMessage(e), e);
        }
    }

    private String validateEmployee(int employeeId) {
        try {
            employeeService.getEmployeeById(employeeId);
            return null;
        } catch (IllegalArgumentException e) {
            return "Employee ID " + employeeId + " was not found.";
        }
    }

    private String validateDate(LocalDate date) {
        if (date == null) {
            return "Invalid attendance date.";
        }
        if (date.isAfter(LocalDate.now())) {
            return "Attendance cannot be recorded for a future date.";
        }
        return null;
    }

    private String validateDateAndTime(LocalDate date, LocalTime time) {
        String error = validateDate(date);
        if (error != null) {
            return error;
        }
        if (time == null) {
            return "Invalid time.";
        }
        LocalTime nowToTheMinute = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        if (date.equals(LocalDate.now()) && time.truncatedTo(ChronoUnit.MINUTES).isAfter(nowToTheMinute)) {
            return "The time cannot be in the future.";
        }
        return null;
    }

    /** A duplicate (employee, date) row is reported to the user; anything else is a real error. */
    private String handleSqlError(SQLException e) {
        if (e.getErrorCode() == 1062) {
            return "An attendance record already exists for that employee and date.";
        }
        throw new RuntimeException(DbConnection.friendlyMessage(e), e);
    }

    private String format(LocalTime time) {
        return time.format(TIME_FORMAT);
    }
}
