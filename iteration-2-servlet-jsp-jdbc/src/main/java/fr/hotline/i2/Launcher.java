package fr.hotline.i2;

import java.io.File;
import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/** Lance l'application sur un Tomcat 11 embarque (aucune installation de serveur). */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(env("HOTLINE_PORT", "8082"));

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(new File("target/tomcat").getAbsolutePath());
        tomcat.setPort(port);
        tomcat.getConnector();

        File webapp = new File("src/main/webapp");
        Context context = tomcat.addWebapp("", webapp.getAbsolutePath());

        // Rend target/classes visible comme /WEB-INF/classes (mode "developpement").
        WebResourceRoot resources = new StandardRoot(context);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                new File("target/classes").getAbsolutePath(), "/"));
        context.setResources(resources);

        tomcat.start();
        System.out.println();
        System.out.println("Hotline - iteration 2 (Servlet + JSP + JDBC)");
        System.out.println("URL : http://localhost:" + port + "/");
        System.out.println("Base : " + Db.url());
        System.out.println("Ctrl+C pour arreter.");
        tomcat.getServer().await();
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
