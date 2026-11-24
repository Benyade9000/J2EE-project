package fr.hotline.i4;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class JpaSmokeTest {

    @Test
    void enregistreUnClientEtUnTicket() {
        System.setProperty("HOTLINE_DB_URL",
                "jdbc:h2:mem:hotline_i4_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        SupportJpaController controller = new SupportJpaController();
        Ticket ticket = controller.registerAndCreateTicket(
                "test@exemple.fr", "Test", "Jpa", "0600000000",
                "Sujet", "Description");
        assertNotNull(ticket);
        assertNotNull(ticket.getId());
        assertNotNull(controller.findClient("test@exemple.fr"));
    }
}
