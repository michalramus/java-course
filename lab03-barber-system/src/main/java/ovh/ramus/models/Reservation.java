package ovh.ramus.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {
    private int id;
    private int salonId;
    private LocalDateTime dateTime;
    private int serviceId;
    private int employeeId;
    private int clientId;
    private ReservationStatus status;
}
