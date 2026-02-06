package ovh.ramus.rivers.common;

import lombok.experimental.UtilityClass;

/**
 * Protocol utility class for encoding and decoding TCP/IP messages
 * 
 * Formal grammar:
 * <pre>
 * digit excluding zero = "1" | "2" | "3" | "4" | "5" | "6" | "7" | "8" | "9" ;
 * digit                = "0" | digit excluding zero ;
 * positive integer     = digit excluding zero, { digit } ;
 * 
 * host         = positive integer, ".", positive integer, ".", positive integer, ".", positive integer ;
 * get method   = "gwd" | "gfp" ;
 * set method   = "swd:", positive integer | "swi:", positive integer, ",", positive integer 
 *              | "srd:", positive integer | "srf:", positive integer ;
 * assign method = "arb:", positive integer, ",", host | "ars:", positive integer, ",", host ;
 * 
 * request  = get method | set method | assign method ;
 * response = positive integer | "OK" ;
 * </pre>
 * 
 * Extended protocol (reporting):
 * <pre>
 * report inflow         = "rif:", positive integer ;
 * report section status = "rss:", positive integer, ",", positive integer, ",", positive integer ;
 * </pre>
 */
@UtilityClass
public class Protocol {
    
    // Parse result records
    public record WaterInflowData(int waterInflow, int port) {}
    public record InflowReport(int inflow, int port) {}
    public record SectionStatusReport(int waterInput, int waterOutput, int rainfall, int port) {}
    
    // Get methods
    public static final String GET_WATER_DISCHARGE = "gwd";
    public static final String GET_FILLING_PERCENTAGE = "gfp";
    
    // Set methods (prefixes)
    public static final String SET_WATER_DISCHARGE = "swd:";
    public static final String SET_WATER_INFLOW = "swi:";
    public static final String SET_REAL_DISCHARGE = "srd:";
    public static final String SET_RAINFALL = "srf:";
    public static final String REPORT_INFLOW = "rif:";    // EXTENDED PROTOCOL: Report basin inflow to control center
    public static final String REPORT_SECTION_STATUS = "rss:";  // EXTENDED PROTOCOL: Report river section status (input,output,rainfall,port)
    
    // Assign methods (prefixes)
    public static final String ASSIGN_RETENTION_BASIN = "arb:";
    public static final String ASSIGN_RIVER_SECTION = "ars:";
    
    /**
     * Creates a get water discharge request
     */
    public static String createGetWaterDischargeRequest() {
        return GET_WATER_DISCHARGE;
    }
    
    /**
     * Creates a get filling percentage request
     */
    public static String createGetFillingPercentageRequest() {
        return GET_FILLING_PERCENTAGE;
    }
    
    /**
     * Creates a set water discharge request
     */
    public static String createSetWaterDischargeRequest(int waterDischarge) {
        return SET_WATER_DISCHARGE + waterDischarge;
    }
    
    /**
     * Creates a set water inflow request
     */
    public static String createSetWaterInflowRequest(int waterInflow, int port) {
        return SET_WATER_INFLOW + waterInflow + "," + port;
    }
    
    /**
     * Creates a set real discharge request
     */
    public static String createSetRealDischargeRequest(int realDischarge) {
        return SET_REAL_DISCHARGE + realDischarge;
    }
    
    /**
     * Creates a set rainfall request
     */
    public static String createSetRainfallRequest(int rainfall) {
        return SET_RAINFALL + rainfall;
    }
    
    /**
     * Creates a report inflow request (basin to control center)
     */
    public static String createReportInflowRequest(int inflow, int port) {
        return REPORT_INFLOW + inflow + "," + port;
    }
    
    /**
     * Creates a river section status report (input, output, rainfall, port)
     */
    public static String createReportSectionStatusRequest(int waterInput, int waterOutput, int rainfall, int port) {
        return REPORT_SECTION_STATUS + waterInput + "," + waterOutput + "," + rainfall + "," + port;
    }
    
    /**
     * Creates an assign retention basin request
     */
    public static String createAssignRetentionBasinRequest(int port, String host) {
        return ASSIGN_RETENTION_BASIN + port + "," + host;
    }
    
    /**
     * Creates an assign river section request
     */
    public static String createAssignRiverSectionRequest(int port, String host) {
        return ASSIGN_RIVER_SECTION + port + "," + host;
    }
    
    /**
     * Creates a response message
     */
    public static String createResponse(long value) {
        return String.valueOf(value);
    }
    
    /**
     * Parses a response message
     */
    public static long parseResponse(String response) {
        try {
            return Long.parseLong(response.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid response format: " + response, e);
        }
    }
    

    /**
     * Checks if the request is a set water discharge method
     */
    public static boolean isSetWaterDischarge(String request) {
        return request.startsWith(SET_WATER_DISCHARGE);
    }
    
    /**
     * Parses the value from a set water discharge request
     */
    public static int parseSetWaterDischarge(String request) {
        return Integer.parseInt(request.substring(SET_WATER_DISCHARGE.length()));
    }
    
    /**
     * Checks if the request is a set water inflow method
     */
    public static boolean isSetWaterInflow(String request) {
        return request.startsWith(SET_WATER_INFLOW);
    }
    
    /**
     * Parses the values from a set water inflow request
     * @return WaterInflowData with waterInflow and port
     */
    public static WaterInflowData parseSetWaterInflow(String request) {
        String values = request.substring(SET_WATER_INFLOW.length());
        String[] parts = values.split(",");
        return new WaterInflowData(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }
    
    /**
     * Checks if the request is a set real discharge method
     */
    public static boolean isSetRealDischarge(String request) {
        return request.startsWith(SET_REAL_DISCHARGE);
    }
    
    /**
     * Parses the value from a set real discharge request
     */
    public static int parseSetRealDischarge(String request) {
        return Integer.parseInt(request.substring(SET_REAL_DISCHARGE.length()));
    }
    
    /**
     * Checks if the request is a set rainfall method
     */
    public static boolean isSetRainfall(String request) {
        return request.startsWith(SET_RAINFALL);
    }
    
    /**
     * Parses the value from a set rainfall request
     */
    public static int parseSetRainfall(String request) {
        return Integer.parseInt(request.substring(SET_RAINFALL.length()));
    }
    
    
    
    /**
     * Checks if the request is a report inflow method
     */
    public static boolean isReportInflow(String request) {
        return request.startsWith(REPORT_INFLOW);
    }
    
    /**
     * Parses the values from a report inflow request
     * @return InflowReport with inflow and port
     */
    public static InflowReport parseReportInflow(String request) {
        String values = request.substring(REPORT_INFLOW.length());
        String[] parts = values.split(",");
        return new InflowReport(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }
    
    /**
     * Checks if the message is a report section status message
     */
    public static boolean isReportSectionStatus(String message) {
        return message != null && message.startsWith(REPORT_SECTION_STATUS);
    }
    
    /**
     * Parses river section status report: rss:input,output,rainfall,port
     * @return SectionStatusReport with waterInput, waterOutput, rainfall, and port
     */
    public static SectionStatusReport parseReportSectionStatus(String message) {
        String data = message.substring(REPORT_SECTION_STATUS.length());
        String[] parts = data.split(",");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid section status format: " + message);
        }
        return new SectionStatusReport(
            Integer.parseInt(parts[0].trim()),  // waterInput
            Integer.parseInt(parts[1].trim()),  // waterOutput
            Integer.parseInt(parts[2].trim()),  // rainfall
            Integer.parseInt(parts[3].trim())   // port
        );
    }
    
    /**
     * Checks if the request is an assign retention basin method
     */
    public static boolean isAssignRetentionBasin(String request) {
        return request.startsWith(ASSIGN_RETENTION_BASIN);
    }
    
    /**
     * Parses the values from an assign retention basin request
     * @return HostPort with host and port
     */
    public static HostPort parseAssignRetentionBasin(String request) {
        String values = request.substring(ASSIGN_RETENTION_BASIN.length());
        String[] parts = values.split(",", 2);
        return new HostPort(parts[1], Integer.parseInt(parts[0]));
    }
    
    /**
     * Checks if the request is an assign river section method
     */
    public static boolean isAssignRiverSection(String request) {
        return request.startsWith(ASSIGN_RIVER_SECTION);
    }
    
    /**
     * Parses the values from an assign river section request
     * @return HostPort with host and port
     */
    public static HostPort parseAssignRiverSection(String request) {
        String values = request.substring(ASSIGN_RIVER_SECTION.length());
        String[] parts = values.split(",", 2);
        return new HostPort(parts[1], Integer.parseInt(parts[0]));
    }
}
