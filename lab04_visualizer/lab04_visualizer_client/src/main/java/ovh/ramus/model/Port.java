package ovh.ramus.model;

import lombok.Getter;

@Getter
public enum Port {
    GDANSK("Gdańsk"),
    GDYNIA("Gdynia"),
    SZCZECIN("Szczecin"),
    SWINOUJSCIE("Świnoujście");

    private final String name;

    Port(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }

    /**
     * Get port from name
     */
    public static Port fromString(String name) {
        for (Port port : values()) {
            if (port.name.equals(name)) {
                return port;
            }
        }
        return null;
    }
}
