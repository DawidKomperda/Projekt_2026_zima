package workshop.adapter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Warstwa narzędziowa JDBC we wzorcu JdbcTemplate — zamyka obsługę połączeń, try-with-resources i mapowanie SQLException.
 */
public class JdbcHelper {

    @FunctionalInterface
    public interface RowMapper<T> {
        T mapRow(ResultSet rs) throws SQLException;
    }

    @FunctionalInterface
    public interface StatementBinder {
        void bind(PreparedStatement pstmt) throws SQLException;
    }

    private final String jdbcUrl;
    private final String user;
    private final String password;

    public JdbcHelper(String jdbcUrl, String user, String password) {
        this.jdbcUrl = Objects.requireNonNull(jdbcUrl, "jdbcUrl nie może być null");
        this.user = Objects.requireNonNull(user, "user nie może być null");
        this.password = Objects.requireNonNull(password, "password nie może być null");
    }

    public void execute(String sql) {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Błąd podczas wykonywania polecenia SQL: " + e.getMessage(), e);
        }
    }

    public int update(String sql, StatementBinder binder) {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(pstmt);
            }
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Błąd podczas modyfikacji danych w bazie: " + e.getMessage(), e);
        }
    }

    public Optional<Integer> insertAndReturnKey(String sql, StatementBinder binder) {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (binder != null) {
                binder.bind(pstmt);
            }
            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return Optional.of(keys.getInt(1));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Błąd podczas wstawiania rekordu do bazy: " + e.getMessage(), e);
        }
    }

    public <T> List<T> query(String sql, RowMapper<T> rowMapper) {
        return query(sql, null, rowMapper);
    }

    public <T> List<T> query(String sql, StatementBinder binder, RowMapper<T> rowMapper) {
        List<T> results = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(pstmt);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(rowMapper.mapRow(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new RuntimeException("Błąd podczas odczytu danych z bazy: " + e.getMessage(), e);
        }
    }

    public <T> Optional<T> queryForObject(String sql, StatementBinder binder, RowMapper<T> rowMapper) {
        List<T> results = query(sql, binder, rowMapper);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, user, password);
    }
}
