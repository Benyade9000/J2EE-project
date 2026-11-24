package fr.hotline.i1;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ticket {

    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private long id;
    private long clientId;
    private String clientEmail;
    private String clientNom;
    private String clientPrenom;
    private String sujet;
    private String description;
    private String statut = "OUVERT";
    private LocalDateTime dateCreation;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getClientId() {
        return clientId;
    }

    public void setClientId(long clientId) {
        this.clientId = clientId;
    }

    public String getClientEmail() {
        return clientEmail;
    }

    public void setClientEmail(String clientEmail) {
        this.clientEmail = clientEmail;
    }

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public String getClientPrenom() {
        return clientPrenom;
    }

    public void setClientPrenom(String clientPrenom) {
        this.clientPrenom = clientPrenom;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getDateCreationAffichee() {
        return dateCreation == null ? "" : DISPLAY.format(dateCreation);
    }

    public String getClientComplet() {
        String nom = clientPrenom == null ? "" : clientPrenom;
        if (clientNom != null && !clientNom.isBlank()) {
            nom = nom.isBlank() ? clientNom : nom + " " + clientNom;
        }
        return nom.isBlank() ? clientEmail : nom.trim();
    }
}
