package net.elhassani.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** L'identifiant est celui de l'utilisateur dans Keycloak (claim "sub"). */
@Entity
public class Client {

    @Id
    private String id;
    private String nom;
    private String email;
    private String ville;

    protected Client() { }

    public Client(String id, String nom, String email, String ville) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.ville = ville;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getVille() { return ville; }
}
