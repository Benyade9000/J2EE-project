package fr.hotline.i5;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Couche metier : la transaction est declaree ici, pas dans le controleur.
 *
 * <p>Spring Data JPA fournit les repositories ; {@code @Transactional} garantit
 * que l'inscription du client et la creation du ticket reussissent ensemble.</p>
 */
@Service
public class SupportService {

    private final ClientRepository clients;
    private final TicketRepository tickets;

    public SupportService(ClientRepository clients, TicketRepository tickets) {
        this.clients = clients;
        this.tickets = tickets;
    }

    @Transactional(readOnly = true)
    public boolean clientExiste(String email) {
        return clients.findByEmailIgnoreCase(email.trim()).isPresent();
    }

    @Transactional(readOnly = true)
    public Ticket findTicket(long id) {
        return tickets.findWithClientById(id)
                .orElseThrow(() -> new IllegalArgumentException("Demande introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public List<Ticket> findAllTickets() {
        return tickets.findAllByOrderByDateCreationDescIdDesc();
    }

    @Transactional
    public Ticket createTicket(String email, String sujet, String description) {
        Client client = clients.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("Client inconnu : " + email));
        return saveTicket(client, sujet, description);
    }

    @Transactional
    public Ticket registerAndCreateTicket(String email, String prenom, String nom, String telephone,
                                          String sujet, String description) {
        Client client = clients.findByEmailIgnoreCase(email.trim()).orElseGet(() -> {
            Client created = new Client();
            created.setEmail(email.trim());
            created.setPrenom(prenom.trim());
            created.setNom(nom.trim());
            created.setTelephone(telephone.trim());
            return clients.save(created);
        });
        return saveTicket(client, sujet, description);
    }

    private Ticket saveTicket(Client client, String sujet, String description) {
        Ticket ticket = new Ticket();
        ticket.setClient(client);
        ticket.setSujet(sujet.trim());
        ticket.setDescription(description.trim());
        ticket.setStatut("OUVERT");
        return tickets.save(ticket);
    }
}
