# Quick Start Guide

## Build and Run

1. **Build the project:**
   ```bash
   mvn clean install
   ```

2. **Start the system:**
   ```bash
   chmod +x start-system.sh
   ./start-system.sh
   ```

3. **Use the Control Center GUI to:**
   - Monitor basin filling levels
   - Control water discharge
   - Observe system behavior

4. **Stop the system:**
   - Press Ctrl+C in the terminal running start-system.sh

## What to Expect

- Control Center GUI will open showing all retention basins
- Console output will show:
  - Component registrations
  - Water flow updates
  - Rainfall generation
  - Basin status changes
- Basins will gradually fill/empty based on inflow and discharge
- Environment will randomly generate rainfall every 5 seconds

## Key Differences from TCP Version

- **No TCP sockets** - uses RMI remote objects
- **No text protocol** - uses Java method calls
- **Tailor registry** - components discover each other via ITailor
- **Direct references** - components hold remote object references

## Network Topology

```
Section3 --> Basin1 --> Section1 --> Basin2 --> Section2 --> Basin3
             (rain)      (rain)      (rain)      (rain)
```

All sections receive rainfall from Environment.
All basins are controlled by Control Center.
