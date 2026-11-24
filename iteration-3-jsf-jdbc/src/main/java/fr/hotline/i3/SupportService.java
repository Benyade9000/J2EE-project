package fr.hotline.i3;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Couche metier de l'iteration 3.
 *
 * <p>La servlet ne parle plus directement a JDBC : elle appelle ce service.
 * L'inscription et la creation du ticket partagent la meme transaction.</p>
 */
public class SupportService {

    private final ClientDao clientDao = new ClientDao();
    private final TicketDao ticketDao = new TicketDao();

    public Client findClient(String email) throws SQLException {
        return clientDao.findByEmail(email.trim());
    }

    public Ticket createTicket(String email, String sujet, String description) throws SQLException {
        Client client = clientDao.findByEmail(email.trim());
        if (client == null) {
            throw new IllegalArgumentException("Client inconnu : " + email);
        }
        return ticketDao.create(client.getId(), sujet, description);
    }

    public Ticket registerAndCreateTicket(String email, String prenom, String nom, String telephone,
                                          String sujet, String description) throws SQLException {
        try (Connection cn = Db.getConnection()) {
            boolean previousAutoCommit = cn.getAutoCommit();
            cn.setAutoCommit(false);
            try {
                Client client = clientDao.findByEmail(cn, email.trim());
                if (client == null) {
                    client = new Client();
                    client.setEmail(email.trim());
                    client.setPrenom(prenom.trim());
                    client.setNom(nom.trim());
                    client.setTelephone(telephone.trim());
                    client = clientDao.create(cn, client);
                }
                Ticket ticket = ticketDao.create(cn, client.getId(), sujet, description);
                cn.commit();
                return ticket;
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            } finally {
                cn.setAutoCommit(previousAutoCommit);
            }
        }
    }

    public Ticket findTicket(long id) throws SQLException {
        return ticketDao.findById(id);
    }

    public List<Ticket> findAllTickets() throws SQLException {
        return ticketDao.findAll();
    }
}
