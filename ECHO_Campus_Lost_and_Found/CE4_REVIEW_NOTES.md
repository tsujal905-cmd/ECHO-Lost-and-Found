# CE-4 Review Notes – ECHO

## Verified from the submitted ZIP
- 13 Java source files are present.
- MySQL schema script, Connector/J JAR, README, and compiled output are present.
- The original Java source compiled successfully with `javac` before changes.
- The project uses JDBC `PreparedStatement`, try-with-resources, DAO classes, model classes, `List`/`ArrayList`, and SQL transactions.
- The original ZIP does not contain a `.git` directory, so GitHub commit history and ownership cannot be verified from this archive.

## Changes made in this CE-4 preparation copy
1. Added an Admin menu option for item statistics using Java Streams and lambda expressions.
2. Added registration checks for null/blank values, email format, database field lengths, and a minimum 8-character password.
3. Added item report validation for required fields, field lengths, and `LOST`/`FOUND` report type.
4. Added claim-reason validation and blocked students from claiming their own FOUND report.
5. Expanded README with setup, run commands, Java concepts, test checklist, and honest limitations.

## Important limitations to understand before viva
- Passwords are currently SHA-256 hashed without a salt. This is acceptable only as a classroom demonstration and is not production-grade password storage. The README states this clearly.
- The console application does not implement Java threads or an ExecutorService. It uses database transactions and row-level locks to protect claim operations across concurrent database clients. Do not claim that the application implements Java multithreading.
- Image upload and the weighted EchoMatch score described in the original project idea are not present in the submitted source.
- GitHub repository URL and commit history must be supplied/verified separately.

## Verification
- All Java sources in this preparation copy compile successfully using the included MySQL Connector/J JAR.
- A live end-to-end database test was not performed in this environment. Run the README testing checklist against the student's local MySQL database before submission.
