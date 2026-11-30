package com.joysistvi.employeemanagement.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class Attendance {

    public static final String PRESENT = "Present";
    public static final String LATE = "Late";
    public static final String ABSENT = "Absent";


    private int attendanceId;
    private int employeeId;
    private String employeeName;
    private LocalDate attendanceDate;
    private LocalTime timeIn;   // null when the employee has not timed in (e.g. Absent)
    private LocalTime timeOut;  // null until the employee times out
    private String status;
    private boolean archived;

    public Attendance(int attendanceId, int employeeId, LocalDate attendanceDate,
                      LocalTime timeIn, LocalTime timeOut, String status) {
        this.attendanceId = attendanceId;
        this.employeeId = employeeId;
        this.attendanceDate = attendanceDate;
        this.timeIn = timeIn;
        this.timeOut = timeOut;
        this.status = status;
    }

    public int getAttendanceId() { return attendanceId; }
    public void setAttendanceId(int attendanceId) { this.attendanceId = attendanceId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public LocalDate getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(LocalDate attendanceDate) { this.attendanceDate = attendanceDate; }

    public LocalTime getTimeIn() { return timeIn; }
    public void setTimeIn(LocalTime timeIn) { this.timeIn = timeIn; }

    public LocalTime getTimeOut() { return timeOut; }
    public void setTimeOut(LocalTime timeOut) { this.timeOut = timeOut; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }

    /** Minutes between time-in and time-out, or -1 when either one is missing. */
    public long getWorkedMinutes() {
        if (timeIn == null || timeOut == null) {
            return -1;
        }
        return Duration.between(timeIn, timeOut).toMinutes();
    }
}
