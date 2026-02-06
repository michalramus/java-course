package ovh.ramus;

import ovh.ramus.api.GUSApiClient;
import ovh.ramus.model.MInd111;
import ovh.ramus.model.MInd112;
import ovh.ramus.model.MInd113;
import ovh.ramus.model.Port;
import ovh.ramus.model.ShipType;
import ovh.ramus.service.MaritimeDataService;
import ovh.ramus.util.ConfigLoader;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        System.out.println("Maritime Data Client - GUS API");
        System.out.println("================================");

        GUSApiClient apiClient = new GUSApiClient(ConfigLoader.loadApiBaseUrl());
        MaritimeDataService service = new MaritimeDataService();

        try {
            // Test MInd111 endpoint - Ships by port (basic)
            System.out.println("\n=== Testing MInd111 Endpoint ===");
            System.out.println("Fetching all ships by port (basic)...");
            List<MInd111> mind111Data = apiClient.fetchMInd111();
            System.out.println("Total records: " + mind111Data.size());
            
            if (!mind111Data.isEmpty()) {
                MInd111 sample = mind111Data.get(0);
                System.out.println("Sample record: " + sample.getDate() + 
                    " - Gdańsk: " + sample.getGdansk() + 
                    ", Gdynia: " + sample.getGdynia() +
                    ", Szczecin: " + sample.getSzczecin() +
                    ", Świnoujście: " + sample.getSwinoujscie());
                System.out.println("Total ships: " + sample.getTotalShips());
            }

            // Test MInd112 endpoint - Ships by port and type
            System.out.println("\n=== Testing MInd112 Endpoint ===");
            System.out.println("Fetching ship data for Gdańsk...");
            List<MInd112> gdanskData = service.fetchShipData(Port.GDANSK, null, 2020, 2023);
            
            System.out.println("Total records: " + gdanskData.size());
            
            // Aggregate by year
            Map<Integer, Integer> byYear = service.aggregateByYear(gdanskData);
            System.out.println("\nShip count by year in Gdańsk:");
            byYear.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(e -> System.out.println("  " + e.getKey() + ": " + e.getValue()));

            // Aggregate by ship type
            Map<ShipType, Integer> byType = service.aggregateByShipType(gdanskData);
            System.out.println("\nShip count by type in Gdańsk (2020-2023):");
            byType.forEach((type, count) -> System.out.println("  " + type.toString() + ": " + count));

            // Test MInd112 by ship type filter
            System.out.println("\n=== Testing MInd112 with Ship Type Filter ===");
            System.out.println("Fetching Cargo ships across all ports...");
            List<MInd112> cargoData = service.fetchShipData(null, ShipType.CARGO, 2020, 2023);
            System.out.println("Total Cargo ship records: " + cargoData.size());
            
            Map<Port, Integer> cargoByPort = service.aggregateByPort(cargoData);
            System.out.println("\nCargo ships by port (2020-2023):");
            cargoByPort.forEach((port, count) -> System.out.println("  " + port.toString() + ": " + count));

            // Test MInd113 endpoint
            System.out.println("\n=== Testing MInd113 Endpoint ===");
            System.out.println("Fetching MInd113 data by ship type...");
            List<MInd113> mind113Data = apiClient.fetchMInd113ByShipType(ShipType.PASSENGER);
            System.out.println("Total Passenger ship records: " + mind113Data.size());
            
            if (!mind113Data.isEmpty()) {
                MInd113 sample113 = mind113Data.getFirst();
                System.out.println("Sample record: " + sample113.getDate() + 
                    " - Type: " + sample113.getSingleParam() +
                    ", Gdańsk: " + sample113.getGdansk() +
                    ", Gdynia: " + sample113.getGdynia());
            }

        } catch (Exception e) {
            System.err.println("Error fetching data: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
