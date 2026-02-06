#!/bin/bash

# Script to start all components of the river network simulation system

echo "Starting River Network Simulation System..."
echo "==========================================="

# Get the directory where this script is located
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# Build the project
echo ""
echo "Building project..."
mvn clean install -DskipTests

if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

echo ""
echo "Build successful!"
echo ""
echo "Starting components..."

# Function to start a component in a new terminal
start_component() {
    local name=$1
    local module_name=$2
    local module_main=$3
    local module_path=$4
    local config=$5
    
    echo "Starting $name..."
    
    # macOS
    if [[ "$OSTYPE" == "darwin"* ]]; then
        osascript -e "tell app \"Terminal\" to do script \"cd '$SCRIPT_DIR' && java --module-path $module_path --module $module_name/$module_main $config\""
    # Linux with gnome-terminal
    elif command -v gnome-terminal &> /dev/null; then
        gnome-terminal -- bash -c "cd '$SCRIPT_DIR' && java --module-path $module_path --module $module_name/$module_main $config; exec bash"
    # Linux with xterm
    elif command -v xterm &> /dev/null; then
        xterm -e "cd '$SCRIPT_DIR' && java --module-path $module_path --module $module_name/$module_main $config; bash" &
    else
        echo "Could not detect terminal emulator. Please start manually:"
        echo "  java --module-path $module_path --module $module_name/$module_main $config"
    fi
    
    sleep 2
}

# Start components in order
# Start Control Center and Environment first, then basins, then sections
echo "1. Starting Control Center..."
if [[ "$OSTYPE" == "darwin"* ]]; then
    osascript -e "tell app \"Terminal\" to do script \"cd '$SCRIPT_DIR/controlcenter' && mvn javafx:run -Djavafx.args='../config/controlcenter.properties'\""
else
    # For Linux, run directly
    cd controlcenter
    mvn javafx:run -Djavafx.args="../config/controlcenter.properties" &
    cd ..
fi
sleep 3

echo "2. Starting Environment..."
start_component "Environment" "ovh.ramus.environment" "ovh.ramus.environment.EnvironmentApp" "environment/target/environment-1.0-SNAPSHOT.jar:environment/target/libs" "config/environment.properties"

echo "3. Starting Retention Basin 1..."
start_component "Basin 1" "ovh.ramus.retentionbasin" "ovh.ramus.retentionbasin.RetentionBasinApp" "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:retentionbasin/target/libs" "config/basin1.properties"

echo "4. Starting Retention Basin 2..."
start_component "Basin 2" "ovh.ramus.retentionbasin" "ovh.ramus.retentionbasin.RetentionBasinApp" "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:retentionbasin/target/libs" "config/basin2.properties"

echo "5. Starting Retention Basin 3..."
start_component "Basin 3" "ovh.ramus.retentionbasin" "ovh.ramus.retentionbasin.RetentionBasinApp" "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar:retentionbasin/target/libs" "config/basin3.properties"

echo "6. Starting River Section 1 (rainfall -> Basin 1)..."
start_component "Section 1" "ovh.ramus.riversection" "ovh.ramus.riversection.RiverSectionApp" "riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs" "config/section1.properties"

echo "7. Starting River Section 2 (rainfall -> Basin 2)..."
start_component "Section 2" "ovh.ramus.riversection" "ovh.ramus.riversection.RiverSectionApp" "riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs" "config/section2.properties"

echo "8. Starting River Section 3 (Basin 1 -> Basin 3)..."
start_component "Section 3" "ovh.ramus.riversection" "ovh.ramus.riversection.RiverSectionApp" "riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs" "config/section3.properties"

echo "9. Starting River Section 4 (Basin 2 -> Basin 3)..."
start_component "Section 4" "ovh.ramus.riversection" "ovh.ramus.riversection.RiverSectionApp" "riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs" "config/section4.properties"

echo "10. Starting River Section 5 (Basin 3 -> nowhere)..."
start_component "Section 5" "ovh.ramus.riversection" "ovh.ramus.riversection.RiverSectionApp" "riversection/target/riversection-1.0-SNAPSHOT.jar:riversection/target/libs" "config/section5.properties"


sleep 3

echo ""
echo "All components started!"
