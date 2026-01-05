package algorithme;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import classe.Etudiant;
import classe.Groupe;

public class AlgoForceBrute implements StrategieRegroupement{
	@Override
    public String getNomStrategie() { return "Recuit Simulé (Optimisation Avancée)"; }

    @Override
    public List<Groupe> formerGroupes(List<Etudiant> etudiants, List<Groupe> groupesVides) {
        // 1. Initialisation : On remplit les groupes aléatoirement pour commencer
        // (Ou on pourrait utiliser l'algo Glouton pour partir d'une meilleure base)
        List<Groupe> solutionActuelle = initialiserAleatoirement(etudiants, groupesVides);
        
        double temperature = 1000.0;
        double refroidissement = 0.995;
        double scoreActuel = CalculateurScore.calculerScore(solutionActuelle);
        
        List<Groupe> meilleureSolution = copierConfiguration(solutionActuelle);
        double meilleurScore = scoreActuel;

        // 2. Boucle d'optimisation (exemple: 10 000 itérations)
        for (int i = 0; i < 10000; i++) {
            // A. Créer un voisin (Swap de 2 étudiants entre 2 groupes différents)
            List<Groupe> solutionVoisine = copierConfiguration(solutionActuelle);
            swapperEtudiantsAleatoirement(solutionVoisine);
            
            double scoreVoisin = CalculateurScore.calculerScore(solutionVoisine);
            
            // B. Décision d'acceptation (Metropolis)
            double delta = scoreVoisin - scoreActuel;
            
            // Si le voisin est meilleur (delta < 0) OU si on a de la chance (selon Température)
            if (delta < 0 || Math.random() < Math.exp(-delta / temperature)) {
                solutionActuelle = solutionVoisine;
                scoreActuel = scoreVoisin;
                
                // Mise à jour du "Best Ever"
                if (scoreActuel < meilleurScore) {
                    meilleureSolution = copierConfiguration(solutionActuelle);
                    meilleurScore = scoreActuel;
                }
            }
            
            // C. Refroidissement
            temperature *= refroidissement;
            
            // Arrêt anticipé si parfait (score quasi nul)
            if (meilleurScore < 0.1) break; 
        }

        System.out.println("Fin Recuit Simulé. Meilleur Score : " + String.format("%.2f", meilleurScore));
        return meilleureSolution;
    }

    // --- Méthodes Utilitaires ---

    private void swapperEtudiantsAleatoirement(List<Groupe> groupes) {
        Random rand = new Random();
        
        // Choisir 2 groupes au hasard qui ne sont pas vides
        Groupe g1 = groupes.get(rand.nextInt(groupes.size()));
        Groupe g2 = groupes.get(rand.nextInt(groupes.size()));
        
        if (g1 == g2 || g1.taille() == 0 || g2.taille() == 0) return;

        // Choisir 1 étudiant dans chaque
        Etudiant e1 = g1.getMembres().get(rand.nextInt(g1.taille()));
        Etudiant e2 = g2.getMembres().get(rand.nextInt(g2.taille()));
        
        // Echange
        g1.retirer(e1);
        g2.retirer(e2);
        
        g1.ajouter(e2);
        g2.ajouter(e1);
    }

    private List<Groupe> initialiserAleatoirement(List<Etudiant> etudiants, List<Groupe> groupes) {
        // Copie des groupes vides
        List<Groupe> config = new ArrayList<>();
        for (Groupe g : groupes) config.add(g.copier());
        
        // Distribution
        int indexGroupe = 0;
        for (Etudiant e : etudiants) {
            config.get(indexGroupe).ajouter(e);
            indexGroupe = (indexGroupe + 1) % config.size();
        }
        return config;
    }

    private List<Groupe> copierConfiguration(List<Groupe> source) {
        List<Groupe> copie = new ArrayList<>();
        for (Groupe g : source) {
            copie.add(g.copier());
        }
        return copie;
    }
}
