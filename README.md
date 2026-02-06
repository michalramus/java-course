# Języki Programowania - Programming Languages Course

This repository contains laboratory projects from the Programming Languages course at PWr (Wrocław University of Science and Technology).

## Projects Overview

### [1zabawki](1zabawki/)
Simple Java application demonstrating basic OOP concepts with toys domain.

### [lab2-Fajerki](lab2-Fajerki/)
Holes and covers problem solver - algorithm implementation using geometric calculations.

### [lab03-barber-system](lab03-barber-system/)
Distributed barber shop system simulation with multiple roles (owner, cashier, employee, client) using SQLite database.

### [lab04_visualizer](lab04_visualizer/)
Maritime visualization system with JavaFX GUI client and API integration for displaying ship/port data.

### [lab05_threads](lab05_threads/)
Multithreading concepts demonstration with JavaFX GUI visualization.

### [lab06_rivers](lab06_rivers/)
Distributed river network simulation system using TCP/IP socket communication. Features retention basins, river sections, environmental conditions, and JavaFX control center GUI.

### [lab07_riversRMI](lab07_riversRMI/)
River network simulation system reimplemented using Java RMI (Remote Method Invocation) instead of TCP sockets.

## Prerequisites

- **Java**: Version 23-25 (depending on project)
- **Maven**: 3.6+
- **JavaFX**: Required for GUI projects (lab03, lab04, lab05, lab06, lab07)

## Building Projects

Each project can be built independently using Maven:

```bash
cd <project-directory>
mvn clean install
```

For multi-module projects (lab04, lab06, lab07), build from the parent directory to compile all modules.

## Project Structure

```
.
├── 1zabawki/              # Lab 1: Basic OOP
├── lab2-Fajerki/          # Lab 2: Algorithms
├── lab03-barber-system/   # Lab 3: Database & Concurrency
├── lab04_visualizer/      # Lab 4: JavaFX & HTTP Clients
├── lab05_threads/         # Lab 5: Multithreading
├── lab06_rivers/          # Lab 6: Distributed Systems (TCP)
└── lab07_riversRMI/       # Lab 7: Distributed Systems (RMI)
```

## Running Projects

Refer to individual project READMEs for specific run instructions:
- Each project has its own README with detailed setup and execution steps
- GUI projects require JavaFX runtime
- Distributed systems (lab06, lab07) require starting multiple components in sequence

## Notes

- Projects use various Java features including: OOP, algorithms, concurrency, networking, GUI development, RMI
- Some projects demonstrate the same concepts using different technologies (e.g., lab06 vs lab07)
- All projects are Maven-based for easy dependency management

## Author
- Michał Ramus
