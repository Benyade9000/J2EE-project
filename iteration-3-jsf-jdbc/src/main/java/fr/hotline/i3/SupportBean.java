package fr.hotline.i3;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Bean manage CDI de l'iteration 3.
 *
 * <p>Portee session : les champs du formulaire et le brouillon de demande
 * restent disponibles entre la vue de saisie et la vue d'inscription.</p>
 */
@Named("supportBean")
@SessionScoped
public class SupportBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final SupportService service = new SupportService();

    private String email;
    private String sujet;
    private String description;
    private String prenom;
    private String nom;
    private String telephone;

    private Ticket ticket;
    private List<Ticket> tickets = new ArrayList<>();

    public String envoyer() {
        if (!validerDemande()) {
            return null;
        }
        try {
            Client client = service.findClient(email);
            if (client == null) {
                return "register?faces-redirect=true";
            }
            ticket = service.createTicket(email, sujet, description);
            return "confirmation?faces-redirect=true";
        } catch (SQLException e) {
            erreur("Erreur base de donnees : " + e.getMessage());
            return null;
        }
    }

    public String inscrire() {
        if (!validerInscription()) {
            return null;
        }
        try {
            ticket = service.registerAndCreateTicket(email, prenom, nom, telephone, sujet, description);
            return "confirmation?faces-redirect=true";
        } catch (SQLException e) {
            erreur("Erreur base de donnees : " + e.getMessage());
            return null;
        }
    }

    public void initialiserListe() {
        try {
            tickets = service.findAllTickets();
        } catch (SQLException e) {
            erreur("Erreur base de donnees : " + e.getMessage());
            tickets = new ArrayList<>();
        }
    }

    public String chargerListe() {
        initialiserListe();
        return "list?faces-redirect=true";
    }

    public String recommencer() {
        email = null;
        sujet = null;
        description = null;
        prenom = null;
        nom = null;
        telephone = null;
        ticket = null;
        return "index?faces-redirect=true";
    }

    private boolean validerDemande() {
        boolean ok = true;
        if (estVide(email)) {
            message("form:email", "L'adresse e-mail est obligatoire.");
            ok = false;
        } else if (!email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            message("form:email", "L'adresse e-mail n'est pas valide.");
            ok = false;
        }
        if (estVide(sujet)) {
            message("form:sujet", "Le sujet est obligatoire.");
            ok = false;
        }
        if (estVide(description)) {
            message("form:description", "La description est obligatoire.");
            ok = false;
        }
        return ok;
    }

    private boolean validerInscription() {
        boolean ok = true;
        if (estVide(prenom) || !prenom.trim().matches("^[\\p{L}][\\p{L} '\\-]{1,99}$")) {
            message("form:prenom", "Le prenom doit etre alphabetique et obligatoire.");
            ok = false;
        }
        if (estVide(nom) || !nom.trim().matches("^[\\p{L}][\\p{L} '\\-]{1,99}$")) {
            message("form:nom", "Le nom doit etre alphabetique et obligatoire.");
            ok = false;
        }
        if (estVide(telephone) || !telephone.trim().matches("^[0-9+().\\- ]{6,30}$")) {
            message("form:telephone", "Le telephone doit etre numerique (6 a 30 caracteres).");
            ok = false;
        }
        return ok;
    }

    private static void message(String clientId, String texte) {
        FacesContext.getCurrentInstance().addMessage(clientId,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, texte, null));
    }

    private static void erreur(String texte) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, texte, null));
    }

    private static boolean estVide(String value) {
        return value == null || value.isBlank();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }
}
