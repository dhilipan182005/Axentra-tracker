# Axentra™ — Attendance & Workspace Platform

![Java](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)
![H2 Database](https://img.shields.io/badge/H2_Database-004088?style=for-the-badge&logo=databricks&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript_ES6+-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)
![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=for-the-badge&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=for-the-badge&logo=css3&logoColor=white)

---

## Project Overview

Managing daily attendance, multi-department rosters, session windows, and delegated administrative permissions across academic institutions or corporate workspaces often relies on fragmented spreadsheets and manual sign-in sheets. These manual workflows cause reporting delays, inconsistent access control, and limited visibility into real-time participation trends.

**Axentra™ Workspace** was built to solve these challenges through a unified, self-contained web platform powered by a Java 17 / Spring Boot REST backend and a modular Vanilla ES6+ frontend running locally on `http://localhost:8080`.

The platform centralizes member onboarding, department/batch/section hierarchies, time-windowed session attendance (`FN`, `AN`, `EV`), granular role-based access control (`Admin`, `Co-Admin`, `User`), and automated PDF/audit reporting. It also includes a passwordless **Demo Viewer** profile pre-populated with 126 seeded member records across multiple departments so evaluators can explore live workflows immediately upon starting the local server.

---

## Architecture Overview

```mermaid
flowchart TD

A[Web Browser Client - ES6+ HTML/CSS/JS] --> B[Spring Boot Embedded Server - localhost:8080]

B --> C[Spring Security & JWT Auth Filter]
C --> D[Role & Permission Guard - Admin / Co-Admin / User]

D --> E[Auth & Session Controller]
D --> F[Attendance & Roster Controller]
D --> G[Analytics & Reporting Controller]
D --> H[Workspace & System Settings Controller]

E --> I[Service & Business Logic Layer]
F --> I
G --> I
H --> I

I --> J[Spring Data JPA / Hibernate]
J --> K[Flyway Schema Migrations]
K --> L[(Local H2 Relational Database)]
```

---

## What Problem Does This Solve?

### Attendance & Session Automation
* One-click status cycling (`Unmarked`, `Present`, `Absent`, `On Duty`) across active rosters
* Automated time-window enforcement for Morning (`FN`), Afternoon (`AN`), and Evening (`EV`) sessions
* Real-time headcount summaries before and during submission
* Instant synchronization between operator attendance views and administrative logs

### Role-Based Access & Governance
* Three-tier role hierarchy (`Admin`, `Co-Admin`, and `User`) with 11 granular Co-Admin permission toggles
* Organization-wide or scoped administrative access controls
* Mandatory Admin password re-verification before saving privilege or role modifications
* Complete audit trail logging system and user actions

### Real-Time Analytics & Reporting
* Live KPI tracking for total members, present count, absent count, attendance percentage, and unmarked records
* Interactive visual charts comparing department performance, weekly trends, and session breakdowns
* Multi-parameter report filtering with paginated search and one-click PDF export

### Institutional & Workspace Configuration
* Centralized control over workspace identity, active academic year, and attendance shortage thresholds
* Configurable 24-hour session schedules, dashboard widget visibility, and UI polling intervals
* Zero external dependency setup—runs locally on `localhost:8080` with automatic database seeding

---

## Visual Walkthrough & Interface Guide

Every screen in **Axentra™ Workspace** shares a unified corporate design system featuring light/dark theme switching, persistent workspace status indicators (`System Operational`), and role-aware navigation.

### 1. Authentication & Passwordless Demo Portal
![Sign In Portal](docs/screenshots/01-login-portal.png)
* **How It Works:** Serving as the entry point at `http://localhost:8080/login.html`, the split-screen login portal pairs a custom vector workspace illustration on the left with a centered authentication card on the right. Authorized staff sign in with a **User ID or Email** and **Password** (with visibility toggle and **Remember User ID** persistence), while evaluators can click **Continue with Demo Profile** to launch an instant, passwordless session without manual setup.

### 2. Executive Admin Dashboard & Live Analytics
![Admin Dashboard](docs/screenshots/02-admin-dashboard.png)
* **How It Works:** Once authenticated into the administrative workspace, the main **Dashboard** displays a five-filter control bar (**Date Range**, **Academic Year**, **Department**, **Batch**, and **Session**) with a live refresh timestamp. Below the filters, five KPI summary cards track **Total Students (126)**, **Present Today**, **Absent Today**, **Attendance %**, and **Not Yet Marked**, feeding real-time **Today's Attendance**, **Department Comparison**, **Weekly Track**, and **Session Track** visualizations.

### 3. Analytics Center & Unified Workspace Shell
![Analytics Center](docs/screenshots/03-analytics-center.png)
* **How It Works:** The persistent workspace shell frames every module with a fixed left navigation sidebar (**Dashboard**, **Mark Attendance**, **Attendance Logs**, **Members**, **Users & Roles**, **Departments**, **Batches**, **Sections**, **Reports**, **Audit Logs**, **Settings**) and a top utility header displaying the active user role badge, **Dark** mode toggle, and an **Attendance View** switcher that lets dual-role administrators jump directly into the operator marking interface.

### 4. Admin Mark Attendance Roster
![Admin Mark Attendance](docs/screenshots/04-admin-mark-attendance.png)
* **How It Works:** Administrators can override or record attendance for any unit by selecting **Department**, **Section**, **Session (`FN` / `AN` / `EV`)**, **Date**, and **Status**, then clicking **Load Students**. A live summary banner updates counts (`Total 126 · Present · Absent · On Duty · Unmarked`) dynamically as operators click each student's **Status (Click to Cycle)** button in the roster table.

### 5. Operator / Faculty Session Portal
![Teacher & Operator Dashboard](docs/screenshots/05-operator-dashboard.png)
* **How It Works:** Designed for focused daily attendance capture, the operator view streamlines navigation (**My Classes**, **Mark Attendance**, **Attendance History**, **Reports**, **Profile**) and displays three live session status cards (**Morning Session `FN` 09:00–12:30**, **Afternoon Session `AN` 13:30–16:30**, and **Evening Session `EV` 17:00–19:00**) paired with a real-time clock. Session cards automatically display `OPEN` or `CLOSED` badges based on configured timings so attendance is only submitted during authorized windows.

### 6. Member & Student Registration
![Register New Student](docs/screenshots/06-member-registration.png)
* **How It Works:** The **Members** module provides a structured **Register New Student** form capturing **Full Name**, **Register Number**, **Department**, cascading **Section** options (unlocked once a department is chosen), **Year**, non-section training **Batches** (such as Python Training or Placement Training), **Student Type** (`Day Scholar` / `Hosteller`), **Evening Class Access**, and optional **Gender** before persisting the record to the local database.

### 7. Granular Role-Based Access Control (`Manage Access`)
![Manage Access Modal](docs/screenshots/07-rbac-manage-access.png)
* **How It Works:** Inside **Users & Roles**, clicking **Manage Access** opens a security modal where a System Admin assigns a primary role (**Admin**, **Co-Admin**, or **User**), toggles **Account Active** and **Allow Teacher / Attendance View**, and configures 11 fine-grained **Co-Admin Permissions** (covering user management, unit setup, CSV bulk import, operator scopes, attendance editing, session unlocking, analytics, report exports, and audit logs). Applying changes requires entering the **Admin Password** at the bottom of the dialog.

### 8. Attendance Logs & Exportable Reports
![Attendance & Reports](docs/screenshots/08-reports-module.png)
* **How It Works:** The **Reports** center provides an 11-parameter query builder (**Report Type**, **Date**, **Academic Year**, **Department**, **Section**, **Batch**, **Session**, **Student Name**, **Register Number**, **Evening Class Access**, and **Status**) alongside **Search** and **Download PDF** actions. Matching records render in a paginated table displaying serial number, register number, student name, date, session, status, and the operator who marked the entry.

### 9. Institutional System Settings
![Institutional System Settings](docs/screenshots/09-system-settings.png)
* **How It Works:** The **Settings** console organizes system-wide rules into six independent configuration cards: **Workspace Information** (name, address, workspace lead), **Academic Year** (`2026-2027`), **Attendance Rules** (`Shortage Threshold %` set to `75`), **Session Timings** (24-hour `HH:mm` windows for `FN`, `AN`, and `EV`), **Dashboard Display** (8 checkboxes controlling visible charts and cards), and **Refresh Timing** (`In-Session` and `Idle Poll` intervals in seconds).

---

## System Components

The platform is architected into clean, modular backend and frontend layers running locally.

### Backend Core Services
| Component | Purpose |
|---|---|
| `SecurityConfig` & `JwtAuthFilter` | Stateless JWT token validation and role-based endpoint protection |
| `FlywayConfig` & SQL Migrations (`V1`–`V20`) | Automated schema versioning and constraint management on startup |
| `DemoDataSeeder` | Populates 126 realistic student records, departments, batches, and demo users |
| `AttendanceController` & `Service` | Handles session validation, roster loading, and status cycling persistence |
| `ReportController` & `PdfExportService` | Executes multi-filter queries and generates formatted PDF attendance reports |

### Frontend Presentation Modules
| Component | Purpose |
|---|---|
| `login.html` & `auth.js` | Credential authentication, passwordless Demo Viewer login, and token storage |
| `admin-dashboard.html` & `admin.js` | Executive KPIs, Chart.js analytics, RBAC modal, member CRUD, and system settings |
| `teacher-dashboard.html` & `teacher.js` | Session-windowed operator portal with live clock and rapid attendance marking |
| `layout.js` & `api.js` | Shared navigation shell, dark/light theme engine, and centralized `localhost:8080` fetch client |

---

## Software Components

### Backend Service Architecture
```text
src/main/java/jjcet/attendance/
├── config/
│   ├── SecurityConfig.java
│   ├── CorsConfig.java
│   └── FlywayConfig.java
├── controller/
│   ├── AuthController.java
│   ├── AdminController.java
│   ├── AttendanceController.java
│   ├── ReportController.java
│   └── HealthController.java
├── service/
│   ├── AuthService.java
│   ├── AttendanceService.java
│   ├── UserManagementService.java
│   ├── ReportService.java
│   └── SystemSettingsService.java
├── repository/
└── model/
```

### Frontend Web Modules
```text
frontend/
├── login.html
├── admin-dashboard.html
├── teacher-dashboard.html
├── css/
│   ├── main.css
│   ├── login.css
│   └── theme-corporate.css
├── js/
│   ├── config.js
│   ├── api.js
│   ├── auth.js
│   ├── layout.js
│   ├── admin.js
│   └── teacher.js
└── assets/
```

---

## System Modules

### Session-Windowed Attendance Engine
The Attendance Engine validates operator actions against configured 24-hour session schedules before committing status updates.
* **Inputs:**
  * Selected Department, Section, Batch, Date, and Session (`FN`, `AN`, `EV`)
  * Current system timestamp and active session schedule rules
  * Operator role privileges and assigned unit scope
* **Outputs:**
  * Filtered roster list with live status counters
  * Persisted attendance log entries stamped with `markedBy` operator identity
  * Real-time dashboard KPI recalculation

### Granular RBAC & Delegation Engine
The Access Control Engine enforces least-privilege governance across administrative and operational users.
* **Capabilities:**
  * Role assignment across `Admin`, `Co-Admin`, and `User` tiers
  * Toggleable 11-point permission matrix for Co-Admins
  * Cross-portal switching (`Attendance View` / `Admin Console`) for dual-authorized accounts
  * Mandatory Admin password verification on every privilege escalation or role edit

---

## Operational & Security Workflow

```mermaid
sequenceDiagram

participant Operator
participant Frontend_UI
participant Spring_Boot_API
participant H2_Database

Operator->>Frontend_UI: Click "Continue with Demo Profile" or Sign In
Frontend_UI->>Spring_Boot_API: POST /api/auth/login (localhost:8080)
Spring_Boot_API->>H2_Database: Validate Account & Load Role Permissions
H2_Database-->>Spring_Boot_API: User Profile, Role & 11 Granular Permissions
Spring_Boot_API-->>Frontend_UI: Signed JWT Token + Workspace Config

Operator->>Frontend_UI: Select Session (FN/AN/EV) & Cycle Student Status
Frontend_UI->>Spring_Boot_API: POST /api/attendance/mark (Bearer JWT)
Spring_Boot_API->>Spring_Boot_API: Verify Session Window & Operator Scope
Spring_Boot_API->>H2_Database: Save Attendance Record & Write Audit Log
H2_Database-->>Spring_Boot_API: Commit Confirmed
Spring_Boot_API-->>Frontend_UI: Updated Roster & KPI Summary
```

---

## Technology Stack

### Backend & Framework
* Java 17 (OpenJDK)
* Spring Boot 4.1.1 (Spring Web, Spring Security, Spring Data JPA)
* Gradle Build Tool (`gradlew`)
* Embedded Apache Tomcat (`localhost:8080`)

### Frontend & Visualization
* Vanilla JavaScript (ES6 Modules)
* Semantic HTML5 & Modular CSS3 (Light/Dark Theme Variables)
* Chart.js (Interactive Donut & Bar Analytics)

### Database & Migrations
* H2 Relational Database (Local Embedded Storage)
* Flyway Core (`V1` through `V20` versioned SQL migrations)

---

## Local Setup & Running on Localhost

This project runs completely locally on `http://localhost:8080` without requiring external cloud accounts or third-party servers.

### Prerequisites
* **Java Development Kit (JDK) 17** or newer installed and configured in `PATH`
* **Git** (optional, for cloning)

### Quick Start Steps

1. **Navigate to the project root directory:**
   ```bash
   cd attendance
   ```

2. **Start the Spring Boot server locally using Gradle:**
   * **Windows (PowerShell / CMD):**
     ```powershell
     .\gradlew.bat bootRun
     ```
   * **Linux / macOS:**
     ```bash
     ./gradlew bootRun
     ```

3. **Open the application in your browser:**
   * Navigate to **`http://localhost:8080/login.html`**
   * Click **Continue with Demo Profile** to enter the workspace immediately with 126 pre-seeded records, or sign in with configured administrator credentials.

4. **Run the automated test suite (optional):**
   ```powershell
   .\gradlew.bat test
   ```

---

## Project Structure

```text
attendance/
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
├── frontend/
│   ├── login.html
│   ├── admin-dashboard.html
│   ├── teacher-dashboard.html
│   ├── css/
│   ├── js/
│   └── assets/
├── src/
│   ├── main/
│   │   ├── java/jjcet/attendance/
│   │   │   ├── AttendanceSystemApplication.java
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── db/migration/
│   │       └── static/
│   └── test/
│       └── java/jjcet/attendance/
├── docs/
│   └── screenshots/
└── README.md
```

---

## Security Principles

The platform implements defense-in-depth controls across authentication, authorization, and data integrity:

* **Stateless JWT Authentication:** Every API call validates a signed JSON Web Token carrying user identity, role tier, and active status.
* **Admin Password Re-Verification:** Modifying user roles, toggling Co-Admin permissions, or changing administrative scopes requires re-entering the current Admin password before the backend accepts the mutation.
* **Server-Side Permission Enforcement:** UI visibility rules are mirrored by backend `@PreAuthorize` and service-layer permission checks so unauthorized API requests are rejected regardless of client state.
* **Session Window Integrity:** Operators can only record attendance during configured `FN`, `AN`, or `EV` time windows unless explicitly unlocked by an authorized administrator.
* **Immutable Audit Logging:** Administrative changes, role updates, and attendance overrides are recorded in the system audit log for accountability.

---

## Development Roadmap

### Phase 1 — Core Architecture & Database Schema
* Spring Boot 4 & Gradle project setup
* Flyway schema migrations (`V1`–`V20`) for departments, batches, sections, members, and attendance logs
* Automated demo dataset seeder (126 records)

### Phase 2 — Authentication & Granular RBAC
* JWT authentication flow and passwordless Demo Viewer mode
* Three-tier role hierarchy (`Admin`, `Co-Admin`, `User`) with 11 Co-Admin permissions
* Admin password confirmation guard on role updates

### Phase 3 — Operational & Administrative Portals
* Session-windowed Operator Attendance Portal (`FN`, `AN`, `EV`)
* Executive Admin Dashboard with Chart.js visualizations and KPI cards
* Cascading Member Registration and CSV bulk import support

### Phase 4 — Reporting, Settings & UI Polish
* Multi-filter Attendance Logs and PDF report generation
* Six-card Institutional System Settings console
* Unified corporate blue theme with Light/Dark mode support

---

## Future Vision

The long-term goal for **Axentra™ Workspace** is to expand its modular local-first architecture with automated CSV/Excel scheduled exports, biometric/QR check-in device bridges, customizable multi-branch organizational hierarchies, and predictive attendance shortage alerts.

---

## License

This project is currently under active development.  
All rights reserved.
