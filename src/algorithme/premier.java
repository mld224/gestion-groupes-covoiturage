package algorithme;

import classe.*;

import java.util.*;

public class premier implements StrategieRegroupement {
    @Override
    public String getNomStrategie() { return "Glouton Optimisation Score (M+N)"; }

    @Override
    public List<Groupe> formerGroupes(List<Etudiant> etudiants, List<Groupe> groupes) {
        List<Etudiant> aPlacer = new ArrayList<>(etudiants);
        
        // Tri : On place les profils "difficiles" (bonnes notes ou sans entreprise) en premier
        aPlacer.sort((e1, e2) -> Double.compare(e2.getMoyenne(), e1.getMoyenne()));

        for (Etudiant e : aPlacer) {
            Groupe meilleurGroupe = null;
            double meilleurScore = Double.MAX_VALUE;

            for (Groupe g : groupes) {
                // Vérification Contrainte basique (Taille)
                if (g.taille() < g.getTailleMax()) {
                    
                    // Simulation
                    g.ajouter(e);
                    double scoreActuel = CalculateurScore.calculerScore(groupes);
                    g.retirer(e); // Backtrack local

                    // Minimisation du score
                    if (scoreActuel < meilleurScore) {
                        meilleurScore = scoreActuel;
                        meilleurGroupe = g;
                    }
                }
            }

            if (meilleurGroupe != null) {
                meilleurGroupe.ajouter(e);
            } else {
                System.err.println("Impossible de placer l'étudiant " + e.getId() + " (Groupes pleins)");
            }
        }
        return groupes;
    }
}