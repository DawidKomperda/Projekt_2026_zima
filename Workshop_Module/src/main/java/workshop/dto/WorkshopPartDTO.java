package workshop.dto;

import java.util.Objects;

/**
 * DTO (Java record) reprezentujące część warsztatową przekazywaną między warstwami aplikacji.
 */
public record WorkshopPartDTO(Integer id, String nazwa, int ilosc) {

    public WorkshopPartDTO {
        Objects.requireNonNull(nazwa, "Nazwa części nie może być null");
    }

    public WorkshopPartDTO(String nazwa, int ilosc) {
        this(null, nazwa, ilosc);
    }
}
