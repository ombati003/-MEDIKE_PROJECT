# Medike Pharmacy System - Developer Setup Manual (Java/MySQL)

This manual provides instructions for setting up the Medike Pharmacy System project locally after cloning it from the GitHub repository.  

This project is built using Java and MySQL.

## Table of Contents

1.  Prerequisites
2.  Cloning the Repository
3.   Setup:
   ```
    *   Project Structure Overview
    *   Database Setup (MySQL)
    *   Building (Maven)
    *   Running
   ```
5.  Developing
6.  Running
7.  Note


## 1. Prerequisites

Before you begin, ensure you have the following software installed on your system:

*   **Java Development Kit (JDK):** Version 11 recommended. Check with `java -version`.
*   **MySQL Server:** A running instance of MySQL. Note the root password or a dedicated user/password for the project.
*   **Maven:** A build tool. Check if installed with `mvn -v` (Maven). The project should include either a `pom.xml` (Maven).
*   **Git:** For version control. Check with `git --version`.
*   **VS Code (Recommended):** An IDE for Java development.

## 2. Cloning the Repository

1.  Open your terminal or command prompt.
2.  Navigate to the directory where you want to clone the repository.
3.  Run the following command:

    ```bash
    git clone https://github.com/Markide1/medike.git
    ```

4.  Navigate into the cloned directory:

    ```bash
    cd medike
    ```

## 3.  Setup

### 3.1 Project Structure Overview

Familiarize yourself with the project structure. Key directories typically include:

*   `src/main/java`: Contains the Java source code.
*   `src/main/resources`: Contains configuration files (e.g., `application.properties`).
*   `pom.xml` (Maven) Build configuration files.

## 3.2 Database Setup (MySQL)

1.  **Create the database:**

    ```sql
    CREATE DATABASE <database_name>;
    ```

    Replace `<database_name>` with the name you used in the `application.properties` file.

2.  **Import the database schema:** Use (`medike.sql`) defining the database schema. Import it into your MySQL database:

    ```bash
    mysql -u <database_username> -p <database_name> < medike.sql
    ```

    Or within MySQL:

    ```
    import medike.sql in the phpmyadmin or copy and paste it in the sql section.
    ```

3.  **Configure Database Connection:**
    *   Locate the `application.properties` file (usually in `src/main/resources`).
    *   Update the database connection properties with your MySQL credentials:

### 3.3 Building (Maven)

1.  Build the project using Maven:

    *   **Maven:**

        ```bash
        mvn clean install
        ```       
### 3.4 Running

1.  **Run the application:**

    *   **From your IDE (Vs Code) command line (after building):**
        *  **Maven:**

            ```bash
            mvn javafx:run
            ```

## 4. Developing:

1.  After git clone create a new branch -use your name
2.  That will be used to push the code.
3.  Remember we are using JAVA 11 and Maven 3.+, have these installed!

```
Admin Dashboard is set up and runs smoothly, it still needs further implementation.
Use it as a guide to implement other dashboards!

```

## 5. Running project:

```
mvn clean compile
```

```
mvn javafx:run
```

## 6. NOTE:

# CREATE OWN BRANCH BEFORE PROCEEDING WITH DEVELOPING AND ENSURE TO CHECK BEFORE GIT PUSH!


