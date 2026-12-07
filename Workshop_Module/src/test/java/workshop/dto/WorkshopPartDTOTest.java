package workshop.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class WorkshopPartDTOTest {

    @Test
    void shouldCreateDtoWithAllFields() {
        WorkshopPartDTO dto = new WorkshopPartDTO(1, "Filtr oleju", 5);

        assertEquals(1, dto.id());
        assertEquals("Filtr oleju", dto.nazwa());
        assertEquals(5, dto.ilosc());
    }

    @Test
    void shouldCreateDtoWithoutIdSettingIdToNull() {
        WorkshopPartDTO dto = new WorkshopPartDTO("Klocki hamulcowe", 2);

        assertNull(dto.id());
        assertEquals("Klocki hamulcowe", dto.nazwa());
        assertEquals(2, dto.ilosc());
    }

    @Test
    void shouldThrowNullPointerExceptionWhenNameIsNullInCanonicalConstructor() {
        NullPointerException ex = assertThrows(
                NullPointerException.class,
                () -> new WorkshopPartDTO(1, null, 3)
        );
        assertEquals("Nazwa części nie może być null", ex.getMessage());
    }

    @Test
    void shouldThrowNullPointerExceptionWhenNameIsNullInTwoArgConstructor() {
        NullPointerException ex = assertThrows(
                NullPointerException.class,
                () -> new WorkshopPartDTO(null, 3)
        );
        assertEquals("Nazwa części nie może być null", ex.getMessage());
    }

    @Test
    void shouldSupportRecordEqualityAndHashCode() {
        WorkshopPartDTO first = new WorkshopPartDTO(10, "Świeca zapłonowa", 4);
        WorkshopPartDTO second = new WorkshopPartDTO(10, "Świeca zapłonowa", 4);
        WorkshopPartDTO different = new WorkshopPartDTO(11, "Świeca zapłonowa", 4);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
    }
}
