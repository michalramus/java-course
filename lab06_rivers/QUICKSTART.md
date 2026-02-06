# Quick Start Guide - River Network Simulation

## Prerequisites

- Java 21 or higher
- Maven 3.6 or higher
- Multiple terminal windows (or terminal multiplexer)

## Quick Start (All on localhost)

### Option 1: Using the Start Script (macOS/Linux)

```bash
cd /Users/michal/IT/PWr/Jezyki\ Programowania/lab06_rivers
./start-system.sh
```

This will automatically build and start all components.

### Option 2: Manual Start

**Step 1: Build everything**
```bash
cd /Users/michal/IT/PWr/Jezyki\ Programowania/lab06_rivers
mvn clean install
```

**Step 2: Start components (in separate terminals)**

Terminal 1 - Control Center:
```bash
cd controlcenter
mvn javafx:run -Djavafx.args="../config/controlcenter.properties"
```

Terminal 2 - Environment:
```bash
java --module-path environment/target/environment-1.0-SNAPSHOT.jar:environment/target/libs --module ovh.ramus.environment/ovh.ramus.environment.EnvironmentApp config/environment.properties
```

Terminal 3 - Basin 1:
```bash
java --module-path retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:retentionbasin/target/libs --module ovh.ramus.retentionbasin/ovh.ramus.retentionbasin.RetentionBasinApp config/basin1.properties
```

Terminal 4 - Basin 2:
```bash
java --module-path retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:retentionbasin/target/libs --module ovh.ramus.retentionbasin/ovh.ramus.retentionbasin.RetentionBasinApp config/basin2.properties
```

Terminal 5 - Basin 3:
```bash
java --module-path retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:retentionbasin/target/libs --module ovh.ramus.retentionbasin/ovh.ramus.retentionbasin.RetentionBasinApp config/basin3.properties
```

Terminal 6 - River Section 1:
```bash
java --module-path riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs --module ovh.ramus.riversection/ovh.ramus.riversection.RiverSectionApp config/section1.properties
```

Terminal 7 - River Section 2:
```bash
java --module-path riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs --module ovh.ramus.riversection/ovh.ramus.riversection.RiverSectionApp config/section2.properties
```

Terminal 8 - River Section 3:
```bash
java --module-path riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs --module ovh.ramus.riversection/ovh.ramus.riversection.RiverSectionApp config/section3.properties
```

Terminal 9 - River Section 4:
```bash
java --module-path riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs --module ovh.ramus.riversection/ovh.ramus.riversection.RiverSectionApp config/section4.properties
```

Terminal 10 - River Section 5:
```bash
java --module-path riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs --module ovh.ramus.riversection/ovh.ramus.riversection.RiverSectionApp config/section5.properties
```

## What to Expect

1. **Control Center GUI** opens showing "River Network Control Center"
2. Within a few seconds, you'll see two panels appear:
   - Retention Basin (Port: 5010)
   - Retention Basin (Port: 5011)
3. Each panel shows:
   - Filling percentage with progress bar
   - Current discharge rate
   - Input field to set new discharge rate
4. Basin filling levels will start to change as:
   - Environment generates rainfall
   - River sections receive rainfall and upstream discharge
   - Basins receive water inflow
5. You can control discharge by entering a value and clicking "Set"

## Testing the System

### Test 1: Set Discharge
1. In the Control Center, find "Retention Basin (Port: 5010)"
2. In the "Set Discharge" field, enter `50`
3. Click the "Set" button
4. Watch the "Current Discharge" update to `50 m³/s`

### Test 2: Observe Filling
1. Watch the progress bars fill up over time
2. The filling percentage increases as water flows in
3. If a basin overflows (100%), discharge automatically equals inflow

### Test 3: Check Logs
Monitor the terminal windows to see:
- Rainfall generation in Environment terminal
- Water flow in River Section terminals
- Basin filling updates in Retention Basin terminals

## Network Configuration

Default ports:
- Control Center: 5000
- Environment: 5001
- Basin 1: 5010
- Basin 2: 5011
- Basin 3: 5012
- River Section 1: 5020
- River Section 2: 5021
- River Section 3: 5022
- River Section 4: 5023
- River Section 5: 5024

All components connect to `localhost` by default.

## Running on Multiple Machines

1. Edit configuration files in `config/` directory
2. Replace `localhost` with actual IP addresses/hostnames
3. Ensure firewalls allow TCP connections on configured ports
4. Start components in this order:
   - Control Center (first)
   - Environment (second)
   - Retention Basins
   - River Sections

## Stopping the System

1. Close the Control Center window
2. Press `Ctrl+C` in each terminal window
3. Or kill all Java processes: `pkill -f "java -jar"`

## Troubleshooting

**Problem**: "Address already in use"
- **Solution**: Change port in config file or kill process: `lsof -ti:5000 | xargs kill -9`

**Problem**: Basins not appearing in Control Center
- **Solution**: Check that basins started after Control Center and logs show "Registered with control center"

**Problem**: Build fails
- **Solution**: Ensure Java 21+ and Maven are installed: `java -version` and `mvn -version`

**Problem**: JavaFX runtime components are missing
- **Solution**: Maven should download them automatically. Try `mvn clean install -U`

## Advanced Usage

### Custom Basin Topology

To connect river sections to basins in different configurations:

1. Create new basin config: `config/basin3.properties`
2. Create new section config: `config/section3.properties`
3. Update `upstreamBasin.port` in section config
4. Start the new components

### Adjust Simulation Parameters

Edit configuration files to change:
- Basin capacity (`maxVolume`)
- Flow delay (`delay` in hours)
- Rainfall range (`minRainfall`, `maxRainfall`)
- Update frequency (`updateIntervalSeconds`)

### Protocol Testing

Send manual TCP requests using `telnet` or `nc`:

```bash
# Get water discharge from basin on port 5010
echo "gwd" | nc localhost 5010

# Get filling percentage
echo "gfp" | nc localhost 5010

# Set water discharge to 100 m³/s
echo "swd:100" | nc localhost 5010
```

## Next Steps

- Modify the topology by adding more basins and river sections
- Implement additional monitoring features in the GUI
- Add data persistence to save simulation state
- Create graphs to visualize water flow over time
- Implement alerts for critical filling levels

## Support

For issues or questions:
1. Check the logs in each terminal window
2. Verify configuration files are correct
3. Ensure all components are started in the correct order
4. Review the full README.md for detailed information
