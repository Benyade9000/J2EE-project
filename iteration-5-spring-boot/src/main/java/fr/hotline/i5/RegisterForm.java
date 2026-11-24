package fr.hotline.i5;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Formulaire d'inscription d'un nouveau client. */
public class RegisterForm {

    @NotBlank(message = "Le prenom est obligatoire.")
    @Size(max = 100, message = "Le prenom depasse 100 caracteres.")
    @Pattern(regexp = "^[\\p{L}][\\p{L} '\\-]{1,99}$", message = "Le prenom doit etre alphabetique.")
    private String prenom;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 100, message = "Le nom depasse 100 caracteres.")
    @Pattern(regexp = "^[\\p{L}][\\p{L} '\\-]{1,99}$", message = "Le nom doit etre alphabetique.")
    private String nom;

    @NotBlank(message = "Le telephone est obligatoire.")
    @Pattern(regexp = "^[0-9+().\\- ]{6,30}$",
            message = "Le telephone doit contenir uniquement des chiffres, espaces, +, -, ( ou ).")
    private String telephone;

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
}
