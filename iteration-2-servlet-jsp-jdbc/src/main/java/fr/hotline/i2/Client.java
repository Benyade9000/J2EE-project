package fr.hotline.i2;

public class Client {

    private long id;
    private String email;
    private String nom;
    private String prenom;
    private String telephone;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getNomComplet() {
        String value = (prenom == null ? "" : prenom.trim()) + " " + (nom == null ? "" : nom.trim());
        return value.trim();
    }
}
