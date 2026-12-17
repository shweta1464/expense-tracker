# Expense Tracker

## 1. Project Introduction

Expense Tracker is a web-based application developed using Java and Spring Boot. It helps users manage their income and expenses, monitor their balance, set monthly budgets, and analyse their spending.

## 2. Features

- User Registration and Login
- Dashboard displaying total income, expenses and balance
- Add Income
- Add Expense
- View, Edit and Delete Expenses
- Monthly Budget Management
- Expense Analysis with Charts
- MySQL Database Connectivity

## 3. Technologies Used

- **Programming Language:** Java
- **Backend Framework:** Spring Boot
- **Database:** MySQL 8.0
- **Database Connectivity:** Spring Data JPA
- **Frontend:** HTML, CSS, Thymeleaf
- **Build Tool:** Maven

## 4. Software Requirements

Install the following software before running the project:

1. Java JDK 21 or later
2. MySQL Server 8.0
3. MySQL Workbench (optional, for database management)
4. Visual Studio Code or any Java IDE

## 5. Project Setup Instructions

### Step 1: Clone the Repository

Clone or download the project from GitHub:

https://github.com/shweta1464/expense-tracker

### Step 2: Open the Project

Open the downloaded project folder in Visual Studio Code.

### Step 3: Create the MySQL Database

Open MySQL Workbench and execute the following SQL command:

```sql
CREATE DATABASE expense_tracker_spring;
```

### Step 4: Configure Database Password

The application uses an environment variable named `DB_PASSWORD` for the MySQL password.

Open the VS Code PowerShell terminal and execute:

```powershell
$env:DB_PASSWORD="your_mysql_password"
```

Replace `your_mysql_password` with your actual MySQL password.

**Note:** The `.env.example` file is provided as a reference. Spring Boot does not automatically load `.env` files in this project.

### Step 5: Run the Application

In the same PowerShell terminal, execute:

```powershell
.\mvnw.cmd spring-boot:run
```

Wait until the application starts successfully.

### Step 6: Open the Application

Open your web browser and visit:

http://localhost:8081

## 6. Database Configuration

- **Database Name:** expense_tracker_spring
- **Database Type:** MySQL
- **MySQL Port:** 3306
- **Application Port:** 8081

## 7. Project Status

The project is currently under development and testing.

## 8. GitHub Repository

https://github.com/shweta1464/expense-tracker

