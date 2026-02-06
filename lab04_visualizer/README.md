# lab04_visualizer - Maritime Visualization System

**Author:** Michał Ramus

A multi-module JavaFX application for visualizing maritime data including ships, ports, and vessel information with HTTP API integration.

## Description

This project consists of two modules:
- **lab04_visualizer_client** - HTTP client library for fetching maritime data from external APIs
- **lab04_visualizer_gui** - JavaFX graphical user interface for displaying and interacting with maritime data

## Prerequisites

- Java 25 or higher
- Maven 3.6+
- JavaFX 21.0.6

## Building

Build the entire project from the parent directory:

```bash
cd lab04_visualizer
mvn clean install
```

This will build both the client library and the GUI application.

## Running

### GUI Application

Run the JavaFX GUI application using one of the following methods:

#### Method 1: Using Maven
```bash
cd lab04_visualizer_gui
mvn javafx:run
```

#### Method 2: Using the JAR file
```bash
java -jar lab04_visualizer_gui/target/lab04_visualizer_gui-1.0-SNAPSHOT-shaded.jar
```

### Client Library Standalone

The client module can also be run standalone for testing API connectivity:

```bash
cd lab04_visualizer_client
mvn exec:java -Dexec.mainClass="ovh.ramus.Main"
```

## Project Structure

```
lab04_visualizer/
├── lab04_visualizer_client/    # HTTP client module
│   └── src/main/java/
│       └── ovh/ramus/          # API client implementation
└── lab04_visualizer_gui/       # JavaFX GUI module
    └── src/main/java/
        └── ovh/ramus/
            ├── Launcher.java           # Entry point
            └── MaritimeApplication.java # JavaFX application
```

## Features

- HTTP API integration for maritime data
- JavaFX-based graphical user interface
- Ship and port information visualization
- JSON data parsing using Gson

## Screenshots

<!-- TODO: Add screenshots of the application -->

### Main View
![Main Application View](screenshots/main_view.png)

### Ship Details
![Ship Details View](screenshots/ship_details.png)

### Port Information
![Port Information View](screenshots/port_info.png)

## Technologies Used

- Java 25
- JavaFX 21.0.6
- Maven (Multi-module project)
- Gson - JSON parsing
- Lombok - Code generation
