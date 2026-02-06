package ovh.ramus.rivers.common.interfaces;

/**
 * Interface for river section operations
 */
public interface IRiverSection {
    /**
     * Sets the actual water discharge from the basin at the beginning of the river section
     * @param realDischarge discharge rate in m³/s
     */
    void setRealDischarge(int realDischarge);

    /**
     * Sets the amount of atmospheric precipitation
     * @param rainfall rainfall in m³/s
     */
    void setRainfall(int rainfall);

    /**
     * Sets the host and port of the retention basin at the output
     * @param port port number
     * @param host host address
     */
    void assignRetentionBasin(int port, String host);
}
