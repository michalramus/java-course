package ovh.ramus.api;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ovh.ramus.model.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.List;


public class GUSApiClient {
    private final String baseUrl;
    private final HttpClient httpClient;
    private final Gson gson;

    public GUSApiClient(String baseUrl) {
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
        this.baseUrl = baseUrl;
    }

    /**
     * Fetch MInd111 data - Ship count by date across all ports
     * @return List of MInd111 records
     */
    public List<MInd111> fetchMInd111() throws IOException, InterruptedException {
        return fetchData("/C001MInd111e", new TypeToken<List<MInd111>>() {}.getType());
    }

    /**
     * Fetch MInd112 data - Ship count by date, port, and ship type
     * @return List of MInd112 records
     */
    public List<MInd112> fetchMInd112() throws IOException, InterruptedException {
        return fetchData("/C002MInd112e", new TypeToken<List<MInd112>>() {}.getType());
    }


    /**
     * Fetch MInd112 data filtered by port
     * @param port Port enum
     * @return List of MInd112 records
     */
    public List<MInd112> fetchMInd112ByPort(Port port) throws IOException, InterruptedException {
        return fetchData("/C002MInd112e/MapParam/" + port.getName(), new TypeToken<List<MInd112>>() {}.getType());
    }

    /**
     * Fetch MInd112 data filtered by ship type (enum version)
     * @param shipType Ship type enum
     * @return List of MInd112 records
     */
    public List<MInd112> fetchMInd112ByShipType(ShipType shipType) throws IOException, InterruptedException {
        return fetchData("/C002MInd112e/MultiParam/" + shipType.toString(), new TypeToken<List<MInd112>>() {}.getType());
    }

    /**
     * Fetch MInd113 data - Ship count by date and ship type with port columns
     * @return List of MInd113 records
     */
    public List<MInd113> fetchMInd113() throws IOException, InterruptedException {
        return fetchData("/C003MInd113e", new TypeToken<List<MInd113>>() {}.getType());
    }

    /**
     * Fetch MInd113 data filtered by ship type (enum version)
     * @param shipType Ship type enum
     * @return List of MInd113 records
     */
    public List<MInd113> fetchMInd113ByShipType(ShipType shipType) throws IOException, InterruptedException {
        return fetchData("/C003MInd113e/SingleParam/" + shipType.toString(), new TypeToken<List<MInd113>>() {}.getType());
    }

    /**
     * @param endpoint API endpoint
     * @param typeToken Type token for JSON deserialization
     * @param <T> Type of data to return
     * @return List of records
     */
    private <T> List<T> fetchData(String endpoint, java.lang.reflect.Type typeToken) 
            throws IOException, InterruptedException {
        String url = baseUrl + endpoint;
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                return gson.fromJson(response.body(), typeToken);
            } else if (response.statusCode() == 204) {
                System.out.println("No content returned from API for endpoint: " + endpoint);
                return Collections.emptyList();
            } else {
                System.err.println("Error fetching data from " + url + ": " + response.statusCode());
                return Collections.emptyList();
            }
        } catch (Exception e) {
            System.err.println("Exception while fetching data: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
