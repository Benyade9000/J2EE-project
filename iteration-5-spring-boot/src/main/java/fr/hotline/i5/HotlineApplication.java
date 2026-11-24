package fr.hotline.i5;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree de l'iteration 5 : application Spring Boot autonome.
 *
 * <p>Le serveur Tomcat, la couche web Spring MVC, Thymeleaf, Spring Data JPA
 * et Hibernate sont fournis par les starters : aucun serveur a installer.</p>
 */
@SpringBootApplication
public class HotlineApplication {

    public static void main(String[] args) {
        SpringApplication.run(HotlineApplication.class, args);
    }
}
