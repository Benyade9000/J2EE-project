package fr.hotline.i3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SupportServiceTest {

    @BeforeAll
    static void configureDatabase() {
        System.setProperty("HOTLINE_DB_URL",
                "jdbc:h2:mem:hotline_i3;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
    }

    @Test
    void inscriptionPuisNouvelleDemandePourLeMemeClient() throws Exception {
        SupportService service = new SupportService();

        Ticket premier = service.registerAndCreateTicket(
                "bob@exemple.fr", "Bob", "Durand", "0611223344",
                "Serveur inaccessible", "Le serveur ne repond plus depuis ce matin.");
        assertNotNull(premier);
        assertEquals("OUVERT", premier.getStatut());
        assertEquals("bob@exemple.fr", premier.getClientEmail());

        assertNotNull(service.findClient("bob@exemple.fr"));

        Ticket second = service.createTicket("bob@exemple.fr", "Mot de passe", "Reinitialisation demandee.");
        assertNotNull(second);
        assertNotNull(second.getId());

        List<Ticket> tickets = service.findAllTickets();
        assertEquals(2, tickets.size());
    }

    @Test
    void demandePourUnClientInconnuEstRefusee() {
        SupportService service = new SupportService();
        assertThrows(IllegalArgumentException.class,
                () -> service.createTicket("inconnu@exemple.fr", "Sujet", "Description"));
    }
}
