#!/bin/bash
# River Network Simulation System - RMI Version
# Startup script - Each component runs in a separate terminal

echo "========================================="
echo "River Network Simulation System (RMI)"
echo "========================================="
echo ""

# Get the directory where this script is located
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# Build all modules
echo "Building project..."
mvn clean install -DskipTests
if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

echo ""
echo "Build successful!"
echo ""
echo "Starting system components in separate terminals..."
echo ""

# Function to start a component in a new terminal
start_component() {
    local name=$1
    local jar_path=$2
    local main_class=$3
    local config=$4
    
    echo "Starting $name..."
    
    # macOS
    if [[ "$OSTYPE" == "darwin"* ]]; then
        osascript -e "tell app \"Terminal\" to do script \"cd '$SCRIPT_DIR' && java -cp '$jar_path:floodlib-1.0-SNAPSHOT.jar' $main_class $config\""
    # Linux with gnome-terminal
    elif command -v gnome-terminal &> /dev/null; then
        gnome-terminal -- bash -c "cd '$SCRIPT_DIR' && java -cp '$jar_path:floodlib-1.0-SNAPSHOT.jar' $main_class $config; exec bash"
    # Linux with xterm
    elif command -v xterm &> /dev/null; then
        xterm -e "cd '$SCRIPT_DIR' && java -cp '$jar_path:floodlib-1.0-SNAPSHOT.jar' $main_class $config; bash" &
    else
        echo "Could not detect terminal emulator. Please start manually:"
        echo "  java -cp '$jar_path:floodlib-1.0-SNAPSHOT.jar' $main_class $config"
    fi
    
    sleep 1
}

# Start components in order
echo "1. Starting Tailor (RMI Registry)..."
if [[ "$OSTYPE" == "darwin"* ]]; then
    osascript -e "tell app \"Terminal\" to do script \"cd '$SCRIPT_DIR' && java -cp 'tailor/target/tailor-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar' ovh.ramus.tailor.TailorApp 1099\""
elif command -v gnome-terminal &> /dev/null; then
    gnome-terminal -- bash -c "cd '$SCRIPT_DIR' && java -cp 'tailor/target/tailor-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar' ovh.ramus.tailor.TailorApp 1099; exec bash"
elif command -v xterm &> /dev/null; then
    xterm -e "cd '$SCRIPT_DIR' && java -cp 'tailor/target/tailor-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar' ovh.ramus.tailor.TailorApp 1099; bash" &
else
    echo "Could not detect terminal. Starting in background..."
    java -cp "tailor/target/tailor-1.0-SNAPSHOT.jar:floodlib-1.0-SNAPSHOT.jar" ovh.ramus.tailor.TailorApp 1099 &
fi
sleep 3

echo "2. Starting Control Center (GUI)..."
if [[ "$OSTYPE" == "darwin"* ]]; then
    osascript -e "tell app \"Terminal\" to do script \"cd '$SCRIPT_DIR/controlcenter' && mvn javafx:run -Djavafx.args='../config/controlcenter.properties'\""
elif command -v gnome-terminal &> /dev/null; then
    gnome-terminal -- bash -c "cd '$SCRIPT_DIR/controlcenter' && mvn javafx:run -Djavafx.args='../config/controlcenter.properties'; exec bash"
else
    cd controlcenter
    mvn javafx:run -Djavafx.args="../config/controlcenter.properties" &
    cd ..
fi
sleep 2

echo "3. Starting Environment..."
start_component "Environment" "environment/target/environment-1.0-SNAPSHOT.jar" "ovh.ramus.environment.EnvironmentApp" "config/environment.properties"

echo "4. Starting Retention Basin 1..."
start_component "Basin 1" "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar" "ovh.ramus.retentionbasin.RetentionBasinApp" "config/basin1.properties"

echo "5. Starting Retention Basin 2..."
start_component "Basin 2" "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar" "ovh.ramus.retentionbasin.RetentionBasinApp" "config/basin2.properties"

echo "6. Starting Retention Basin 3..."
start_component "Basin 3" "retentionbasin/target/retentionbasin-1.0-SNAPSHOT.jar" "ovh.ramus.retentionbasin.RetentionBasinApp" "config/basin3.properties"

echo "7. Starting River Section 1..."
start_component "Section 1" "riversection/target/riversection-1.0-SNAPSHOT.jar" "ovh.ramus.riversection.RiverSectionApp" "config/section1.properties"

echo "8. Starting River Section 2..."
start_component "Section 2" "riversection/target/riversection-1.0-SNAPSHOT.jar" "ovh.ramus.riversection.RiverSectionApp" "config/section2.properties"

echo "9. Starting River Section 3..."
start_component "Section 3" "riversection/target/riversection-1.0-SNAPSHOT.jar" "ovh.ramus.riversection.RiverSectionApp" "config/section3.properties"

sleep 2

echo ""
echo "========================================="
echo "All components started in separate terminals!"
echo "========================================="
echo ""
echo "To stop the system, close all terminal windows or press Ctrl+C in each terminal."
echo ""
