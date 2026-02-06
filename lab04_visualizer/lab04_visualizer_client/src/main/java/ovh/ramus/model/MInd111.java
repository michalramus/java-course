package ovh.ramus.model;

import lombok.Data;

/**
 * Model for MInd111 (C001MInd111e) - Ship count with date and ports as columns
 */
@Data
public class MInd111 implements ShipData {
    private long id;
    private String date;         // Date in format "2019-01-01T00:00:00"
    private int gdansk;          // Ship count in Gdańsk
    private int gdynia;          // Ship count in Gdynia
    private int szczecin;        // Ship count in Szczecin
    private int swinoujscie;     // Ship count in Świnoujście
    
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
