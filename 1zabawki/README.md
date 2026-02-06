# 1zabawki - Toys Application

**Author:** Michał Ramus

A simple Java application demonstrating basic Object-Oriented Programming concepts using a toys domain model.

## Description

This project implements fundamental OOP principles including classes, inheritance, polymorphism, and encapsulation using toys as the domain model.

## Prerequisites

- Java 23 or higher
- Maven 3.6+

## Building

Build the project using Maven:

```bash
mvn clean package
```

This will create an executable JAR file in the `target/` directory.

## Running

Run the application using one of the following methods:

### Method 1: Using Maven
```bash
mvn exec:java -Dexec.mainClass="org.example.Main"
```

### Method 2: Using the JAR file
```bash
java -jar target/1zabawki-1.0-SNAPSHOT.jar
```

### Method 3: Direct execution
```bash
java -cp target/classes org.example.Main
```

## Project Structure

```
src/
  main/
    java/
      org/example/
        Main.java       # Main entry point
      toys/             # Toys domain classes
```

## Technologies Used

- Java 23
- Maven
