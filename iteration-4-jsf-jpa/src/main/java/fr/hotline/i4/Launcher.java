package fr.hotline.i4;

import java.io.File;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

/**
 * Lance l'application sur un Tomcat 10.1 embarque.
 *
 * <p>Contrairement aux iterations JSP/JDBC, on deploie le WAR explose
 * (target/hotline-iteration-4) : Hibernate et les entites JPA doivent etre
 * charges par le meme classloader que l'application web.</p>
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(env("HOTLINE_PORT", "8084"));

        File webapp = new File("target/hotline-iteration-4");
        if (!webapp.isDirectory()) {
            throw new IllegalStateException("WAR explose absent. Lancez d'abord : mvnw package");
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(new File("target/tomcat").getAbsolutePath());
        tomcat.setPort(port);
        tomcat.getConnector();

        Context context = tomcat.addWebapp("", webapp.getAbsolutePath());
        context.setParentClassLoader(Launcher.class.getClassLoader());

        tomcat.start();
        System.out.println();
        System.out.println("Hotline - iteration 4 (JSF + JPA)");
        System.out.println("URL : http://localhost:" + port + "/");
        System.out.println("Base : JPA / Hibernate (voir META-INF/persistence.xml)");
        System.out.println("Ctrl+C pour arreter.");
        tomcat.getServer().await();
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
