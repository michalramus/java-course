package ovh.ramus.rivers.common.interfaces;

/**
 * Interface for environment operations
 */
public interface IEnvironment {
    /**
     * Sets the host and port of a river section (river section registers itself)
     * @param port port number
     * @param host host address
     */
    void assignRiverSection(int port, String host);
}
