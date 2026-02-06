# lab2-Fajerki - Holes and Covers Problem

**Author:** Michał Ramus

A Java application that solves the holes and covers problem - an algorithmic challenge involving geometric calculations to determine optimal cover placement for holes.

## Description

This project implements an algorithm to solve the problem of covering holes with rectangular covers. The application reads hole and cover specifications from input files and calculates the optimal placement strategy.

## Prerequisites

- Java 25 or higher
- Maven 3.6+
- Lombok (included as dependency)

## Input Files

The application uses two input files:

- **holes.txt** - Contains hole specifications (ID, size)
- **covers.txt** - Contains cover specifications (ID, dimensions, position)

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
mvn exec:java
```

### Method 2: Using the JAR file
```bash
java -jar target/lab2-Fajerki-1.0-SNAPSHOT.jar
```

### Method 3: Direct execution
```bash
java -cp target/classes ovh.ramus.Main
```

## Project Structure

```
src/
  main/
    java/
      holesCoversProblem/   # Problem domain classes
      ovh/ramus/            # Main application
      utils/                # Utility classes
covers.txt                  # Input file with cover data
holes.txt                   # Input file with hole data
```

## Technologies Used

- Java 25
- Maven
- Lombok - Reduces boilerplate code with annotations
