package workshop.adapter;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import workshop.dto.WorkshopPartDTO;
import workshop.port.WorkshopPartPort;

/**
 * Adapter bazodanowy implementujący WorkshopPartPort dla H2 — odpowiada za SQL tabeli czesci i mapowanie DTO, delegując JDBC do JdbcHelper.
 */
public class DatabaseAdapter implements WorkshopPartPort {

    private static final String DEFAULT_URL = "jdbc:h2:./test_warsztat";
    private static final String DEFAULT_USER = "sa";
    private static final String DEFAULT_PASSWORD = "";

    private static final String CREATE_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS czesci (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "nazwa VARCHAR(100), " +
            "ilosc INT)";

    private static final String INSERT_SQL =
            "INSERT INTO czesci (nazwa, ilosc) VALUES (?, ?)";

    private static final String SELECT_ALL_SQL =
            "SELECT id, nazwa, ilosc FROM czesci";

    private static final String SELECT_BY_ID_SQL =
            "SELECT id, nazwa, ilosc FROM czesci WHERE id = ?";

    private static final String DELETE_BY_ID_SQL =
            "DELETE FROM czesci WHERE id = ?";

    private final JdbcHelper jdbcHelper;

    public DatabaseAdapter() {
        this(DEFAULT_URL, DEFAULT_USER, DEFAULT_PASSWORD);
    }

    public DatabaseAdapter(String jdbcUrl, String user, String password) {
        this(new JdbcHelper(jdbcUrl, user, password));
    }

    public DatabaseAdapter(JdbcHelper jdbcHelper) {
        this.jdbcHelper = Objects.requireNonNull(jdbcHelper, "JdbcHelper nie może być null");
        initSchema();
    }

    private void initSchema() {
        jdbcHelper.execute(CREATE_TABLE_SQL);
    }

    @Override
    public WorkshopPartDTO save(WorkshopPartDTO item) {
        Optional<Integer> generatedId = jdbcHelper.insertAndReturnKey(INSERT_SQL, pstmt -> {
            pstmt.setString(1, item.nazwa());
            pstmt.setInt(2, item.ilosc());
        });
        return generatedId
                .map(id -> new WorkshopPartDTO(id, item.nazwa(), item.ilosc()))
                .orElse(item);
    }

    @Override
    public List<WorkshopPartDTO> findAll() {
        return jdbcHelper.query(SELECT_ALL_SQL, this::mapRow);
    }

    @Override
    public Optional<WorkshopPartDTO> findById(Integer id) {
        return jdbcHelper.queryForObject(
                SELECT_BY_ID_SQL,
                pstmt -> pstmt.setInt(1, id),
                this::mapRow
        );
    }

    @Override
    public void deleteById(Integer id) {
        jdbcHelper.update(DELETE_BY_ID_SQL, pstmt -> pstmt.setInt(1, id));
    }

    private WorkshopPartDTO mapRow(ResultSet rs) throws SQLException {
        return new WorkshopPartDTO(
                rs.getInt("id"),
                rs.getString("nazwa"),
                rs.getInt("ilosc")
        );
    }
}
