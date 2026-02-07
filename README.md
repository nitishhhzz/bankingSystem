# Java Banking System (JDBC + MySQL)

A simple **console-based Banking System** built using **Java** and **MySQL (JDBC)**.  
This project supports account creation, balance checking, and money transfer.

---

## 🚀 Features
- Create new bank accounts
- Check account balance
- Transfer money between accounts
- Uses MySQL transactions (commit & rollback)

---

## 🛠 Technologies Used
- Java (JDK 17+)
- MySQL
- JDBC (MySQL Connector/J)

---

## 📂 Database Setup

Run the following SQL in MySQL:

```sql
CREATE DATABASE banking_db;
USE banking_db;

CREATE TABLE users (
    account_no INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    balance DOUBLE NOT NULL
);
