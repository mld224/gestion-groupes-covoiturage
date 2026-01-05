package classe;

import java.util.*;


public class Etudiant {
	private String id;
	private String nom;
    private String prenom;
    private String genre;
    private String typeBac;
    
    private String statut;
    private double moyenne;
    private boolean demAnglophone;
    private List<String> options; 
    private Covoiturage covoiturage;
    private boolean hasCompany;

    private final Map<String, Double> notes;

    // Constructeur
    public Etudiant(String nom, String prenom, String id, double moyenne, String genre, 
                    boolean demAnglophone, List<String> options) {
        
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID vide");
        
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.moyenne = moyenne;
        this.genre = genre;
        this.demAnglophone = demAnglophone;
        
        this.typeBac = "General";
        this.statut = "Standard";
        this.hasCompany = false;
        this.notes = new HashMap<>();
        this.options = options != null ? new ArrayList<>(options) : new ArrayList<>();
        this.covoiturage = null;
    }
    
    public Etudiant(String id, String nom, String prenom, double moyenne, 
            String genre, boolean hasCompany, boolean demAnglophone, String optionPrincipale) {
		this.notes = null;
		this.id = id;
		this.nom = nom;
		this.prenom = prenom;
		this.moyenne = moyenne;
		this.genre = genre;
		this.hasCompany = hasCompany;
		this.demAnglophone = demAnglophone;
		
		this.options = new ArrayList<>();
		if (optionPrincipale != null && !optionPrincipale.isEmpty()) {
		    this.options.add(optionPrincipale);
		}
    }

	//              GETTERS
    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() {return prenom;}
    public double getMoyenne() { return moyenne; }
    public String getGenre() { return genre; }
    public String getTypeBac() { return typeBac; }
    public String getStatut() { return statut; }
    public boolean hasCompany() { return hasCompany; }
    
    public Map<String, Double> getNotes(){ 
        return Map.copyOf(notes);
    }

    public boolean isAnglophone() {
       return demAnglophone;
    }

    public List<String> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public Covoiturage getCovoiturage() {
        return covoiturage;
    }

    //-----------------------------------------------
    //                  SETTERS
    //-----------------------------------------------

    public void setNote(String matiere, double note){
        if (matiere == null || matiere.isBlank()){
            throw new IllegalArgumentException("matiere invalide");
        }
        notes.put(matiere.trim(), note);
        recalculMoyenne();
    }
    public void setDemandeAnglophone(boolean demAnglophone){
        this.demAnglophone = demAnglophone;
    }

    public void addOption(String option){
        if (option == null || option.isBlank()){
            throw new IllegalArgumentException("Option invalide");
        }
        if (!options.contains(option.trim())){
            options.add(option.trim());
        }
    }

    public void removeOption(String option) {
        options.remove(option);
    }

    public void setCovoiturage(Covoiturage covoiturage) {
        this.covoiturage = covoiturage;
    }

    //---------------------------------------------
    //          MÉTHODES
    //---------------------------------------------

    private void recalculMoyenne(){
        if (notes.isEmpty()) return;
        double somme = 0;
        for (double valeur : notes.values()){
            somme += valeur;
        }
        this.moyenne = somme / notes.size();
    }

    public boolean estApprenti(){
        return "apprenti".equalsIgnoreCase(statut);
    }

    public boolean estRedoublant() { 
        return "redoublant".equalsIgnoreCase(statut); 
    }

    @Override
    public String toString() {
        return id + ":" + nom + " " + prenom + " - " + genre 
        		+ " (moy=" + moyenne
        		+ ")";
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Etudiant)) return false;
        Etudiant e = (Etudiant) o;
        return id.equals(e.id);
    }
    
    @Override
    public int hashCode() {
    	return Objects.hash(id);
    }

    
}
