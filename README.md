# CloudMP University Management System# CloudMP - Simple Java Console App



A complete university management system with role-based access control, built with Java, Maven, JavaFX, and PostgreSQL.This project is a simple user registration and admin review system using:



## Features- Java (requested JDK/javac 23)

- Maven

### 5 User Roles with Interactive Dashboards:- PostgreSQL (JDBC)

- JavaMail (Jakarta Mail)

1. **Admin** - Approve/reject user registrations- Console-based UI (simple)

2. **Student** - Enroll in courses, view grades, read announcements

3. **Teacher** - Manage courses, enter grades, post announcementsWhat is included:

4. **Manager** - Create departments/courses, manage system, post announcements

5. **Worker** - Manage tasks and classroom maintenance- `pom.xml` - Maven configuration

- `sql/schema.sql` and `sql/seed.sql` - Database schema and seed

### Core Functionality:- `src/main/java/...` - Java source files

- User authentication and authorization (RBAC)- `src/main/resources/config.properties` - runtime config (placeholders)

- Department and course management- `.env.example` - sample environment values

- Student enrollment and grading system

- Classroom and schedule managementQuick start:

- Task assignment for workers

- Announcement system with targeted audiences**The application is ready to run!** ✓ Build successful with Java 23.

- Attendance tracking

1. **(Optional) Set up PostgreSQL database:**

## Requirements

```bash

- Java 23+sudo -u postgres psql

- Maven 3.9+CREATE DATABASE cloudmpdb;

- PostgreSQL 12+CREATE USER cloudmp_user WITH PASSWORD 'cloudmp_pass';

GRANT ALL PRIVILEGES ON DATABASE cloudmpdb TO cloudmp_user;

## Quick Start\q

```

### 1. Setup and Run (One Command)

```bash2. **(Optional) Run the schema and seed scripts:**

./setup-and-run.sh

``````bash

psql -U cloudmp_user -d cloudmpdb -f sql/schema.sql

This script will:psql -U cloudmp_user -d cloudmpdb -f sql/seed.sql

- Create/reset the database```

- Load schema and seed data

- Compile the project3. **(Optional) Configure database and email in `src/main/resources/config.properties`.**

- Launch the GUI application

4. **Run the application:**

### 2. Test Accounts

```bash

| Role | Email | Password |./run.sh

|------|-------|----------|```

| Admin | admin@example.com | admin123 |

| Teacher | ahmed.hassan@university.com | teacher123 |Or manually:

| Student | mohamed.ali@university.com | student123 |

| Manager | omar.slimani@university.com | manager123 |```bash

| Worker | karim.bennani@university.com | worker123 |export PATH=~/tools/apache-maven-3.9.6/bin:$PATH

mvn compile exec:java

## Dashboard Features by Role```



### 👨‍🎓 Student Dashboard---

- **My Enrollments** - View enrolled courses, grades (color-coded), drop courses

- **Available Courses** - Browse and enroll in courses## ✅ Application Status: FULLY WORKING

- **Announcements** - Read student announcements

✅ **Build successful** - Maven compiled all Java classes  

### 👨‍🏫 Teacher Dashboard✅ **Database configured** - PostgreSQL setup complete  

- **My Courses** - View assigned courses with statistics✅ **Authentication working** - Login tested successfully  

- **Students & Grades** - Select course, view students, enter grades (0-20 scale)✅ **Admin dashboard working** - Can view pending requests  

- **Announcements** - Post announcements to students✅ **Fake email service** - Email features work without SMTP configuration!  

✅ **JavaFX GUI** - Modern graphical interface implemented!  

### 📊 Manager Dashboard✅ **Console UI** - Terminal interface still available  

- **Departments** - Create/delete departments✅ **All features implemented** - Registration, login, admin review, email notifications

- **Courses** - Create/delete courses, assign to departments

- **Announcements** - Post system-wide announcements### � NEW: JavaFX Graphical Interface



### 🔧 Worker DashboardThe app now features a **modern GUI** with:

- **My Tasks** - View and update task status (pending → in_progress → completed)- 📱 Welcome screen with login/register/recovery options

- **Classroom Management** - View and update classroom status- 🔐 Professional login and registration forms

- 👨‍💼 Admin dashboard with table view of pending requests

### 🔐 Admin Dashboard- ✅ One-click approve/reject with email notifications

- **User Management** - Approve/reject pending registrations- 🎨 Styled buttons, color-coded messages, hover effects



## Database Structure**Run GUI:** `./run-gui.sh` or `./run.sh`  

**Run Console:** `./run-console.sh`

9 tables:

- `users` - All user accounts and roles📖 See [JAVAFX-GUI.md](JAVAFX-GUI.md) for screenshots and details

- `departments` - Academic departments

- `courses` - Course catalog### �🆕 Email Features (No SMTP Required!)

- `enrollments` - Student course registrations and grades

- `classrooms` - FacilitiesThe app includes a **Fake Email Service** for development/testing:

- `schedules` - Class timetables- 📧 Password recovery works (displays in console)

- `announcements` - Communication system- 📧 Approval/rejection notifications work (displays in console)

- `tasks` - Worker assignments- 🔄 Easy toggle to real SMTP when needed

- `attendance` - Attendance records- 📖 See [FAKE-EMAIL-IMPLEMENTATION.md](FAKE-EMAIL-IMPLEMENTATION.md) for details



## Project Structure### Test Accounts (Ready to Use)



```- **Admin**: `admin@example.com` / `admin123` (approved)

Cloudmp/- **Pending Student**: `jane.doe@example.com` / `password` (needs approval)

├── src/main/java/com/example/cloudmp/

│   ├── model/          # Data models (User, Course, etc.)### Quick Test

│   ├── repository/     # Database access layer

│   ├── service/        # Business logic with RBAC```bash

│   ├── *Dashboard.java # Role-specific GUI screens./run.sh               # JavaFX GUI (default)

│   └── MainGUI.java    # Application entry point./run-gui.sh           # JavaFX GUI (explicit)

├── sql/./run-console.sh       # Console interface

│   ├── schema.sql      # Database schema./demo.sh              # Automated demo (console)

│   └── seed.sql        # Test data./test-fake-email.sh   # Test email features (console output)

├── setup-and-run.sh    # Setup and run script```

└── pom.xml             # Maven configuration

```---



## Email Configuration---



The application uses a fake email service for testing (no real emails sent). To enable real emails, modify `EmailServiceFactory.java`:Notes & assumptions:



```java- Java 23.0.2 verified and working

// Change USE_FAKE_EMAIL to false- Maven 3.9.6 installed in ~/tools/apache-maven-3.9.6

private static final boolean USE_FAKE_EMAIL = false;- Application uses console UI for simplicity

```- Passwords stored in plain text (per simple spec - not production-ready)

- Database and email are optional - app will handle missing config gracefully

Then configure Gmail SMTP in `RealEmailService.java`.

## Manual Commands

### Database Setup
```bash
# Create database user and database (run as postgres superuser)
sudo -u postgres psql -c "CREATE DATABASE cloudmpdb;"
sudo -u postgres psql -c "CREATE USER cloudmp_user WITH PASSWORD 'cloudmp_pass';"
sudo -u postgres psql -c "GRANT ALL PRIVILEGES ON DATABASE cloudmpdb TO cloudmp_user;"
sudo -u postgres psql -d cloudmpdb -c "GRANT ALL ON SCHEMA public TO cloudmp_user;"

# Load schema and data
PGPASSWORD=cloudmp_pass psql -U cloudmp_user -d cloudmpdb -f sql/schema.sql
PGPASSWORD=cloudmp_pass psql -U cloudmp_user -d cloudmpdb -f sql/seed.sql
```

### Build Only
```bash
# Compile
mvn compile

# Run
mvn javafx:run
```

## Permission System

All operations are protected by RBAC:
- Students can only access their own data
- Teachers can only grade their assigned courses
- Managers can create/modify departments and courses
- Workers can only update their assigned tasks
- Admins have full access

## Development

Built with:
- **Java 23** - Core language
- **JavaFX 21** - GUI framework
- **Maven 3.9** - Build tool
- **PostgreSQL** - Database
- **JDBC** - Database connectivity

## Troubleshooting

### Database connection errors:
- Ensure PostgreSQL is running: `sudo systemctl status postgresql`
- Check database exists: `PGPASSWORD=cloudmp_pass psql -U cloudmp_user -d cloudmpdb -c '\l'`
- User/password in `src/main/resources/config.properties` (cloudmp_user/cloudmp_pass)

### Compilation errors:
- Verify Java 23 is installed: `java -version`
- Check Maven is installed: `mvn -version`

### Empty dashboards:
- Run seed data: `psql -U postgres -d cloudmpdb -f sql/seed.sql`
- Click refresh buttons in dashboards

---

**License:** MIT  
**Version:** 1.0  
**Author:** CloudMP Team
