# ScholarBridge — clean Java + MySQL version

ScholarBridge is a local scholarship **discovery** application. Students can browse scholarships, check eligibility using marks/family income/course, and bookmark scholarships. Admin can add, view and delete scholarship records.

**Not included:** scholarship applications, application submission, or application tracking. There is deliberately no `applications` table, `Application.java`, or `ApplicationDAO.java`.

## Technology
- Java 17
- Maven
- MySQL 8+
- JDBC with MySQL Connector/J
- Built-in Java `HttpServer` (no Spring Boot and no separate external API server)
- HTML, CSS and JavaScript frontend
- `ExecutorService` thread pool in Java to handle concurrent browser requests

## 1. Prerequisites
Install Java 17 or later, Maven, and MySQL Server. Confirm these work in a terminal:

```bash
java -version
mvn -version
```

## 2. Create the database
1. Open MySQL Workbench and connect to your local MySQL server.
2. Open `src/main/resources/schema.sql` and execute the whole script.
3. It creates/uses the `scholarbridge` database and the `students`, `scholarships`, and `saved_scholarships` tables. It inserts 11 sample scholarships if their names/criteria are not already present.
4. No existing database or table is dropped.

Check the records:

```sql
USE scholarbridge;
SELECT * FROM scholarships;
```

If you already have a `scholarbridge` database, the script creates missing tables and adds sample records without deleting your existing records. If your existing tables have a different structure, back them up and align them with the schema before running the app.

## 3. Configure MySQL login
The app reads these environment variables:
- `SCHOLARBRIDGE_DB_USER` (default: `root`)
- `SCHOLARBRIDGE_DB_PASSWORD` (default: blank)
- `SCHOLARBRIDGE_DB_URL` (default: `jdbc:mysql://localhost:3306/scholarbridge?useSSL=false&serverTimezone=UTC`)

Easiest on Windows: double-click `run.bat` from the extracted project folder, enter your MySQL root password when prompted, and press Enter. The launcher automatically changes to the project directory before running Maven. The password is only set for that command window; it is not saved in source code.

Alternatively, in PowerShell:

```powershell
$env:SCHOLARBRIDGE_DB_USER = "root"
$env:SCHOLARBRIDGE_DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
mvn compile exec:java
```

If your MySQL password is blank, leave `SCHOLARBRIDGE_DB_PASSWORD` empty.

## 4. Start the app
From the folder containing `pom.xml`, run:

```bash
mvn compile exec:java
```

Wait for these messages:

```text
MySQL connection successful.
ScholarBridge is running: http://localhost:8080
```

Open **http://localhost:8080** in your browser (or **http://localhost:8081** if port 8080 was already occupied; the terminal tells you which port was selected). Keep the terminal open while using the website. Press `Ctrl+C` to stop it.

Do not use Live Server. The Java server serves the HTML/CSS/JS and handles the local requests.

## 5. Demo flow
- Student: enter name, email, course, marks and annual family income, then choose Explore scholarships.
- Discover: shows all scholarships.
- For me: shows records meeting all three rules: marks >= minimum percentage, family income <= maximum family income, and course matches (or is `Any`).
- Saved scholarships: bookmark and unbookmark records.
- Admin: choose Admin on the login screen. Demo PIN: `2468`. Admin can add and delete scholarship records.

For 91% marks, ₹4,00,000 income and B.Tech, the included sample data should return 7 matches. This assumes the Women in Technology sample is treated as course/marks/income eligibility only; no gender field or gender restriction is implemented in this project.

## Project structure

```text
src/main/java/com/scholarbridge/
  Main.java
  dao/ScholarshipDAO.java
  model/Scholarship.java
  model/Student.java
  server/WebServer.java
  util/DBConnection.java
src/main/resources/
  schema.sql
  static/index.html
  static/css/style.css
  static/js/app.js
pom.xml
run.bat
```

## Troubleshooting
- **Admin dashboard says `Invalid request: Missing number: marks`:** use this corrected build. Admin sessions do not submit student eligibility data; only student sessions call the eligibility endpoint.
- **Cannot delete `target` / Maven clean fails:** stop the Java process, close any running app, then retry. `mvn compile exec:java` does not require `mvn clean`.
- **Access denied / communications link failure:** check MySQL Server is running and the username/password/port are correct.
- **Unknown column:** ensure the database uses the exact column names in `schema.sql`: `scholarship_name`, `min_percentage`, `max_family_income`, and `course`.
- **Port 8080 already in use:** the app automatically tries port 8081.
