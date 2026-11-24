package fr.hotline.i1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class HotlineDaoTest {

    @BeforeAll
    static void configureDatabase() {
        System.setProperty("HOTLINE_DB_URL",
                "jdbc:h2:mem:hotline_i1;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
    }

    @Test
    void enregistreUnClientEtUneDemande() throws Exception {
        ClientDao clients = new ClientDao();
        Client client = new Client();
        client.setEmail("alice@exemple.fr");
        client.setPrenom("Alice");
        client.setNom("Martin");
        client.setTelephone("0601020304");
        clients.create(client);

        assertNotNull(clients.findByEmail("alice@exemple.fr"));
        assertNull(clients.findByEmail("inconnu@exemple.fr"));

        Ticket ticket = new TicketDao().create(client.getId(), "Ecran noir", "L'ecran reste noir au demarrage.");
        assertNotNull(ticket);
        assertEquals("OUVERT", ticket.getStatut());
        assertEquals("alice@exemple.fr", ticket.getClientEmail());

        List<Ticket> all = new TicketDao().findAll();
        assertEquals(1, all.size());
        assertEquals("Ecran noir", all.get(0).getSujet());
    }
}
