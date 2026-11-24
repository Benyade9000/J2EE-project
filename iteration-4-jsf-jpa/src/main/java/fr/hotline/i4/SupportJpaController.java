package fr.hotline.i4;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

/**
 * Interface entre le bean manage et JPA.
 *
 * <p>Chaque operation ouvre un EntityManager, demarre une transaction,
 * la valide ou l'annule, puis ferme l'EntityManager.</p>
 */
public class SupportJpaController {

    public Client findClient(String email) {
        EntityManager em = Jpa.em();
        try {
            return findClient(em, email);
        } finally {
            em.close();
        }
    }

    public Ticket createTicket(String email, String sujet, String description) {
        EntityManager em = Jpa.em();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Client client = findClient(em, email);
            if (client == null) {
                throw new IllegalArgumentException("Client inconnu : " + email);
            }
            Ticket ticket = new Ticket();
            ticket.setClient(client);
            ticket.setSujet(sujet.trim());
            ticket.setDescription(description.trim());
            ticket.setStatut("OUVERT");
            em.persist(ticket);
            tx.commit();
            return ticket;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Ticket registerAndCreateTicket(String email, String prenom, String nom, String telephone,
                                          String sujet, String description) {
        EntityManager em = Jpa.em();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Client client = findClient(em, email);
            if (client == null) {
                client = new Client();
                client.setEmail(email.trim());
                client.setPrenom(prenom.trim());
                client.setNom(nom.trim());
                client.setTelephone(telephone.trim());
                em.persist(client);
            }
            Ticket ticket = new Ticket();
            ticket.setClient(client);
            ticket.setSujet(sujet.trim());
            ticket.setDescription(description.trim());
            ticket.setStatut("OUVERT");
            em.persist(ticket);
            tx.commit();
            return ticket;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Ticket> findAllTickets() {
        EntityManager em = Jpa.em();
        try {
            return em.createQuery(
                    "select t from Ticket t join fetch t.client order by t.dateCreation desc, t.id desc",
                    Ticket.class).getResultList();
        } finally {
            em.close();
        }
    }

    private Client findClient(EntityManager em, String email) {
        List<Client> clients = em.createQuery(
                        "select c from Client c where lower(c.email) = lower(:email)", Client.class)
                .setParameter("email", email.trim())
                .setMaxResults(1)
                .getResultList();
        return clients.isEmpty() ? null : clients.get(0);
    }
}
