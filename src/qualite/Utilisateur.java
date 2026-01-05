package qualite;

import com.google.gson.annotations.SerializedName;

public class Utilisateur {
    @SerializedName("idUtilisateur")
    private int id;

    @SerializedName("nomUtilisateur")
    private String nom;

    @SerializedName("prenomUtilisateur")
    private String prenom;

    @SerializedName("emailUtilisateur")
    private String email;

    @SerializedName("roleUtilisateur")
    private String role;

    // Constructeur vide pour GSON
    public Utilisateur() {}

    // Constructeur 
    public Utilisateur(String nom, String prenom, String email, String role) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.role = role;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s %s (%s)", role, nom, prenom, email);
    }

	
    
    // Getters -- Setters
    
    public int getId() {
    	return id;
    }
    
    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }
    
    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(String role) {
        this.role = role;
    }
    
    
}