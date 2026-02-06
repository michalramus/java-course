# lab03-barber-system - Barber Shop Management System

**Author:** Michał Ramus

A distributed barber shop management system with role-based access control, SQLite database persistence, and concurrent operations handling.

## Description

This application simulates a complete barber shop management system with multiple user roles (Owner, Cashier, Employee, Client). It demonstrates database integration, concurrent access patterns, role-based permissions, and business logic implementation.

The system manages:
- **Salons** - Multiple salon locations with workplaces
- **Services** - Different barber services with pricing
- **Reservations** - Appointment booking and management
- **Employees** - Staff assignment and scheduling
- **Clients** - Customer information and visit history

## Prerequisites

- Java 25 or higher
- Maven 3.6+
- SQLite 3.51.0.0 (included as dependency)

## Building

Build the project using Maven:

```bash
cd lab03-barber-system
mvn clean package
```

This will create a shaded JAR file in the `target/` directory with all dependencies included.

## Database Setup

Before running any application, initialize the database with seed data:

```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar seed salon.db
```

This creates the database schema and populates it with sample data including:
- Salons and workplaces
- Service catalog (haircut, beard trim, styling, etc.)
- Sample employees, cashiers, and clients
- Initial reservations

## Running Applications

The system supports four different role-based applications:

### Owner Application

Manages overall salon operations, services, and employee assignments:

```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar owner salon.db <owner-id>
```

**Example:**
```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar owner salon.db 1
```

**Features:**
- View all salons and their status
- Manage service catalog
- Assign employees to workplaces
- View overall business statistics
- Monitor reservations across all salons

### Cashier Application

Handles customer check-in, reservations, and payments for a specific salon:

```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar cashier salon.db <cashier-id> <salon-id>
```

**Example:**
```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar cashier salon.db 2 1
```

**Features:**
- Create new reservations
- Check-in customers
- Process payments
- View salon schedule
- Manage walk-in appointments

### Employee Application

For barbers to view and manage their assigned services:

```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar employee salon.db <employee-id> <salon-id>
```

**Example:**
```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar employee salon.db 4 1
```

**Features:**
- View personal schedule
- Mark services as completed
- View assigned workplace
- Check upcoming appointments
- Update service status

### Client Application

For customers to view and manage their reservations:

```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar client salon.db <client-id>
```

**Example:**
```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar client salon.db 6
```

**Features:**
- View available services
- Browse salon information
- Make new reservations
- View reservation history
- Check upcoming appointments

## Project Structure

```
src/
  main/
    java/
      ovh/ramus/
        Main.java               # Application entry point
        apps/                   # Role-based applications
          CashierApp.java
          ClientApp.java
          EmployeeApp.java
          OwnerApp.java
        dao/                    # Data Access Object interfaces
        dao_imp/
          sqlite/               # SQLite implementations
        database/
          DatabaseManager.java  # Database connection management
        models/                 # Domain entities
          Person.java
          Reservation.java
          Service.java
          Workplace.java
        services/               # Business logic layer
        utils/
          DataSeeder.java       # Database seeding utility
          TimeSimulator.java    # Time management for simulations
salon.db                        # SQLite database file (created after seeding)
```

## Database Schema

The system uses SQLite with the following main tables:
- **persons** - Users with different roles (owner, cashier, employee, client)
- **salons** - Salon locations
- **workplaces** - Individual workstations within salons
- **services** - Available barber services
- **reservations** - Appointment bookings

## Usage Examples

### Complete Workflow

1. Initialize database:
```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar seed salon.db
```

2. Start owner application (in one terminal):
```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar owner salon.db 1
```

3. Start cashier application (in another terminal):
```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar cashier salon.db 2 1
```

4. Start employee application (in another terminal):
```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar employee salon.db 4 1
```

5. Start client application (in another terminal):
```bash
java -jar target/lab03-barber-system-1.0-SNAPSHOT.jar client salon.db 6
```

## Screenshots

<!-- TODO: Add screenshots of the application -->

### Owner Dashboard
![Owner Dashboard](screenshots/owner_view.png)

### Cashier Interface
![Cashier Interface](screenshots/cashier_view.png)

### Employee Schedule
![Employee Schedule](screenshots/employee_view.png)

### Client Reservation
![Client Reservation View](screenshots/client_view.png)

## Technologies Used

- **Java 25** - Programming language
- **Maven** - Build and dependency management
- **SQLite 3.51.0.0** - Embedded database
- **Lombok** - Boilerplate code reduction
- **JDBC** - Database connectivity

## Features Highlights

- **Role-Based Access Control** - Different interfaces and permissions for each user type
- **Concurrent Operations** - Multiple users can interact with the system simultaneously
- **Transaction Management** - Database consistency with proper transaction handling
- **Time Simulation** - Built-in time simulator for testing scheduling scenarios
- **Data Validation** - Input validation and error handling
- **Persistence** - All data stored in SQLite database
