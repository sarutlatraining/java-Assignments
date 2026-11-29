# Student Management System (Java console + MySQL)

A console application that manages students and stores them in MySQL using JDBC.
All code is in one file: `src/com/chandra/StudentManagementSystem.java`.

## Features

- Add, delete (OTP verified), update, display and search students
- Report card, marks summary and rankings
- Undo last delete, export, backup and restore
- Java concepts demo: datatypes, operators, strings, exceptions, threads,
  collections, Math calculator, date and time

## Java concepts used

OOP (encapsulation, abstraction, inheritance, polymorphism), interfaces, abstract classes,
enums, exceptions (custom), multi-threading, Collections framework, java.io, JDBC.

## Requirements

- Java 8 or newer
- MySQL 8 running on `localhost:3306`
- MySQL Connector/J jar in the `lib` folder

## Setup

1. Create the database (once):

   ```sql
   CREATE DATABASE thirdbatchdb;
   ```

   The `sms_student` table is created automatically on first run (see `create_table.sql`).

2. Run it:
   - **Eclipse:** right-click `StudentManagementSystem.java` → Run As → Java Application
   - **Windows:** double-click `Run.bat`

3. Press Enter to accept the default URL and user, then type your MySQL password.
