# 🩸 The Blood Bank – Management System
**IEM | UEM Kolkata · DBMS Java Assessment | April 2026**

| Field        | Value                          |
|--------------|--------------------------------|
| Language     | Core Java (Console Application)|
| Database     | MySQL                          |
| Connectivity | JDBC                           |

---

## Project Structure

```
BloodBank/
├── src/
│   ├── DBConnection.java   # JDBC singleton connection class
│   └── Main.java           # Menu-driven console application
├── schema.sql              # MySQL CREATE TABLE script
└── README.md
```

---

## Prerequisites

| Requirement | Version |
|---|---|
| JDK | 17+ (or 11+) |
| MySQL Server | 8.x |
| MySQL Connector/J | 8.x JAR |

Download the connector from:  
https://dev.mysql.com/downloads/connector/j/

---

## Setup Instructions

### Step 1 – Create the Database

Open MySQL Workbench or the MySQL CLI and run:

```sql
SOURCE /path/to/BloodBank/schema.sql;
```

Or paste the contents of `schema.sql` directly.

### Step 2 – Configure Credentials

Open `src/DBConnection.java` and update:

```java
private static final String URL      = "jdbc:mysql://localhost:3306/blood_bank_db?useSSL=false&serverTimezone=UTC";
private static final String USER     = "root";   // your MySQL username
private static final String PASSWORD = "";        // your MySQL password
```

### Step 3 – Compile

Place `mysql-connector-j-8.x.x.jar` in the `BloodBank/` folder, then:

```bash
# From the BloodBank/ directory
javac -cp ".;mysql-connector-j-8.x.x.jar" src/DBConnection.java src/Main.java -d out/
```

On Linux/macOS use `:` instead of `;`:

```bash
javac -cp ".:mysql-connector-j-8.x.x.jar" src/DBConnection.java src/Main.java -d out/
```

### Step 4 – Run

```bash
# Windows
java -cp "out;mysql-connector-j-8.x.x.jar" Main

# Linux / macOS
java -cp "out:mysql-connector-j-8.x.x.jar" Main
```

---

## Sample Interaction

```
====== Blood Bank System ======
1. Register Donor
2. Search Available Blood
3. Mark Unit as Used
4. View Stock Summary
5. Exit
================================
Enter choice: 1

--- Register New Donor ---
Enter donor name       : Arjun Sharma
Enter donor age        : 24
Enter blood group (e.g. A+, O-, B+, AB+): O+
[✔] Donor registered successfully! Donor ID: 1

Enter choice: 2

--- Search Available Blood ---
Enter blood group (e.g. O+): O+
Donor ID   Name                 Age   Donated On
--------------------------------------------------
1          Arjun Sharma         24    2026-04-08
--------------------------------------------------
Total available units for O+: 1

Enter choice: 4

--- Blood Stock Summary ---
Blood Group  Available Units
---------------------------
O+           1
---------------------------
TOTAL        1
```

---

## Features

| Feature | SQL Operation |
|---|---|
| Register Donor | `INSERT INTO donors ...` |
| Search Available Blood | `SELECT WHERE blood_group = ? AND status = 'available'` |
| Mark Unit as Used | `UPDATE donors SET status = 'used' WHERE donor_id = ?` |
| Stock Summary | `SELECT blood_group, COUNT(*) GROUP BY blood_group WHERE status='available'` |

---

## Constraints Met

- ✅ Core Java only (no Spring, Hibernate, or web frameworks)
- ✅ JDBC connectivity (no JPA / ORM)
- ✅ Menu-driven Scanner-based console UI
- ✅ No GUI
- ✅ `try-catch` for all SQL exceptions
- ✅ `PreparedStatement` used for all SQL queries
