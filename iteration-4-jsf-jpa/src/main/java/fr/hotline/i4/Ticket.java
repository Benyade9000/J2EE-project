package fr.hotline.i4;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "tickets")
public class Ticket implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Long id;
    private Client client;
    private String sujet;
    private String description;
    private String statut = "OUVERT";
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    @Column(nullable = false, length = 255)
    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    @Column(nullable = false, length = 2000)
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Column(nullable = false, length = 30)
    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    @Column(name = "date_creation", nullable = false)
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    // Proprietes derivees utilisees par les vues JSF (pas de colonne en base).

    @Transient
    public String getClientEmail() {
        return client == null ? null : client.getEmail();
    }

    @Transient
    public String getClientNom() {
        return client == null ? null : client.getNom();
    }

    @Transient
    public String getClientPrenom() {
        return client == null ? null : client.getPrenom();
    }

    @Transient
    public String getClientComplet() {
        return client == null ? "" : client.getNomComplet();
    }

    @Transient
    public String getDateCreationAffichee() {
        return dateCreation == null ? "" : DISPLAY.format(dateCreation);
    }
}
