# River Network Simulation System - RMI Version

**Author:** Michał Ramus

This project implements a distributed river network simulation system using Java RMI (Remote Method Invocation) instead of TCP sockets.

## System Architecture

The system consists of six main components:

1. **Tailor** - RMI registry server for component discovery
2. **Control Center** - JavaFX GUI for monitoring and controlling retention basins
3. **Retention Basin** - Simulates water storage with configurable capacity
4. **River Section** - Simulates water flow with delay and rainfall
5. **Environment** - Generates atmospheric precipitation
6. **Common** - Shared utilities (not deployed separately)

## Key Differences from TCP Version

- Uses **RMI** for communication instead of TCP sockets
- Uses **ITailor** interface for component registration and discovery
- Components register themselves with Tailor and discover other components through it
- Direct remote object references instead of port-based addressing
- No text protocol encoding - uses Java serialization

## Prerequisites

- Java 25 (or compatible version)
- Maven 3.6+
- JavaFX runtime

## Building the Project

```bash
cd /Users/michal/IT/PWr/Jezyki\ Programowania/lab07_riversRMI
mvn clean install
```

## Running the System

### Quick Start (Automated)

```bash
chmod +x start-system.sh
./start-system.sh
```

### Manual Start (Step by Step)

#### 1. Start Tailor (RMI Registry)

```bash
java -cp "tailor/target/tailor-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.tailor.TailorApp 1099
```

#### 2. Start Control Center

```bash
# Using Maven (recommended for JavaFX)
cd controlcenter && mvn javafx:run

# Or with java command (requires JavaFX on classpath)
java -cp "controlcenter/target/controlcenter-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.controlcenter.ControlCenterApp config/controlcenter.properties
```

#### 3. Start Environment

```bash
java -cp "environment/target/environment-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.environment.EnvironmentApp config/environment.properties
```

#### 4. Start Retention Basins

```bash
java -cp "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.retentionbasin.RetentionBasinApp config/basin1.properties
java -cp "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.retentionbasin.RetentionBasinApp config/basin2.properties
java -cp "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.retentionbasin.RetentionBasinApp config/basin3.properties
```

#### 5. Start River Sections

```bash
java -cp "riversection/target/riversection-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.riversection.RiverSectionApp config/section1.properties
java -cp "riversection/target/riversection-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.riversection.RiverSectionApp config/section2.properties
java -cp "riversection/target/riversection-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.riversection.RiverSectionApp config/section3.properties
```

## Configuration

Each component is configured via a `.properties` file in the `config/` directory.

### Tailor Configuration

No configuration file needed - just specify port as command-line argument.

### Control Center Configuration

```properties
tailor.host=localhost
tailor.port=1099
```

### Environment Configuration

```properties
rainfall.min=0
rainfall.max=15
interval.seconds=5
tailor.host=localhost
tailor.port=1099
```

### Retention Basin Configuration

```properties
name=Basin1
max.volume=100000
initial.volume=50000
initial.discharge=10
tailor.host=localhost
tailor.port=1099
outgoing.section=Section1
```

### River Section Configuration

```properties
name=Section1
delay=2
tailor.host=localhost
tailor.port=1099
upstream.basin=Basin1
downstream.basin=Basin2
```

## System Topology

```
[Basin3] <-- [Section2] <-- [Basin2] <-- [Section1] <-- [Basin1]
                                                           ^
                                                           |
                                                      [Section3]
                                                      (standalone)
```

All sections receive rainfall from Environment.

## RMI Communication Flow

1. **Tailor** starts and creates RMI registry on port 1099
2. **Control Center** registers with Tailor
3. **Environment** registers with Tailor
4. **Retention Basins** register with Tailor and Control Center
5. **River Sections** register with Tailor, Environment, and their connected basins
6. Components communicate via remote method invocations

## Using the Control Center GUI

- **Filling percentage**: Shows current basin capacity (color-coded: green < 70%, orange 70-90%, red ≥ 90%)
- **Current discharge**: Shows actual water discharge in m³/s
- **Set discharge**: Enter desired discharge value and click "Set" button

## Simulation Behavior

- Time progresses at 1 second = 1 hour simulation time
- Water flows through river sections with configured delay
- Environment generates random rainfall every 5 seconds
- Basins automatically adjust discharge when full
- Control Center updates every second

## Stopping the System

- If using `start-system.sh`: Press Ctrl+C
- If started manually: Close each terminal/process individually

## Troubleshooting

### RMI Registry Issues

If you get "Connection refused" errors:
- Ensure Tailor is running first
- Check firewall settings
- Verify port 1099 is not in use

### Component Not Found

If components can't find each other:
- Check startup order (Tailor → ControlCenter → Environment → Basins → Sections)
- Verify all components use same tailor.host and tailor.port
- Allow 1-2 seconds between starting components

### JavaFX Issues

If Control Center GUI doesn't start:
- Ensure JavaFX is properly installed
- Try using `mvn javafx:run` in controlcenter directory

## Project Structure

```
lab07_riversRMI/
├── pom.xml                 # Parent POM
├── floodlib-1.0-SNAPSHOT.jar  # Required interfaces
├── config/                 # Configuration files
├── tailor/                 # RMI registry server
├── controlcenter/         # GUI control application
├── environment/           # Rainfall generator
├── retentionbasin/        # Basin simulation
├── riversection/          # River flow simulation
└── common/                # Shared utilities
```

## License

Educational project for Programming Languages course.
