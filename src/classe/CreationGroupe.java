package classe;

import java.util.List;

import algorithme.*;

import java.util.ArrayList;

public class CreationGroupe {
	private List<Etudiant> etudiants;
    private List<Contrainte> contraintes;
    private int tailleMin;
    private int tailleMax;
    private List<Groupe> groupes;
    
    public CreationGroupe(List<Etudiant> etudiants, List<Contrainte> contraintes, int tailleMin, int tailleMax) {
        if (etudiants == null || etudiants.isEmpty()) {
            throw new IllegalArgumentException("La liste d'étudiants ne peut pas être vide.");
        }
        this.etudiants = new ArrayList<>(etudiants);
        this.contraintes = contraintes != null ? contraintes : new ArrayList<>();
        this.tailleMin = tailleMin;
        this.tailleMax = tailleMax;
        this.groupes = new ArrayList<>();
    }
    
    public List<Groupe> creergroupesG(String methode) throws Exception {
    	StrategieRegroupement strategie;
        switch (methode.toLowerCase()) {
            case "glouton":
                strategie = new premier();
                break;
            case "forcebrute":
                strategie = new AlgoForceBrute();
                break;

            // ===== AJOUT : TES 3 ALGOS COVOIT =====
            case "covoit_bestfit":
                strategie = new CovoitGloutonBestFit();
                break;
            case "covoit_roundrobin":
                strategie = new CovoitGloutonRoundRobin();
                break;
            case "covoit_forcebrute":
                strategie = new CovoitForceBrute();
                break;

            default:
                throw new IllegalArgumentException("Méthode inconnue : " + methode + ". Utilisez 'glouton', 'forcebrute', 'covoit_bestfit', 'covoit_roundrobin' ou 'covoit_forcebrute'.");
        }
        this.groupes = preparerGroupesVides();

        List<Groupe> resultat = strategie.formerGroupes(new ArrayList<>(this.etudiants), this.groupes);

        this.groupes = resultat;
        return resultat;

    }

    private List<Groupe> preparerGroupesVides() {
        List<Groupe> nouveauxGroupes = new ArrayList<>();
        int nbGroupes = (int) Math.ceil((double) etudiants.size() / tailleMax);
        
        if ((etudiants.size() / nbGroupes) < tailleMin && nbGroupes > 1) {
             System.out.println("Attention : Risque de groupes inférieurs à la taille minimale demandée.");
        }

        for (int i = 0; i < nbGroupes; i++) {
            Groupe g = new Groupe(i, "Groupe " + (i + 1), tailleMax);
            
            for (Contrainte c : this.contraintes) {
                g.ajouterContrainte(c);
            }
            
            nouveauxGroupes.add(g);
        }
        return nouveauxGroupes;
    }

    public List<Groupe> getGroupes(){
        return groupes;
    }
}
