package fr.hotline.i4;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

/**
 * Fabrique unique d'EntityManager pour l'iteration 4.
 *
 * <p>La configuration par defaut (H2) est dans META-INF/persistence.xml.
 * Les variables d'environnement permettent de basculer sur MySQL sans
 * modifier le code ni le fichier XML.</p>
 */
public final class Jpa {

    private static volatile EntityManagerFactory emf;

    private Jpa() {
    }

    public static EntityManager em() {
        return emf().createEntityManager();
    }

    public static EntityManagerFactory emf() {
        EntityManagerFactory local = emf;
        if (local == null) {
            synchronized (Jpa.class) {
                local = emf;
                if (local == null) {
                    local = build();
                    emf = local;
                }
            }
        }
        return local;
    }

    private static EntityManagerFactory build() {
        Map<String, String> overrides = new HashMap<>();
        String url = env("HOTLINE_DB_URL", null);
        if (url != null) {
            overrides.put("jakarta.persistence.jdbc.url", url);
            overrides.put("jakarta.persistence.jdbc.driver", url.startsWith("jdbc:mysql")
                    ? "com.mysql.cj.jdbc.Driver"
                    : "org.h2.Driver");
        }
        String user = env("HOTLINE_DB_USER", null);
        if (user != null) {
            overrides.put("jakarta.persistence.jdbc.user", user);
        }
        String password = env("HOTLINE_DB_PASSWORD", null);
        if (password != null) {
            overrides.put("jakarta.persistence.jdbc.password", password);
        }
        return Persistence.createEntityManagerFactory("hotlinePU", overrides);
    }

    public static void close() {
        EntityManagerFactory local = emf;
        if (local != null) {
            local.close();
            emf = null;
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
