package ovh.ramus.model;

import lombok.Data;

/**
 * Model for MInd112 (C002MInd112e) - Ship count by date, port, and ship type
 */
@Data
public class MInd112 implements ShipData {
    private long id;
    private String date;         // Date in format "2019-01-01T00:00:00"
    private String mapParam;     // Port name (Gdańsk, Gdynia, Szczecin, Świnoujście)
    private String multiParam;   // Ship type (en) - Cargo, Other, Passenger, Tanker
    private String multiParamPl; // Ship type (pl)
    private int value;           // Number of ships
    
    // For ShipData interface compatibility
    public int getYear() {
        if (date != null && date.length() >= 4) {
            return Integer.parseInt(date.substring(0, 4));
        }
        return 0;
    }
}
