# ECHO – Campus Lost & Found Management System

A console-based Java + MySQL application that helps students report lost/found items and lets an administrator review ownership claims.

## Features
- Student registration and login
- Report lost and found items
- Browse and search open reports
- Submit a claim for a found item
- Prevent a student from claiming their own found-item report
- Admin login and claim approval/rejection
- Admin can view reports and students
- Admin item statistics using Java Streams and lambda expressions

## Technology and Java concepts
- Core Java 17+
- OOP: classes, objects, encapsulation, constructors, getters
- Collections: `List` and `ArrayList`
- Lambda expressions and Streams: item statistics
- Exception handling and input validation
- JDBC with `Connection`, `PreparedStatement`, and `ResultSet`
- SQL transactions and row-level locking for claim submission/review
- MySQL 8+
- No Maven or Gradle

## 1. Requirements
- JDK 17 or newer
- MySQL Server 8+
- MySQL Connector/J (JDBC driver)

Check Java:
```powershell
java -version
javac -version
```

## 2. Create the database
1. Open MySQL Workbench or MySQL command line.
2. Open and execute `database/echo_db.sql`.
3. This creates the `echo_db` database and its tables.

## 3. Add MySQL Connector/J
The project includes a connector JAR in `lib`. If it is missing or incompatible with your Java installation, download the Platform Independent ZIP from:
https://dev.mysql.com/downloads/connector/j/

Extract it and copy `mysql-connector-j-<version>.jar` into `lib`.

## 4. Configure database login
Open `src/com/echo/config/DBConnection.java` and set `USER` and `PASSWORD` to your local MySQL credentials. The included defaults are `root` and an empty password; change these if your MySQL account uses a password.

## 5. Compile and run (PowerShell)
Open a terminal in the project root (the folder containing `src`, `lib`, and `database`).

Compile:
```powershell
New-Item -ItemType Directory -Force out | Out-Null
$jar = Get-ChildItem .\lib\mysql-connector-j-*.jar | Select-Object -First 1
if (-not $jar) { throw "MySQL Connector/J JAR not found in lib." }
javac -cp "$($jar.FullName)" -d out (Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object FullName)
```

Run:
```powershell
java -cp "out;$($jar.FullName)" com.echo.Main
```

## 6. First admin account
The SQL script inserts this initial demo admin if it does not already exist:
- Username: `admin`
- Password: `Admin@12345`

Change this password after your first successful admin login. The demo currently uses plain SHA-256 hashing to match the included database schema. SHA-256 is **not** a password-storage algorithm suitable for production because it is fast and unsalted; a real deployment should use a password-hashing algorithm such as BCrypt or Argon2 and store its salt/work parameters.

## 7. Testing checklist
- Register with valid details; verify the student row is inserted.
- Try blank fields, malformed email, and a password shorter than 8 characters.
- Log in with correct and incorrect credentials.
- Create LOST and FOUND reports; verify they appear in search and report history.
- Try claiming a non-existent item, a LOST item, and your own FOUND item; each should be rejected.
- Submit a valid claim and verify its status is `PENDING`.
- Log in as admin, review the pending claim, and verify both claim and item statuses change.
- Try reviewing the same claim again; it should be rejected because it is no longer pending.
- Check the Admin Item Statistics option and compare its totals with the item list.

## Design notes and limitations
- Claim submission and review use JDBC transactions. A row lock protects the selected item/claim while the transaction is being processed, helping prevent conflicting claim operations from concurrent database clients.
- The console application itself does not create Java worker threads; Java-level multithreading is not needed for this single-user-at-a-time terminal interface. Be ready to explain the distinction between database transaction/locking and Java concurrency.
- The application is an academic demonstration, not a production-ready campus service. It does not currently include image upload, email notifications, or a production-grade password hashing scheme.
