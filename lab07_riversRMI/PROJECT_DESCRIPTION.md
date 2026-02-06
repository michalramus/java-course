# River Network Simulation System - RMI Implementation

## Overview

This project is a complete reimplementation of the lab06_rivers TCP-based river network simulation system using Java RMI (Remote Method Invocation) communication. It uses the floodlib interfaces (especially ITailor) for component registration and discovery.

## Architecture Changes from TCP Version

### Communication Model

**TCP Version (lab06_rivers):**
- Components communicate via TCP sockets (ServerSocket/Socket)
- Text-based protocol with encoded messages (e.g., "gwd", "swd:100")
- Port-based addressing
- Custom protocol parsing

**RMI Version (lab07_riversRMI):**
- Components communicate via RMI remote objects
- Java method invocations with typed parameters
- Object reference-based addressing
- No manual protocol encoding/decoding

### Component Discovery

**TCP Version:**
- Components configured with host:port addresses
- Direct socket connections
- Manual connection management

**RMI Version:**
- Tailor RMI registry for component discovery
- Components register with Tailor using ITailor interface
- Components discover each other via Tailor.getRemote()
- RMI handles connection management automatically

## Components

### 1. Tailor (RMI Registry)

**Purpose:** Centralized registry for component discovery

**Implementation:**
- Implements `ITailor` interface from floodlib
- Creates RMI registry programmatically
- Maps component names to remote object references
- Methods:
  - `register(String name, Remote r)` - Register component
  - `unregister(String name)` - Unregister component
  - `getRemote(String name)` - Get remote reference

**Location:** `tailor/src/main/java/ovh/ramus/tailor/TailorApp.java`

**Startup:** `java -jar tailor.jar <port>`

### 2. Retention Basin

**Purpose:** Simulates water storage with inflow/outflow control

**Implementation:**
- Implements `IRetensionBasin` interface from floodlib
- Extends `INaming` for component identification
- Manages water volume, inflow, and discharge
- Registers with ControlCenter via ITailor
- Notifies outgoing river section of discharge changes

**Key Methods:**
- `getWaterDischarge()` - Returns current discharge
- `getFillingPercentage()` - Returns filling level (0-100%)
- `setWaterDischarge(int)` - Set desired discharge (from ControlCenter)
- `setWaterInflow(int, IRiverSection)` - Receive inflow from river section
- `assignRiverSection(IRiverSection)` - Set outgoing river section

**Simulation Logic:**
- Runs every 1 second (1 second = 1 simulation hour)
- Calculates total inflow from all incoming sections
- Adjusts discharge based on basin state:
  - Full basin: discharge = inflow (prevent overflow)
  - Low water: discharge = available water
  - Normal: discharge = desired discharge
- Updates volume: `newVolume = currentVolume + (inflow - discharge)`
- Notifies outgoing section of actual discharge

**Location:** `retentionbasin/src/main/java/ovh/ramus/retentionbasin/RetentionBasinApp.java`

**Configuration:**
```properties
name=Basin1
max.volume=100000
initial.volume=50000
initial.discharge=10
tailor.host=localhost
tailor.port=1099
outgoing.section=Section1
```

### 3. River Section

**Purpose:** Simulates water flow with delay and rainfall

**Implementation:**
- Implements `IRiverSection` interface from floodlib
- Extends `INaming` for component identification
- Uses queue to simulate water delay
- Registers with Environment and upstream basin
- Notifies downstream basin of water inflow

**Key Methods:**
- `setRealDischarge(int)` - Receive discharge from upstream basin
- `setRainfall(int)` - Receive rainfall from Environment
- `assignRetentionBasin(IRetensionBasin)` - Set downstream basin

**Simulation Logic:**
- Runs every 1 second (1 second = 1 simulation hour)
- Adds upstream discharge to delay queue
- Retrieves delayed water from queue
- Total outflow = delayed water + current rainfall
- Notifies downstream basin: `basin.setWaterInflow(outflow, this)`

**Water Delay:**
- Queue size = delay value (in hours)
- Water entering now exits after `delay` hours
- Rainfall has no delay (immediate effect)

**Location:** `riversection/src/main/java/ovh/ramus/riversection/RiverSectionApp.java`

**Configuration:**
```properties
name=Section1
delay=2
tailor.host=localhost
tailor.port=1099
upstream.basin=Basin1
downstream.basin=Basin2
```

### 4. Environment

**Purpose:** Generates atmospheric precipitation for river sections

**Implementation:**
- Implements `IEnvironment` interface from floodlib
- Maintains list of registered river sections
- Generates random rainfall at regular intervals
- Uses `Random` for rainfall values

**Key Methods:**
- `assignRiverSection(IRiverSection)` - Register a river section

**Simulation Logic:**
- Runs at configured interval (default: 5 seconds)
- Generates random rainfall: `min + random(max - min + 1)`
- Calls `section.setRainfall(rainfall)` for each section

**Location:** `environment/src/main/java/ovh/ramus/environment/EnvironmentApp.java`

**Configuration:**
```properties
rainfall.min=0
rainfall.max=15
interval.seconds=5
tailor.host=localhost
tailor.port=1099
```

### 5. Control Center

**Purpose:** Monitor and control retention basins via JavaFX GUI

**Implementation:**
- Implements `IControlCenter` interface from floodlib
- JavaFX Application with GUI
- Maintains map of registered basins
- Updates GUI every second
- Allows user to set discharge for each basin

**Key Methods:**
- `assignRetentionBasin(IRetensionBasin)` - Register a basin

**GUI Features:**
- **Basin Panel:** Each basin has dedicated panel showing:
  - Name (bold header)
  - Current filling percentage with progress bar
  - Current discharge rate
  - Set discharge input field and button
- **Color Coding:**
  - Green: < 70% full
  - Orange: 70-90% full
  - Red: ≥ 90% full
- **Auto-update:** Refreshes every 1 second

**Location:** `controlcenter/src/main/java/ovh/ramus/controlcenter/ControlCenterApp.java`

**Configuration:**
```properties
tailor.host=localhost
tailor.port=1099
```

## RMI Communication Flow

### Startup Sequence

1. **Tailor** starts and creates RMI registry on port 1099
   ```java
   Registry registry = LocateRegistry.createRegistry(port);
   registry.rebind("Tailor", tailorStub);
   ```

2. **Control Center** registers with Tailor
   ```java
   Registry registry = LocateRegistry.getRegistry(host, port);
   ITailor tailor = (ITailor) registry.lookup("Tailor");
   tailor.register("ControlCenter", controlCenterStub);
   ```

3. **Environment** registers with Tailor
   ```java
   tailor.register("Environment", environmentStub);
   ```

4. **Retention Basins** register with Tailor and ControlCenter
   ```java
   tailor.register("Basin1", basinStub);
   IControlCenter cc = (IControlCenter) tailor.getRemote("ControlCenter");
   cc.assignRetensionBasin(basinStub);
   ```

5. **River Sections** register with components
   ```java
   tailor.register("Section1", sectionStub);
   
   // Register with upstream basin
   IRetensionBasin upstreamBasin = (IRetensionBasin) tailor.getRemote("Basin1");
   upstreamBasin.assignRiverSection(sectionStub);
   
   // Assign downstream basin
   IRetensionBasin downstreamBasin = (IRetensionBasin) tailor.getRemote("Basin2");
   section.assignRetensionBasin(downstreamBasin);
   
   // Register with environment
   IEnvironment env = (IEnvironment) tailor.getRemote("Environment");
   env.assignRiverSection(sectionStub);
   ```

### Runtime Communication

**Environment → River Sections (Rainfall):**
```java
// Environment calls periodically
for (IRiverSection section : riverSections) {
    section.setRainfall(randomRainfall);
}
```

**Retention Basin → River Section (Discharge):**
```java
// Basin simulation calls every second
if (outgoingSection != null) {
    outgoingSection.setRealDischarge(actualDischarge);
}
```

**River Section → Retention Basin (Inflow):**
```java
// Section simulation calls every second
if (downstreamBasin != null) {
    downstreamBasin.setWaterInflow(waterExiting, this);
}
```

**Control Center → Retention Basin (Control):**
```java
// User clicks "Set" button in GUI
basin.setWaterDischarge(userInputValue);
```

**Control Center ← Retention Basin (Monitoring):**
```java
// Control Center polls every second
long filling = basin.getFillingPercentage();
int discharge = basin.getWaterDischarge();
```

## Key Design Patterns

### 1. Remote Object Pattern

All components implement Remote interfaces from floodlib:
- `IRetensionBasin extends INaming`
- `IRiverSection extends INaming`
- `IEnvironment extends INaming`
- `IControlCenter extends INaming`
- `ITailor extends Remote`

Objects are exported using:
```java
IRetensionBasin stub = (IRetensionBasin) UnicastRemoteObject.exportObject(basin, 0);
```

### 2. Registry Pattern

ITailor acts as centralized registry:
- Components register themselves
- Components discover others by name
- Decouples component locations

### 3. Observer Pattern (Implicit)

- ControlCenter observes basins (polling)
- Environment notifies sections (push)
- Basins notify sections (push)
- Sections notify basins (push)

### 4. Simulation Loop Pattern

All simulated components use ScheduledExecutorService:
```java
scheduler.scheduleAtFixedRate(this::simulate, 1, 1, TimeUnit.SECONDS);
```

## Comparison with Extended Protocol

**Not Implemented (as per requirements):**
- Extended protocol features from lab06_rivers
- Basin inflow reporting to ControlCenter
- Section status reporting to ControlCenter
- Additional monitoring beyond basic requirements

**Implemented (Basic Protocol Only):**
- Basin discharge and filling monitoring
- Basin discharge control
- River section water flow
- Environment rainfall generation

## Building and Running

### Build All Modules

```bash
cd lab07_riversRMI
mvn clean install
```

### Run System (Automated)

```bash
./start-system.sh
```

### Run Components Individually

```bash
# 1. Tailor
java -cp "tailor/target/tailor-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.tailor.TailorApp 1099

# 2. Control Center
java -cp "controlcenter/target/controlcenter-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.controlcenter.ControlCenterApp config/controlcenter.properties

# 3. Environment
java -cp "environment/target/environment-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.environment.EnvironmentApp config/environment.properties

# 4. Basins
java -cp "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.retentionbasin.RetentionBasinApp config/basin1.properties
java -cp "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.retentionbasin.RetentionBasinApp config/basin2.properties
java -cp "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.retentionbasin.RetentionBasinApp config/basin3.properties

# 5. Sections
java -cp "riversection/target/riversection-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.riversection.RiverSectionApp config/section1.properties
java -cp "riversection/target/riversection-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.riversection.RiverSectionApp config/section2.properties
java -cp "riversection/target/riversection-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.riversection.RiverSectionApp config/section3.properties
```

## System Topology

```
                    [Section3] (standalone, receives rainfall)
                         |
                         v
[Basin1] --discharge--> [Section1] --inflow--> [Basin2] --discharge--> [Section2] --inflow--> [Basin3]
   ^                       |                      ^                         |
   |                    rainfall               rainfall                  rainfall
   |                       |                      |                         |
   +-------------------[Environment]-------------+-------------------------+

All basins monitored and controlled by [ControlCenter]
All components registered with [Tailor]
```

## File Structure

```
lab07_riversRMI/
├── pom.xml                          # Parent POM
├── floodlib-1.0-SNAPSHOT.jar        # Required interfaces (ITailor, IRetensionBasin, etc.)
├── README.md                        # Full documentation
├── QUICKSTART.md                    # Quick start guide
├── start-system.sh                  # Automated startup script
│
├── config/                          # Configuration files
│   ├── controlcenter.properties
│   ├── environment.properties
│   ├── basin1.properties
│   ├── basin2.properties
│   ├── basin3.properties
│   ├── section1.properties
│   ├── section2.properties
│   └── section3.properties
│
├── tailor/                          # RMI registry server
│   ├── pom.xml
│   └── src/main/java/
│       ├── module-info.java
│       └── ovh/ramus/tailor/
│           └── TailorApp.java
│
├── retentionbasin/                  # Basin simulation
│   ├── pom.xml
│   └── src/main/java/
│       ├── module-info.java
│       └── ovh/ramus/retentionbasin/
│           └── RetentionBasinApp.java
│
├── riversection/                    # River flow simulation
│   ├── pom.xml
│   └── src/main/java/
│       ├── module-info.java
│       └── ovh/ramus/riversection/
│           └── RiverSectionApp.java
│
├── environment/                     # Rainfall generator
│   ├── pom.xml
│   └── src/main/java/
│       ├── module-info.java
│       └── ovh/ramus/environment/
│           └── EnvironmentApp.java
│
├── controlcenter/                   # GUI control application
│   ├── pom.xml
│   └── src/main/java/
│       ├── module-info.java
│       └── ovh/ramus/controlcenter/
│           └── ControlCenterApp.java
│
└── common/                          # Shared utilities (unused in final version)
    └── pom.xml
```

## Dependencies

### External Dependencies

- **floodlib-1.0-SNAPSHOT.jar** - Provides:
  - `interfaces.ITailor`
  - `interfaces.IRetensionBasin`
  - `interfaces.IRiverSection`
  - `interfaces.IEnvironment`
  - `interfaces.IControlCenter`
  - `interfaces.INaming`

- **JavaFX 21** - For ControlCenter GUI:
  - `javafx.controls`
  - `javafx.fxml`

### Java Modules

Each component defines a module-info.java:

```java
module ovh.ramus.tailor {
    requires floodlib;
    exports ovh.ramus.tailor;
}
```

## Testing Scenarios

### 1. Normal Operation

- Start all components
- Observe basins gradually filling
- Set discharge to manage water levels
- Verify rainfall affects all sections

### 2. Basin Overflow

- Set basin discharge to 0
- Watch basin fill to 100%
- Observe automatic discharge increase

### 3. Basin Empty

- Set basin discharge very high
- Watch basin empty
- Observe discharge reduction when empty

### 4. Delayed Flow

- Change discharge on Basin1
- Observe Section1 delay (2 hours)
- See effect on Basin2 after delay

### 5. Component Failure Recovery

- Stop a component
- Observe RMI RemoteException handling
- Restart component
- Verify system continues

## Troubleshooting

### Issue: "Connection refused"

**Cause:** Tailor not running or wrong port

**Solution:**
```bash
# Check if Tailor is running
ps aux | grep tailor
# Start Tailor if needed
java -jar tailor/target/tailor-1.0-SNAPSHOT.jar 1099
```

### Issue: "Component not found in Tailor"

**Cause:** Components started in wrong order

**Solution:** Follow startup sequence:
1. Tailor
2. ControlCenter
3. Environment
4. Basins
5. Sections

### Issue: JavaFX GUI doesn't start

**Cause:** JavaFX not properly installed

**Solution:**
```bash
# Use Maven plugin
cd controlcenter
mvn javafx:run
```

### Issue: Build fails with module errors

**Cause:** Java version mismatch or module path issues

**Solution:**
```bash
# Ensure Java 25 is active
java --version
# Clean and rebuild
mvn clean install -U
```

## Key Differences Summary

| Aspect | TCP Version (lab06_rivers) | RMI Version (lab07_riversRMI) |
|--------|---------------------------|-------------------------------|
| Communication | TCP Sockets | RMI Remote Objects |
| Protocol | Text-based ("gwd", "swd:100") | Java method calls |
| Addressing | Host:Port | Object references |
| Discovery | Manual configuration | ITailor registry |
| Type Safety | Manual parsing | Compile-time checking |
| Error Handling | IOException | RemoteException |
| Serialization | Custom text encoding | Java serialization |
| Connection | Manual socket management | RMI handles automatically |

## License

Educational project for Programming Languages course at Wrocław University of Science and Technology.

## Authors

Based on lab06_rivers TCP implementation, converted to RMI using floodlib interfaces.
