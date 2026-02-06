package ovh.ramus.model;


public enum ShipType {
    CARGO("Cargo"),
    PASSENGER("Passenger"),
    TANKER("Tanker"),
    OTHER("Other");

    private final String shipType;

    ShipType(String shipType) {
        this.shipType = shipType;
    }

    @Override
    public String toString() {
        return shipType;
    }


    public static ShipType fromString(String apiName) {
        for (ShipType type : values()) {
            if (type.shipType.equals(apiName)) {
                return type;
            }
        }
        return null;
    }
}
