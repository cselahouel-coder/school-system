# School Management System

▶️ **[Watch Demo Video (`Screen Recording 2026-12-12 204436.mp4`)](Screen%20Recording%202026-12-12%20204436.mp4)**

A complete, self-contained JavaFX 21 School Management System with Login, Students, Teachers, and Grades modules.

## Requirements

- JDK 21 (found at `C:\Program Files\JetBrains\PyCharm Community Edition 2024.2.1\jbr`)
- No global Maven required: the project includes the Maven Wrapper.

## Build & Run (single command)

From the `school-system` directory, run:

```powershell
# Set the JDK 21 (JetBrains JBR) as the JVM for the wrapper
$env:JAVA_HOME = "C:\Program Files\JetBrains\PyCharm Community Edition 2024.2.1\jbr"

# Compile
.\mvnw.cmd compile

# Launch the application
.\mvnw.cmd javafx:run
```

On first run, the Maven Wrapper downloads Maven and all JavaFX dependencies automatically (internet required once).

## Demo Credentials

- Username: `admin`
- Password: `admin123`

## Project Structure

```
src/main/java/com/school/
  MainApp.java                    - JavaFX Application entry point
  model/
    Person.java                   - Abstract base (id, firstName, lastName, email, phone)
    Student.java                  - Person + major, academicYear, gpa
    Teacher.java                  - Person + department, subjectTaught, hireDate
    GradeRecord.java              - studentId, studentName, subject, exam/lab scores, finalGrade, status
  service/
    SchoolDataStore.java          - Singleton CRUD datastore backed by ObservableList
  ui/
    LoginView.java                - Login screen
    DashboardView.java            - Main shell with header + TabPane
    StudentView.java              - Students module
    TeacherView.java              - Teachers module
    GradeView.java                - Grades module
src/main/resources/styles/theme.css - Modern academic blue/slate theme
```
