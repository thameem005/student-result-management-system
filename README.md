# 📚 Student Result Management System

A console-based backend system built in **pure Java** to manage student academic records — demonstrating JDBC, OOP design patterns, and Java Multithreading with `ExecutorService`.

---

## ✨ Features

- **Full CRUD** — Create, Read, Update, Delete for Students, Subjects, and Results
- **OOP Architecture** — Clean separation of Model → DAO → Service layers
- **SQL Injection Prevention** — Every query uses `PreparedStatement`
- **Custom Exception Handling** — `StudentNotFoundException`, `ValidationException`, `DatabaseException`
- **Input Validation** — All user input validated before reaching the database
- **Concurrent Report Generator** — Uses `ExecutorService` with a fixed thread pool to generate bulk student reports in parallel
- **Formatted Console UI** — Color-coded output with ANSI escape codes, tables, and progress tracking

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────┐
│                  Main (Console UI)                  │
└──────────────────────┬──────────────────────────────┘
                       │
         ┌─────────────▼──────────────┐
         │      Service Layer          │  ← Business Logic + Validation
         │  StudentService             │
         │  ResultService              │
         └─────────────┬──────────────┘
                       │
         ┌─────────────▼──────────────┐
         │        DAO Layer            │  ← Data Access (JDBC)
         │  StudentDAOImpl             │
         │  ResultDAOImpl              │
         │  SubjectDAOImpl             │
         └─────────────┬──────────────┘
                       │
         ┌─────────────▼──────────────┐
         │       MySQL Database        │
         │   students | subjects       │
         │   results                   │
         └────────────────────────────┘
```

### Key OOP Principles Applied

| Principle | Where |
|---|---|
| **Encapsulation** | All models use private fields with getters/setters |
| **Abstraction** | `StudentDAO`, `ResultDAO` interfaces hide implementation details |
| **Inheritance** | Custom exceptions extend `RuntimeException` |
| **Polymorphism** | Service layer works with DAO interfaces, not concrete classes |

---

## 🧵 Multithreading — Concurrent Report Generator

The `ConcurrentReportGenerator` uses `ExecutorService` to generate bulk reports in parallel:

```java
ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);

for (Student student : students) {
    Callable<StudentReport> task = () -> resultService.generateReport(student.getId());
    futures.add(executor.submit(task));
}

// Harvest results
for (Future<StudentReport> future : futures) {
    StudentReport report = future.get(30, TimeUnit.SECONDS);
    reports.add(report);
}
```

**Why it matters:** Sequential report generation for N students takes `O(N × query_time)`. Concurrent generation with a thread pool of size T reduces wall-clock time to `O(N/T × query_time)` — significantly faster for large datasets.

**Thread safety:** `AtomicInteger` tracks progress without race conditions. Each task gets its own JDBC connection via `DatabaseConfig.getConnection()`.

---

## 🛠️ Tech Stack

| Component | Technology |
|---|---|
| Language | Java 17 |
| Database | MySQL 8 |
| DB Access | JDBC (`PreparedStatement`) |
| Concurrency | `ExecutorService`, `Future<T>`, `AtomicInteger` |
| Build | Maven |
| No frameworks | Pure Java — no Spring, no Hibernate |

---

## 🚀 How to Run

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8 running locally

### Step 1 — Set up the database

Open MySQL CLI or MySQL Workbench and run:
```sql
source sql/schema.sql
```
This creates the `student_result_db` database and loads sample data automatically.

### Step 2 — Configure credentials

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```
Edit `db.properties` and set your MySQL password:
```properties
db.password=your_mysql_password
```

### Step 3 — Build the project

```bash
mvn clean package
```
This produces a single fat JAR at `target/student-result-system.jar` with MySQL driver bundled.

### Step 4 — Run

```bash
java -jar target/student-result-system.jar
```

You'll see the main menu:
```
╔════════════════════════════════════════════════════════════╗
║  Student Result Management System                          ║
╚════════════════════════════════════════════════════════════╝

╔══ MAIN MENU ══════════════╗
  1. Student Management
  2. Result Management
  3. Reports
  0. Exit
╚═══════════════════════════╝
```

### Running in IntelliJ IDEA

1. Open the project folder in IntelliJ → it auto-detects the `pom.xml`
2. Copy `db.properties.example` → `db.properties`, set password
3. Right-click `Main.java` → **Run 'Main.main()'**

---

## 📁 Project Structure

```
student-result-system/
├── sql/
│   └── schema.sql               ← DB schema + sample data
├── src/main/
│   ├── java/com/thameem/student/
│   │   ├── Main.java            ← Entry point / console UI
│   │   ├── config/
│   │   │   └── DatabaseConfig.java     ← Singleton DB connection
│   │   ├── model/
│   │   │   ├── Student.java
│   │   │   ├── Subject.java
│   │   │   ├── Result.java             ← Grade logic (O/A+/A/B+...)
│   │   │   └── StudentReport.java
│   │   ├── dao/
│   │   │   ├── StudentDAO.java         ← Interface
│   │   │   ├── ResultDAO.java
│   │   │   ├── SubjectDAO.java
│   │   │   └── impl/
│   │   │       ├── StudentDAOImpl.java ← Full JDBC implementation
│   │   │       ├── ResultDAOImpl.java
│   │   │       └── SubjectDAOImpl.java
│   │   ├── service/
│   │   │   ├── StudentService.java
│   │   │   ├── ResultService.java
│   │   │   └── impl/
│   │   │       ├── StudentServiceImpl.java
│   │   │       └── ResultServiceImpl.java
│   │   ├── report/
│   │   │   └── ConcurrentReportGenerator.java  ← Multithreading
│   │   ├── exception/
│   │   │   ├── StudentNotFoundException.java
│   │   │   ├── ValidationException.java
│   │   │   └── DatabaseException.java
│   │   └── util/
│   │       ├── InputValidator.java
│   │       └── ConsoleFormatter.java   ← ANSI colors + tables
│   └── resources/
│       ├── db.properties.example
│       └── db.properties        ← (gitignored — you create this)
└── pom.xml
```

---

## 🔐 Security Notes

- All SQL queries use `PreparedStatement` — no string concatenation, no SQL injection risk
- `db.properties` is `.gitignore`d — credentials never committed to Git
- MySQL `FOREIGN KEY` with `ON DELETE CASCADE` maintains referential integrity

---

## 👨‍💻 Author

**Mohamed Thameem K**  
B.Tech CSE — B.S. Abdur Rahman Crescent Institute of Science and Technology, Tamil Nadu  
[LinkedIn](https://linkedin.com/in/mohamed-thameem-93820b322) • thameemmohamed770@gmail.com
