package ovh.ramus.rivers.common.interfaces;

/**
 * Interface for control center operations
 */
public interface IControlCenter {
    /**
     * Sets the host and port of a retention basin (retention basin registers itself)
     * @param port port number
     * @param host host address
     */
    void assignRetentionBasin(int port, String host);
}
