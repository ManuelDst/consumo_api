
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * Accesso al database SQLite locale usato come cache.
 */
public class PokemonDao {

    private final String url;

    public PokemonDao(String dbFile) throws SQLException {
        this.url = "jdbc:sqlite:" + dbFile;
        createTableIfNotExists();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void createTableIfNotExists() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS pokemon (
                    id    INTEGER PRIMARY KEY,
                    name  TEXT NOT NULL UNIQUE,
                    type1 TEXT NOT NULL,
                    type2 TEXT
                )""";
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.execute(sql);
        }
    }

    /**
     * Cerca per id (se la chiave è numerica) oppure per nome.
     */
    public Optional<Pokemon> find(String key) throws SQLException {
        boolean numeric = key.chars().allMatch(Character::isDigit);
        String sql = numeric
                ? "SELECT id, name, type1, type2 FROM pokemon WHERE id = ?"
                : "SELECT id, name, type1, type2 FROM pokemon WHERE name = ?";

        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (numeric) {
                ps.setInt(1, Integer.parseInt(key));
            } else {
                ps.setString(1, key.toLowerCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Pokemon(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("type1"),
                            rs.getString("type2")));
                }
            }
        }
        return Optional.empty();
    }

    public void save(Pokemon p) throws SQLException {
        String sql = "INSERT OR REPLACE INTO pokemon (id, name, type1, type2) VALUES (?, ?, ?, ?)";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.id());
            ps.setString(2, p.name());
            ps.setString(3, p.type1());
            ps.setString(4, p.type2());
            ps.executeUpdate();
        }
    }
}