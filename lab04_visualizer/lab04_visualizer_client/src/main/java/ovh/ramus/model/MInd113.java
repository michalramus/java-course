package ovh.ramus.model;

import lombok.Data;

/**
 * Model for MInd113 (C003MInd113e) - Ship count by date and ship type with port columns
 */
@Data
public class MInd113 implements ShipData {
    private long id;
    private String date;         // Date in format "2019-01-01T00:00:00"
    private String singleParam;   // Ship type (en) - Cargo, Other, Passenger, Tanker
    private String singleParamPl; // Ship type (pl)
    private int gdansk;          // Ship count in Gdańsk
    private int gdynia;          // Ship count in Gdynia
    private int szczecin;        // Ship count in Szczecin
    private int swinoujscie;     // Ship count in Świnoujście
    
    // For ShipData interface compatibility
    public int getYear() {
        if (date != null && date.length() >= 4) {
            return Integer.parseInt(date.substring(0, 4));
        }
        return 0;
    }
    
    public String getMapParam() {
        return "All"; // This model represents all ports
    }
    
    public int getTotalShips() {
        return gdansk + gdynia + szczecin + swinoujscie;
    }
}
