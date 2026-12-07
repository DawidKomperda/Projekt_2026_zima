package workshop.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import workshop.dto.WorkshopPartDTO;

class DatabaseAdapterTest {

    private JdbcHelper jdbcHelper;
    private DatabaseAdapter adapter;

    @BeforeEach
    void setUp() {
        String dbName = "db_adapter_test_" + UUID.randomUUID().toString().replace("-", "");
        jdbcHelper = new JdbcHelper("jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1", "sa", "");
        adapter = new DatabaseAdapter(jdbcHelper);
    }

    @AfterEach
    void tearDown() {
        jdbcHelper.execute("SHUTDOWN");
    }

    @Test
    void shouldRejectNullJdbcHelperInConstructor() {
        NullPointerException ex = assertThrows(
                NullPointerException.class,
                () -> new DatabaseAdapter(null)
        );
        assertEquals("JdbcHelper nie może być null", ex.getMessage());
    }

    @Test
    void shouldSavePartAndReturnDtoWithGeneratedId() {
        WorkshopPartDTO saved = adapter.save(new WorkshopPartDTO("Filtr oleju", 5));

        assertNotNull(saved.id());
        assertEquals(1, saved.id());
        assertEquals("Filtr oleju", saved.nazwa());
        assertEquals(5, saved.ilosc());
    }

    @Test
    void shouldFindAllSavedParts() {
        assertTrue(adapter.findAll().isEmpty());

        adapter.save(new WorkshopPartDTO("Filtr paliwa", 2));
        adapter.save(new WorkshopPartDTO("Klocki hamulcowe", 4));

        List<WorkshopPartDTO> parts = adapter.findAll();
        assertEquals(2, parts.size());
        assertEquals("Filtr paliwa", parts.get(0).nazwa());
        assertEquals("Klocki hamulcowe", parts.get(1).nazwa());
    }

    @Test
    void shouldFindPartByIdWhenPresentAndEmptyWhenMissing() {
        WorkshopPartDTO saved = adapter.save(new WorkshopPartDTO("Pasek rozrządu", 1));

        Optional<WorkshopPartDTO> found = adapter.findById(saved.id());
        assertTrue(found.isPresent());
        assertEquals(saved, found.get());

        Optional<WorkshopPartDTO> missing = adapter.findById(999);
        assertTrue(missing.isEmpty());
    }

    @Test
    void shouldDeletePartById() {
        WorkshopPartDTO saved = adapter.save(new WorkshopPartDTO("Amortyzator", 2));

        adapter.deleteById(saved.id());

        assertTrue(adapter.findById(saved.id()).isEmpty());
        assertTrue(adapter.findAll().isEmpty());
    }

    @Test
    void shouldNotFailWhenDeletingNonExistentId() {
        adapter.deleteById(12345);
        assertTrue(adapter.findAll().isEmpty());
    }
}
