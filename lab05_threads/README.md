# lab05_threads - Multithreading Visualization

**Author:** Michał Ramus

A JavaFX application demonstrating multithreading concepts with visual representation of concurrent execution patterns.

## Description

This project provides an interactive JavaFX GUI to visualize and understand multithreading concepts in Java, including thread creation, synchronization, and concurrent execution patterns.

## Prerequisites

- Java (compatible version)
- Maven 3.6+
- JavaFX 21.0.6
- JUnit 5.12.1 (for testing)

## Building

Build the project using Maven:

```bash
cd lab05_threads/lab05_threads
mvn clean package
```

This will create an executable JAR file in the `target/` directory.

## Running

Run the JavaFX application using one of the following methods:

### Method 1: Using Maven
```bash
cd lab05_threads/lab05_threads
mvn javafx:run
```

### Method 2: Using the JAR file
```bash
cd lab05_threads/lab05_threads
java -jar target/lab05_threads-1.0-SNAPSHOT.jar
```

## Project Structure

```
lab05_threads/
└── lab05_threads/
    ├── src/
    │   └── main/
    │       ├── java/
    │       │   └── ovh/ramus/lab05_threads/
    │       │       └── ThreadsApplication.java  # JavaFX application
    │       └── resources/                       # FXML layouts and resources
    └── pom.xml
```

## Features

- Visual demonstration of multithreading concepts
- Interactive JavaFX user interface
- Real-time thread execution visualization
- Synchronization and concurrency examples

## Screenshots

<!-- TODO: Add screenshots of the application -->

### Main Interface
![Main Application Interface](screenshots/main_view.png)

### Thread Execution Visualization
![Thread Execution View](screenshots/thread_execution.png)

### Synchronization Demo
![Synchronization Demo](screenshots/synchronization.png)

## Technologies Used

- Java
- JavaFX 21.0.6
- Maven
- JUnit 5 - Unit testing

## Learning Objectives

This project demonstrates:
- Thread creation and lifecycle
- Concurrent execution patterns
- Thread synchronization mechanisms
- Race conditions and their prevention
- Visual representation of parallel execution
