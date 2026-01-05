package algorithme;

import classe.*;
import java.util.*;

public class TestPerformance {

    public static void lancerTests(int nombreTests, int nbEtudiants) {
        System.out.println("\n=== DÉBUT DES TESTS DE PERFORMANCE (" + nombreTests + " itérations) ===");
        
        StrategieRegroupement algoGlouton = new premier();
        // On ne teste pas la force brute ici sur des gros volumes car trop lent
        
        double sommeScores = 0;
        long sommeTemps = 0;

        for (int i = 0; i < nombreTests; i++) {
            // 1. Génération aléatoire
            List<Etudiant> promo = genererPromoAleatoire(nbEtudiants);
            List<Groupe> groupes = preparerGroupes(nbEtudiants, 30); // Groupes de 30 max

            // 2. Exécution
            long debut = System.nanoTime();
            algoGlouton.formerGroupes(promo, groupes);
            long fin = System.nanoTime();

            // 3. Mesure
            sommeScores += CalculateurScore.calculerScore(groupes);
            sommeTemps += (fin - debut);
        }

        System.out.println("Algo : " + algoGlouton.getNomStrategie());
        System.out.println("Temps moyen (ns) : " + (sommeTemps / nombreTests));
        System.out.println("Score moyen (M+N) : " + String.format("%.4f", (sommeScores / nombreTests)));
        System.out.println("===========================================\n");
    }

    private static List<Etudiant> genererPromoAleatoire(int n) {
        List<Etudiant> liste = new ArrayList<>();
        Random rand = new Random();
        for (int i = 0; i < n; i++) {
            double note = 5 + (15 * rand.nextDouble()); // Note entre 5 et 20
            boolean company = rand.nextBoolean();
            liste.add(new Etudiant("E"+i, "Nom"+i, "Prenom"+i, note, null, company, null));
        }
        return liste;
    }

    private static List<Groupe> preparerGroupes(int nbEtudiants, int tailleMax) {
        int nbGroupes = (int) Math.ceil((double)nbEtudiants / tailleMax);
        List<Groupe> groupes = new ArrayList<>();
        for (int i = 0; i < nbGroupes; i++) {
            groupes.add(new Groupe(i, "G"+i, tailleMax));
        }
        return groupes;
    }
}