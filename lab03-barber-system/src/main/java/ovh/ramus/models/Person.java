package ovh.ramus.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Person {
    private int id;
    private Integer salonId;  // Nullable - only employees and cashiers have a salon
    private String name;
    private PersonRole role;
}
