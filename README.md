# BioForensic Attendance System

Offline Digital Forensic Fingerprint Attendance and Student Analytics System.

## Current prototype
This is an offline Java Swing desktop application. It includes:
- Dashboard with student and daily attendance summaries
- Student registration and search
- Attendance recording with duplicate-per-day prevention
- Attendance report and CSV export
- Local CSV storage in the `data` folder

## Technology
- Java (JDK 8 or later)
- Java Swing and AWT
- CSV file storage
- Git and GitHub

## Run the application

Open a terminal in the project folder and run:

```bash
javac -d out src/BioForensicAttendanceSystem.java
java -cp out BioForensicAttendanceSystem
```

The application creates `data/students.csv` and `data/attendance.csv` automatically.

## Important biometric limitation
The current prototype does NOT capture, store, or verify fingerprints. The attendance screen uses a demo Student ID confirmation step. Real fingerprint support requires compatible scanner hardware, its vendor SDK/API, secure biometric processing, and an appropriate consent and privacy process. Do not describe the demo ID check as fingerprint authentication.

## Suggested future improvements
- Real fingerprint scanner integration using a supported vendor SDK
- Admin login with secure password hashing
- Database migration to SQLite or MySQL
- Role-based access and audit logs
- Date-range reports and charts
- Automated backup and data retention controls

## Data privacy
Use fictional student records while testing. Do not upload real student personal information or biometric data to a public GitHub repository.
