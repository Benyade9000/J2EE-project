package fr.hotline.i3;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Point d'acces JDBC unique de l'iteration 3.
 *
 * <p>Par defaut l'application utilise H2 en mode MySQL : aucun serveur a installer
 * pour tester. Pour le rendu, definir les variables d'environnement :</p>
 *
 * <pre>
 * HOTLINE_DB_URL=jdbc:mysql://localhost:3306/hotline?useSSL=false&amp;serverTimezone=UTC
 * HOTLINE_DB_USER=root
 * HOTLINE_DB_PASSWORD=
 * </pre>
 */
public final class Db {

    private static final String DEFAULT_URL =
            "jdbc:h2:file:./data/hotline;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_ON_EXIT=FALSE";

    private static volatile boolean initialized;

    private Db() {
    }

    public static String url() {
        return env("HOTLINE_DB_URL", DEFAULT_URL);
    }

    public static String user() {
        return env("HOTLINE_DB_USER", url().startsWith("jdbc:mysql") ? "root" : "sa");
    }

    public static String password() {
        return env("HOTLINE_DB_PASSWORD", "");
    }

    public static Connection getConnection() throws SQLException {
        init();
        return DriverManager.getConnection(url(), user(), password());
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        try {
            loadDriver();
            try (Connection connection = DriverManager.getConnection(url(), user(), password())) {
                runSchema(connection);
            }
            initialized = true;
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Impossible d'initialiser la base de donnees ("
                    + url() + ") : " + e.getMessage(), e);
        }
    }

    private static void loadDriver() {
        String driver = url().startsWith("jdbc:mysql")
                ? "com.mysql.cj.jdbc.Driver"
                : "org.h2.Driver";
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Pilote JDBC absent : " + driver, e);
        }
    }

    private static void runSchema(Connection connection) throws SQLException, IOException {
        String script = readResource("/db/schema.sql");
        for (String statement : script.split(";")) {
            String sql = statement.trim();
            if (!sql.isEmpty()) {
                try (Statement st = connection.createStatement()) {
                    st.execute(sql);
                }
            }
        }
    }

    private static String readResource(String name) throws IOException {
        try (InputStream in = Db.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IOException("Ressource absente : " + name);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            value = System.getProperty(name);
        }
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
