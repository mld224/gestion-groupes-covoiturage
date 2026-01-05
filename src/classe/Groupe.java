package classe;

import java.util.*;

public class Groupe {
    private int id;
    private String nom;
    private List<Etudiant> membres = new ArrayList<>();
    private int tailleMax;
    private List<Contrainte> contraintes = new ArrayList<>();

    private Map<String, Integer> objectifs = new HashMap<>();
    
    public Groupe(int id, String nom, int tailleMax) {
        this.id = id;
        this.nom = nom;
        this.tailleMax = tailleMax;
        this.membres = new ArrayList<>();
    }
    
    private Groupe(int id, String nom, int tailleMax, List<Etudiant> membres) {
    	this.id = id;
    	this.nom = nom;
    	this.tailleMax = tailleMax;
    	this.membres = new ArrayList<>(membres);
    }


    public int getId() { return id; }
    
    public String getNom() { return nom; }

    public boolean ajouter(Etudiant e) {
        if (membres.size() >= tailleMax){
            return false;
        }
        return membres.add(e);
    }
    
    public boolean retirer(Etudiant e) {
        return membres.remove(e);
    }

    public List<Etudiant> getMembres(){
        return membres;
    }
    
    public int taille() { 
        return membres.size(); 
    }

    public int getTailleMax(){
        return tailleMax;
    }
    
    public void setObjectif(String critere, int valeurCible) {
        objectifs.put(critere, valeurCible);
    }

    public Integer getObjectif(String critere) {
        return objectifs.get(critere);
    }
    
    public int compterSelonCritere(String critere) {
        int count = 0;
        for (Etudiant e : membres) {
            switch (critere) {
                case "Anglophone":
                    if (e.isAnglophone()) count++;
                    break;
                case "Alternance":
                    if (e.hasCompany()) count++;
                    break;
                case "Genre":
                    if ("F".equals(e.getGenre())) count++; // Ex: cible femmes
                    break;
            }
        }
        return count;
    }
    
    public double moyenneGroupe() {
        if (membres.isEmpty()) return 0.0;
        return membres.stream().mapToDouble(Etudiant::getMoyenne).average().orElse(0.0);
    }

    public boolean isAnglophone() {
        for (Contrainte c : contraintes) {
            if ("ANGLOPHONE".equalsIgnoreCase(c.getTypeContrainte()) && 
                "true".equalsIgnoreCase(c.getValeurContrainte())) {
                return true;
            }
        }
        if (!membres.isEmpty()) {
            return membres.get(0).isAnglophone();
        }
        return false;
    }

    public int getNbSansEntreprise() {
        return (int) membres.stream().filter(e -> !e.hasCompany()).count();
    }
    
    public Groupe copier() {
        Groupe g = new Groupe(this.id, this.nom, this.tailleMax);
        g.membres.addAll(this.membres);
        g.objectifs.putAll(this.objectifs); 
        return g;
    }
    
    @Override
    public String toString() {
        return String.format("%s (Moy: %.2f, SansEnt: %d)", nom, moyenneGroupe(), getNbSansEntreprise());
    }


    public void ajouterContrainte(Contrainte contrainte) {
        if (contraintes == null){
            contraintes = new ArrayList<>();
        }
        contraintes.add(contrainte);
    }
}