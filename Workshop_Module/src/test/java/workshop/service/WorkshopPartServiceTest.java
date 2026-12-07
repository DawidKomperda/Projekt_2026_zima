package workshop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import workshop.dto.WorkshopPartDTO;
import workshop.port.WorkshopPartPort;

class WorkshopPartServiceTest {

    private InMemoryWorkshopPartPort port;
    private WorkshopPartService service;

    @BeforeEach
    void setUp() {
        port = new InMemoryWorkshopPartPort();
        service = new WorkshopPartService(port);
    }

    @Test
    void shouldRejectNullPortInConstructor() {
        NullPointerException ex = assertThrows(
                NullPointerException.class,
                () -> new WorkshopPartService(null)
        );
        assertEquals("WorkshopPartPort nie może być null", ex.getMessage());
    }

    @Test
    void shouldAddPartAndTrimName() {
        WorkshopPartDTO saved = service.addPart("  Filtr powietrza  ", 7);

        assertEquals(1, saved.id());
        assertEquals("Filtr powietrza", saved.nazwa());
        assertEquals(7, saved.ilosc());
    }

    @Test
    void shouldAllowZeroQuantityWhenAddingPart() {
        WorkshopPartDTO saved = service.addPart("Uszczelka", 0);

        assertEquals(1, saved.id());
        assertEquals("Uszczelka", saved.nazwa());
        assertEquals(0, saved.ilosc());
    }

    @Test
    void shouldThrowWhenNameIsNullOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> service.addPart(null, 1));
        assertThrows(IllegalArgumentException.class, () -> service.addPart("", 1));
        assertThrows(IllegalArgumentException.class, () -> service.addPart("   ", 1));
    }

    @Test
    void shouldThrowWhenQuantityIsNegative() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.addPart("Pasek klinowy", -1)
        );
        assertTrue(ex.getMessage().contains("-1"));
    }

    @Test
    void shouldReturnAllSavedParts() {
        assertTrue(service.getAllParts().isEmpty());

        service.addPart("Filtr oleju", 3);
        service.addPart("Klocki hamulcowe", 2);

        List<WorkshopPartDTO> parts = service.getAllParts();
        assertEquals(2, parts.size());
        assertEquals("Filtr oleju", parts.get(0).nazwa());
        assertEquals("Klocki hamulcowe", parts.get(1).nazwa());
    }

    @Test
    void shouldFindPartByIdWhenPresent() {
        WorkshopPartDTO saved = service.addPart("Tarcza hamulcowa", 4);

        Optional<WorkshopPartDTO> found = service.getPartById(saved.id());
        assertTrue(found.isPresent());
        assertEquals(saved, found.get());
    }

    @Test
    void shouldReturnEmptyOptionalWhenPartNotFound() {
        Optional<WorkshopPartDTO> found = service.getPartById(99);
        assertTrue(found.isEmpty());
    }

    @Test
    void shouldThrowWhenGetPartByIdReceivesInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> service.getPartById(null));
        assertThrows(IllegalArgumentException.class, () -> service.getPartById(0));
        assertThrows(IllegalArgumentException.class, () -> service.getPartById(-5));
    }

    @Test
    void shouldRemovePartById() {
        WorkshopPartDTO saved = service.addPart("Akumulator", 1);

        service.removePart(saved.id());

        assertTrue(service.getPartById(saved.id()).isEmpty());
        assertTrue(service.getAllParts().isEmpty());
    }

    @Test
    void shouldThrowWhenRemovePartReceivesInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> service.removePart(null));
        assertThrows(IllegalArgumentException.class, () -> service.removePart(0));
        assertThrows(IllegalArgumentException.class, () -> service.removePart(-1));
    }

    private static class InMemoryWorkshopPartPort implements WorkshopPartPort {
        private final Map<Integer, WorkshopPartDTO> storage = new LinkedHashMap<>();
        private final AtomicInteger sequence = new AtomicInteger(0);

        @Override
        public WorkshopPartDTO save(WorkshopPartDTO item) {
            int id = item.id() != null ? item.id() : sequence.incrementAndGet();
            WorkshopPartDTO stored = new WorkshopPartDTO(id, item.nazwa(), item.ilosc());
            storage.put(id, stored);
            return stored;
        }

        @Override
        public List<WorkshopPartDTO> findAll() {
            return new ArrayList<>(storage.values());
        }

        @Override
        public Optional<WorkshopPartDTO> findById(Integer id) {
            return Optional.ofNullable(storage.get(id));
        }

        @Override
        public void deleteById(Integer id) {
            storage.remove(id);
        }
    }
}
