package ovh.ramus.service;

import ovh.ramus.api.GUSApiClient;
import ovh.ramus.model.MInd112;
import ovh.ramus.model.Port;
import ovh.ramus.model.ShipType;
import ovh.ramus.util.ConfigLoader;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;


public class MaritimeDataService {
    private final GUSApiClient apiClient;

    public MaritimeDataService() {
        this.apiClient = new GUSApiClient(ConfigLoader.loadApiBaseUrl());
    }

    public MaritimeDataService(GUSApiClient apiClient) {
        this.apiClient = apiClient;
    }


    /**
     * Fetch ship count data with optional filters using MInd112 endpoint
     *
     * @param port      Port filter (null for all ports)
     * @param shipType  Ship type filter (null for all types)
     * @param startYear Start year (null for all years)
     * @param endYear   End year (null for all years)
     * @return Filtered list of ship data
     */
    public List<MInd112> fetchShipData(Port port, ShipType shipType, Integer startYear, Integer endYear)
            throws IOException, InterruptedException {
        List<MInd112> data;

        // Fetch data based on filters
        if (port != null && shipType != null) {
            // Fetch by port and filter by ship type in memory
            data = apiClient.fetchMInd112ByPort(port);
            data = data.stream()
                    .filter(d -> shipType.toString().equals(d.getMultiParam()))
                    .collect(Collectors.toList());
        } else if (port != null) {
            data = apiClient.fetchMInd112ByPort(port);
        } else if (shipType != null) {
            data = apiClient.fetchMInd112ByShipType(shipType);
        } else {
            data = apiClient.fetchMInd112();
        }

        // Filter by date range
        if (startYear != null || endYear != null) {
            final int start = startYear != null ? startYear : 0;
            final int end = endYear != null ? endYear : Integer.MAX_VALUE;
            data = data.stream()
                    .filter(d -> d.getYear() >= start && d.getYear() <= end)
                    .collect(Collectors.toList());
        }

        return data;
    }


    /**
     * Aggregate ship data by year
     *
     * @param data List of ship data
     * @return Map of year to total ship count
     */
    public Map<Integer, Integer> aggregateByYear(List<MInd112> data) {
        return data.stream()
                .collect(Collectors.groupingBy(
                        MInd112::getYear,
                        Collectors.summingInt(MInd112::getValue)
                ));
    }

    /**
     * Aggregate ship data by port
     *
     * @param data List of ship data
     * @return Map of port to total ship count
     */
    public Map<Port, Integer> aggregateByPort(List<MInd112> data) {
        return data.stream()
                .map(d -> Map.entry(Objects.requireNonNull(Port.fromString(d.getMapParam())), d.getValue()))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.summingInt(Map.Entry::getValue)
                ));
    }

    /**
     * Aggregate ship data by ship type
     *
     * @param data List of ship data
     * @return Map of ship type to total ship count
     */
    public Map<ShipType, Integer> aggregateByShipType(List<MInd112> data) {
        return data.stream()
                .map(d -> Map.entry(Objects.requireNonNull(ShipType.fromString(d.getMultiParam())), d.getValue()))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.summingInt(Map.Entry::getValue)
                ));
    }

}
