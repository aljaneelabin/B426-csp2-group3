# Employee Management System (EMS)

A console-based **Employee Management System** built with **Java**, **JDBC**, and **MySQL** using a **3-Tier Layered Architecture**. Designed for organizational HR operations, the system centralizes employee records, department and position reference data, daily attendance tracking, leave management, and role-based access control.

## Table of Contents

1. [System Overview & Modules](#system-overview--modules)
2. [Role-Based Access Control (RBAC)](#role-based-access-control-rbac)
3. [Architecture & Package Structure](#architecture--package-structure)
4. [Entity-Relationship Diagram (ERD)](#entity-relationship-diagram-erd)
5. [Prerequisites & Setup](#prerequisites--setup)
6. [Key Technical Highlights](#key-technical-highlights)
7. [Team Contributions](#team-contributions)

## System Overview & Modules

The application is organized into four core functional modules:

* **Module 1: Employee Management**
  * Manage employee profiles (Create, Read, Update, Delete).
  * Assign employees to specific departments and job positions.
  * Maintain master reference data for **Departments** and **Positions** (including base salary rates).
* **Module 2: Attendance Management**
  * Record daily employee **Time-In** and **Time-Out** logs.
  * Allow employees to review their personal attendance history and HR Staff to audit company-wide attendance records.
* **Module 3: Leave Management**
  * Submit leave requests with automatic **Leave Credit verification** (`<<include>>`).
  * Allow HR Staff to approve or reject requests, automatically **deducting leave credits** upon approval (`<<extend>>`).
  * Track real-time leave request statuses.
* **Module 4: Authentication & Roles**
  * Secure login and logout session handling.
  * Manage system user accounts, password resets, and role assignments (`Employee`, `HR Staff`, `Admin`).

## Role-Based Access Control (RBAC)

The system enforces hierarchical role inheritance (`Admin` $\rightarrow$ `HR Staff` $\rightarrow$ `Employee`):

| Role | Inherited Access | Role-Specific Capabilities |
| :--- | :--- | :--- |
| **Employee** | Base Role | `Login`, `Logout`, `View Own Profile`, `Time-In / Time-Out`, `View Own Attendance History`, `File Leave Request`, `View Own Leave Status` |
| **HR Staff** | Inherits **Employee** | `Manage Employees (CRUD)`, `Assign Dept & Position`, `Manage Departments`, `Manage Positions`, `View All Attendance Records`, `Approve / Reject Leave`, `Deduct Leave Credits` |
| **Admin** | Inherits **HR Staff** & **Employee** | `Manage User Accounts & Roles` (Create accounts, reset passwords, assign roles) |

## Architecture & Package Structure

The codebase follows a strict **3-Tier Layered Architecture** (`View` $\rightarrow$ `Service` $\rightarrow$ `Repository` $\rightarrow$ `Model`) under the base package `com.joysistvi.employeemanagement`:

```text
employeemanagement/
│
├── config/
│   └── Connection.java
│
├── model/
│   ├── Attendance.java
│   ├── Department.java
│   ├── Employee.java
│   ├── Leave.java
│   ├── Position.java
│   └── User.java
│
├── repository/
│   ├── AttendanceRepository.java
│   ├── AttendanceRepositoryImpl.java
│   ├── DepartmentRepository.java
│   ├── DepartmentRepositoryImpl.java
│   ├── EmployeeRepository.java
│   ├── EmployeeRepositoryImpl.java
│   ├── LeaveRepository.java
│   ├── LeaveRepositoryImpl.java
│   ├── PositionRepository.java
│   ├── PositionRepositoryImpl.java
│   ├── UserRepository.java
│   └── UserRepositoryImpl.java
│
├── service/
│   ├── AttendanceService.java
│   ├── AttendanceServiceImpl.java
│   ├── DepartmentService.java
│   ├── DepartmentServiceImpl.java
│   ├── EmployeeService.java
│   ├── EmployeeServiceImpl.java
│   ├── LeaveService.java
│   ├── LeaveServiceImpl.java
│   ├── PositionService.java
│   ├── PositionServiceImpl.java
│   ├── UserService.java
│   └── UserServiceImpl.java
│
├── view/
│   ├── AttendanceView.java
│   ├── DepartmentView.java
│   ├── EmployeeView.java
│   ├── LeaveView.java
│   ├── PositionView.java
│   └── UserView.java
│
└── Main.java
```
---

## Entity-Relationship Diagram (ERD)
**Database name:** `employee_management_db`

The relational database `employee_management_db` consists of **6 normalized tables** centered around `employees`:

```mermaid
erDiagram
    DEPARTMENTS ||--o{ EMPLOYEES : contains
    POSITIONS ||--o{ EMPLOYEES : defines
    EMPLOYEES ||--o{ USERS : "has account"
    EMPLOYEES ||--o{ ATTENDANCE : logs
    EMPLOYEES ||--o{ LEAVES : requests

    DEPARTMENTS {
        int department_id PK
        varchar department_name
        varchar description
    }
    POSITIONS {
        int position_id PK
        varchar position_name
        varchar description
        decimal salary
    }
    EMPLOYEES {
        int employee_id PK
        varchar first_name
        varchar middle_name
        varchar last_name
        date birthday
        varchar contact_number
        varchar email
        date hire_date
        int department_id FK
        int position_id FK
        varchar address
        varchar employment_status
        int leave_credits
    }
    USERS {
        int user_id PK
        varchar username UK
        varchar password
        varchar role
        int employee_id FK
    }
    ATTENDANCE {
        int attendance_id PK
        int employee_id FK
        date attendance_date
        time time_in
        time time_out
        varchar attendance_status
    }
    LEAVES {
        int leave_id PK
        int employee_id FK
        varchar leave_type
        date start_date
        date end_date
        text reason
        varchar status
        datetime date_requested
    }
```

## Prerequisites & Setup

### 1. Requirements
* **Java Development Kit (JDK):** JDK 8 or higher
* **Database Server:** MySQL Server (via XAMPP, WAMP, or MySQL Workbench)
* **JDBC Driver:** `mysql-connector-j` added to the project classpath / Maven dependencies
* **IDE:** IntelliJ IDEA (recommended)

### 2. Database Configuration
1. Start your local MySQL server on port `3306`.
2. Create the database `employee_management_db` and import the project SQL schema.
3. Verify the database credentials inside `com.joysistvi.employeemanagement.config`:
   ```java
   private final static String URL = "jdbc:mysql://localhost:3306/employee_management_db";
   private final static String USERNAME = "root";
   private final static String PASSWORD = "";
   ```

### 3. Running the Application
* **Full System:** Run `Main.java` to launch the login screen and access role-based menus.
* **Standalone Module Testing:** Individual views such as `DepartmentView.java` and `PositionView.java` include standalone `main` runners for isolated CRUD verification.
---
## Key Technical Highlights

* **Clean Separation of Concerns:** SQL queries are isolated in `*RepositoryImpl` classes using `PreparedStatement` and `try-with-resources`, business rules reside in `*ServiceImpl` classes, and console I/O stays strictly inside `*View` classes.
* **Resilient Input Validation:** Console prompts validate blank strings, duplicate entries, numeric formats, and positive salary constraints inline—re-prompting the specific field on invalid input without losing previously entered data.
* **Referential Integrity Protection:** Prevents accidental deletion of `departments` or `positions` actively referenced by records in `employees`, translating SQL constraint errors into clear user-facing messages.
---
## Team Contributions

Aljane Labin, Programming (Java) NC III — Joysis Tech Voc Inc.  
GitHub: [@aljaneelabin](https://github.com/aljaneelabin)

Mark Daniel Petralba, Programming (Java) NC III — Joysis Tech Voc Inc.  
GitHub: [@cococrunchybop](https://github.com/cococrunchybop)

Joseph Daniel Cristobal, Programming (Java) NC III — Joysis Tech Voc Inc.  
GitHub: [@Paqluy2](https://github.com/Paqluy2)

Neil Jay Francisco, Programming (Java) NC III — Joysis Tech Voc Inc.  
GitHub: [@francisconeiljay-ship-it](https://github.com/francisconeiljay-ship-it)

---

## Acknowledgements

- Course Instructor: Jareth Ronquillo, Joysis Tech Voc Inc.
