package ovh.ramus.models;

public enum ReservationStatus {
    PENDING,       // Waiting for confirmation
    CONFIRMED,     // Confirmed by salon
    PAID,          // Payment settled
    CANCELLED      // Cancelled by client or salon
}
