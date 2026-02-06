# River Network Simulation System

**Author:** Michał Ramus

A distributed system simulating a river network with retention basins, river sections, and environmental conditions using TCP/IP socket communication.

## System Architecture

The system consists of five main components:

1. **Common Module** - Shared interfaces and protocol definitions
2. **Control Center** - JavaFX GUI for monitoring and controlling retention basins
3. **Retention Basin** - Simulates water storage with configurable capacity and discharge control
4. **River Section** - Simulates water flow with delay and rainfall
5. **Environment** - Generates atmospheric precipitation for river sections

## Communication Protocol

Components communicate using text-encoded TCP/IP messages:

### Get Methods
- `gwd` - Get water discharge
- `gfp` - Get filling percentage

### Set Methods
- `swd:value` - Set water discharge
- `swi:value,port` - Set water inflow
- `srd:value` - Set real discharge
- `srf:value` - Set rainfall

### Assign Methods
- `arb:port,host` - Assign retention basin
- `ars:port,host` - Assign river section

### Response
- Simple numeric value (e.g., `42`)

## Building the Project

Build all modules:

```bash
cd /Users/michal/IT/PWr/Jezyki\ Programowania/lab06_rivers
mvn clean install
```

This will compile all modules and create JAR files in each module's `target/` directory.

## Running the System

### Step 1: Start the Control Center

Using Maven:
```bash
cd controlcenter
mvn javafx:run -Djavafx.args="../config/controlcenter.properties"
```

### Step 2: Start the Environment

```bash
java --module-path environment/target/environment-1.0-SNAPSHOT.jar:environment/target/libs --module ovh.ramus.environment/ovh.ramus.environment.EnvironmentApp config/environment.properties
```

### Step 3: Start Retention Basins

Terminal 1 (Basin 1):
```bash
java --module-path retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:retentionbasin/target/libs --module ovh.ramus.retentionbasin/ovh.ramus.retentionbasin.RetentionBasinApp config/basin1.properties
```

Terminal 2 (Basin 2):
```bash
java --module-path retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:retentionbasin/target/libs --module ovh.ramus.retentionbasin/ovh.ramus.retentionbasin.RetentionBasinApp config/basin2.properties
```

Terminal 3 (Basin 3):
```bash
java --module-path retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:retentionbasin/target/libs --module ovh.ramus.retentionbasin/ovh.ramus.retentionbasin.RetentionBasinApp config/basin3.properties
```

### Step 4: Start River Sections

Terminal 4 (Section 1):
```bash
java --module-path riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs --module ovh.ramus.riversection/ovh.ramus.riversection.RiverSectionApp config/section1.properties
```

Terminal 5 (Section 2):
```bash
java --module-path riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs --module ovh.ramus.riversection/ovh.ramus.riversection.RiverSectionApp config/section2.properties
```

Terminal 6 (Section 3):
```bash
java --module-path riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs --module ovh.ramus.riversection/ovh.ramus.riversection.RiverSectionApp config/section3.properties
```

Terminal 7 (Section 4):
```bash
java --module-path riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs --module ovh.ramus.riversection/ovh.ramus.riversection.RiverSectionApp config/section4.properties
```

Terminal 8 (Section 5):
```bash
java --module-path riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs --module ovh.ramus.riversection/ovh.ramus.riversection.RiverSectionApp config/section5.properties
```

## Configuration Files

Configuration files are located in the `config/` directory. Each component requires specific parameters:

### Control Center (`controlcenter.properties`)
- `port` - TCP port for the control center server

### Environment (`environment.properties`)
- `port` - TCP port for the environment server
- `minRainfall` - Minimum rainfall in m³/s
- `maxRainfall` - Maximum rainfall in m³/s
- `updateIntervalSeconds` - How often to generate new rainfall

### Retention Basin (`basin1.properties`, `basin2.properties`)
- `port` - TCP port for this basin's server
- `maxVolume` - Maximum basin capacity in m³
- `controlCenter.host` - Control center hostname
- `controlCenter.port` - Control center port

### River Section (`section1.properties`, `section2.properties`)
- `port` - TCP port for this river section's server
- `delay` - Water flow delay in hours (simulation time)
- `environment.host` - Environment hostname
- `environment.port` - Environment port
- `upstreamBasin.host` - Upstream basin hostname
- `upstreamBasin.port` - Upstream basin port

## Using the Control Center GUI

The Control Center provides a JavaFX GUI with the following features:

- **Real-time Monitoring**: View filling percentage and current discharge for all basins
- **Progress Bars**: Visual representation of basin filling levels
- **Discharge Control**: Set water discharge rates for each basin
- **Auto-refresh**: Basin data updates every 2 seconds

## System Behavior

1. **Retention Basins**:
   - Store water up to maximum capacity
   - Calculate filling level based on inflow and discharge
   - Automatically set discharge equal to inflow when overflowing
   - Send actual discharge to outgoing river sections

2. **River Sections**:
   - Receive discharge from upstream basin
   - Add rainfall from environment
   - Simulate water flow delay (queue mechanism)
   - Send water inflow to downstream basin

3. **Environment**:
   - Generate random rainfall within configured range
   - Distribute rainfall to all registered river sections
   - Update at configurable intervals

4. **Control Center**:
   - Monitor all registered basins
   - Control gate discharge rates
   - Display real-time status via JavaFX GUI

## Example Workflow

1. Start Control Center - it listens on port 5000
2. Start Environment - it listens on port 5001
3. Start Basin 1 (port 5010) - registers with Control Center
4. Start Basin 2 (port 5011) - registers with Control Center
5. Start Section 1 (port 5020) - registers with Environment and Basin 1
6. Start Section 2 (port 5021) - registers with Environment and Basin 2
7. Environment generates rainfall and sends to river sections
8. River sections process water flow and send to basins
9. Basins update filling levels
10. Control Center GUI displays real-time status
11. User can adjust discharge rates via GUI

## Network Topology Configuration

To run components on different machines:

1. Update host addresses in configuration files
2. Ensure firewall allows TCP connections on configured ports
3. Start components in the same order as described above

## Technologies Used

- **Java 25** - Core programming language
- **JavaFX 21** - GUI framework
- **Maven** - Build and dependency management
- **Lombok** - Reduce boilerplate code
- **TCP/IP Sockets** - Inter-component communication

## Troubleshooting

### Port Already in Use
If you see "Address already in use" errors, either:
- Change the port in the configuration file
- Kill the process using that port: `lsof -ti:PORT | xargs kill -9`

### Connection Refused
Ensure the target component is running and listening on the correct port.

### Basin Not Appearing in Control Center
- Check that basin successfully registered (check logs)
- Verify control center host/port in basin configuration
- Restart the basin component

## Development

### Project Structure
```
lab06_rivers/
├── common/                    # Shared interfaces and protocol
├── controlcenter/            # JavaFX control center application
├── retentionbasin/           # Retention basin simulation
├── riversection/             # River section simulation
├── environment/              # Environment/rainfall simulation
├── config/                   # Example configuration files
├── pom.xml                   # Parent POM
└── README.md                 # This file
```

### Adding a New Component

1. Create module directory
2. Add module to parent `pom.xml`
3. Create module `pom.xml` with dependency on `common`
4. Implement component logic
5. Create configuration file
6. Update this README
