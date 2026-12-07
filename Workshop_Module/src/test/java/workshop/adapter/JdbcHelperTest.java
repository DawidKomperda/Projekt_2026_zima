package workshop.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcHelperTest {

    private JdbcHelper jdbcHelper;

    @BeforeEach
    void setUp() {
        String dbName = "jdbc_helper_test_" + UUID.randomUUID().toString().replace("-", "");
        jdbcHelper = new JdbcHelper("jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1", "sa", "");
        jdbcHelper.execute(
                "CREATE TABLE items (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100), qty INT)"
        );
    }

    @AfterEach
    void tearDown() {
        jdbcHelper.execute("SHUTDOWN");
    }

    @Test
    void shouldRejectNullArgumentsInConstructor() {
        assertThrows(NullPointerException.class, () -> new JdbcHelper(null, "sa", ""));
        assertThrows(NullPointerException.class, () -> new JdbcHelper("jdbc:h2:mem:test", null, ""));
        assertThrows(NullPointerException.class, () -> new JdbcHelper("jdbc:h2:mem:test", "sa", null));
    }

    @Test
    void shouldInsertAndReturnGeneratedKeys() {
        Optional<Integer> firstId = jdbcHelper.insertAndReturnKey(
                "INSERT INTO items (name, qty) VALUES (?, ?)",
                pstmt -> {
                    pstmt.setString(1, "Klucz płaski");
                    pstmt.setInt(2, 3);
                }
        );
        Optional<Integer> secondId = jdbcHelper.insertAndReturnKey(
                "INSERT INTO items (name, qty) VALUES (?, ?)",
                pstmt -> {
                    pstmt.setString(1, "Śrubokręt");
                    pstmt.setInt(2, 5);
                }
        );

        assertEquals(Optional.of(1), firstId);
        assertEquals(Optional.of(2), secondId);
    }

    @Test
    void shouldQueryAllRowsAndWithBinder() {
        jdbcHelper.insertAndReturnKey("INSERT INTO items (name, qty) VALUES ('Olej', 4)", null);
        jdbcHelper.insertAndReturnKey("INSERT INTO items (name, qty) VALUES ('Płyn', 10)", null);

        List<String> allNames = jdbcHelper.query(
                "SELECT name FROM items ORDER BY id",
                rs -> rs.getString("name")
        );
        assertEquals(List.of("Olej", "Płyn"), allNames);

        List<String> filtered = jdbcHelper.query(
                "SELECT name FROM items WHERE qty >= ?",
                pstmt -> pstmt.setInt(1, 5),
                rs -> rs.getString("name")
        );
        assertEquals(List.of("Płyn"), filtered);
    }

    @Test
    void shouldQueryForObjectReturnPresentOrEmpty() {
        Optional<Integer> id = jdbcHelper.insertAndReturnKey(
                "INSERT INTO items (name, qty) VALUES (?, ?)",
                pstmt -> {
                    pstmt.setString(1, "Żarówka H7");
                    pstmt.setInt(2, 8);
                }
        );

        Optional<String> found = jdbcHelper.queryForObject(
                "SELECT name FROM items WHERE id = ?",
                pstmt -> pstmt.setInt(1, id.orElseThrow()),
                rs -> rs.getString("name")
        );
        assertEquals(Optional.of("Żarówka H7"), found);

        Optional<String> missing = jdbcHelper.queryForObject(
                "SELECT name FROM items WHERE id = ?",
                pstmt -> pstmt.setInt(1, 999),
                rs -> rs.getString("name")
        );
        assertTrue(missing.isEmpty());
    }

    @Test
    void shouldUpdateAndDeleteRowsReturningAffectedCount() {
        Optional<Integer> id = jdbcHelper.insertAndReturnKey(
                "INSERT INTO items (name, qty) VALUES ('Wycieraczka', 2)",
                null
        );

        int updated = jdbcHelper.update(
                "UPDATE items SET qty = ? WHERE id = ?",
                pstmt -> {
                    pstmt.setInt(1, 6);
                    pstmt.setInt(2, id.orElseThrow());
                }
        );
        assertEquals(1, updated);

        int deleted = jdbcHelper.update(
                "DELETE FROM items WHERE id = ?",
                pstmt -> pstmt.setInt(1, id.orElseThrow())
        );
        assertEquals(1, deleted);

        int deletedAgain = jdbcHelper.update(
                "DELETE FROM items WHERE id = ?",
                pstmt -> pstmt.setInt(1, id.orElseThrow())
        );
        assertEquals(0, deletedAgain);
    }

    @Test
    void shouldWrapSqlExceptionsIntoRuntimeException() {
        assertThrows(RuntimeException.class, () -> jdbcHelper.execute("INVALID SQL STATEMENT"));
        assertThrows(RuntimeException.class, () -> jdbcHelper.update("DELETE FROM non_existent", null));
        assertThrows(RuntimeException.class, () -> jdbcHelper.query("SELECT * FROM non_existent", rs -> rs.getInt(1)));
        assertThrows(RuntimeException.class, () -> jdbcHelper.insertAndReturnKey("INSERT INTO non_existent VALUES (1)", null));
    }
}
