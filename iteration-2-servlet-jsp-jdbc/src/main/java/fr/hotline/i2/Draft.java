package fr.hotline.i2;

import java.io.Serializable;

/** Brouillon de demande conserve en session entre le formulaire et l'inscription. */
public class Draft implements Serializable {

    private String email;
    private String sujet;
    private String description;

    public Draft() {
    }

    public Draft(String email, String sujet, String description) {
        this.email = email;
        this.sujet = sujet;
        this.description = description;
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
}
