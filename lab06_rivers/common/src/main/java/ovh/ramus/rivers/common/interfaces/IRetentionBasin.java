package ovh.ramus.rivers.common.interfaces;

/**
 * Interface for retention basin operations
 */
public interface IRetentionBasin {
    /**
     * Returns information about water discharge
     * @return water discharge in m³/s
     */
    int getWaterDischarge();

    /**
     * Returns information about basin filling in percent
     * @return filling percentage (0-100)
     */
    long getFillingPercentage();

    /**
     * Sets the water discharge rate
     * @param waterDischarge discharge rate in m³/s
     */
    void setWaterDischarge(int waterDischarge);

    /**
     * Sets the water inflow from a river section
     * @param waterInflow inflow rate in m³/s
     * @param port port number of the river section (acts as identifier)
     */
    void setWaterInflow(int waterInflow, int port);

    /**
     * Sets the host and port of the outgoing river section
     * @param port port number
     * @param host host address
     */
    void assignRiverSection(int port, String host);
}
