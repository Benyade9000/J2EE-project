package fr.hotline.i5;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Formulaire de demande de support (valide par Jakarta Bean Validation). */
public class SupportForm {

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "L'adresse e-mail n'est pas valide.")
    @Size(max = 255, message = "L'adresse e-mail est trop longue.")
    private String email;

    @NotBlank(message = "Le sujet est obligatoire.")
    @Size(max = 255, message = "Le sujet depasse 255 caracteres.")
    private String sujet;

    @NotBlank(message = "La description est obligatoire.")
    @Size(max = 2000, message = "La description depasse 2000 caracteres.")
    private String description;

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
