
# 📚 BBAU Library Management System

A web-based Library Management System developed for Babasaheb Bhimrao Ambedkar University (BBAU), Lucknow.

This project helps students and librarians manage library activities digitally, including book management, issuing and returning books, student records, fine collection and library reports.

## 🛠️ Technology Stack

| Technology | Version / Purpose |
|---|---|
| Java | JDK 21 |
| Backend | Jakarta Servlets |
| Frontend | HTML5, CSS3 |
| Database | MySQL 8.0 |
| Connectivity | JDBC |
| Server | Apache Tomcat 11 |
| IDE | Eclipse IDE |
| Security | PBKDF2WithHmacSHA256 |

## ✨ Features

### Student Module
- Student Login
- View Available Books
- Search Books
- View Issued Books
- Check Return Status

### Librarian Module
- Librarian Login
- Add, Update and Delete Books
- Manage Student Records
- Issue and Return Books
- Fine Collection
- Library Reports
- View Overdue Books

## 💰 Library Rules
- Book Issue Duration: 15 Days
- Late Fine: ₹10 per day
- Fine Calculation based on overdue days

## 🏗️ Project Architecture

The project follows a layered architecture:

- **Model:** Represents application data.
- **Interface:** Defines application operations.
- **DAO:** Handles database operations.
- **Servlet:** Handles HTTP requests and responses.
- **Utility:** Manages database connectivity and password security.

## 📁 Project Structure

```text
BBAU-Library-Management/
│
├── .settings/
├── build/
├── lib/
├── src/
│   └── main/
│       ├── java/
│       └── webapp/
│
├── .classpath
└── .project
```

## 🗄️ Database Configuration

Database Name: `bbau_library`

Main Tables:
- books
- students
- librarians
- transactions

Configure your local MySQL credentials in `DBConnection.java`.

Do not upload database passwords or private student information.

## ⚙️ Installation and Setup

### 1. Clone Repository

Open Terminal or Command Prompt:

```bash
git clone https://github.com/nilesh99180-coder/BBAU-Library-Management.git
```

### 2. Open in Eclipse

1. Open Eclipse IDE.
2. Select File → Import.
3. Choose Existing Projects into Workspace.
4. Select the cloned project folder.
5. Click Finish.

### 3. Configure Database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE bbau_library;
USE bbau_library;
```

Import the project's SQL script if available, or create the required tables.

### 4. Configure MySQL Connection

Update database credentials in `DBConnection.java`.

Example:

```java
private static final String URL =
    "jdbc:mysql://localhost:3306/bbau_library";

private static final String USER = "root";

private static final String PASSWORD = "YOUR_PASSWORD";
```

Replace `YOUR_PASSWORD` with your local MySQL password. Never upload the actual password to GitHub.

### 5. Configure Apache Tomcat

1. Open Eclipse.
2. Go to Window → Show View → Servers.
3. Add Apache Tomcat 11.
4. Configure the Tomcat installation directory.
5. Add the LMS project to the server.

### 6. Run the Application

In Eclipse:

```text
Right Click Project
       ↓
Run As
       ↓
Run on Server
       ↓
Select Apache Tomcat 11
       ↓
Finish
```

### 7. Open in Browser

```text
http://localhost:8080/BBAU-Library-Management/
```

Note: Use the actual context path shown by Eclipse/Tomcat if it is different.

## 🔐 Security Features

- Password Hashing using PBKDF2WithHmacSHA256.
- Session-Based Authentication.
- Separate Student and Librarian Access.
- JDBC Database Connectivity.

## 🎯 Project Objective

To replace traditional manual library management with a digital platform that improves efficiency, accuracy and accessibility.

## 👨‍💻 Developed By

**Nilesh Kumar**

B.Tech – Computer Science and Engineering

**University:** Babasaheb Bhimrao Ambedkar University (BBAU), Lucknow

---

⭐ Thank you for visiting this project!
