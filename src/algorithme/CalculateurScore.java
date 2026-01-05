package algorithme;

import classe.Groupe;
import java.util.List;
import java.util.DoubleSummaryStatistics;

public class CalculateurScore {
    
    public static double calculerScore(List<Groupe> groupes) {
        // 1. Critère M : Écart de Moyenne (Équilibre académique) [cite: 83]
        DoubleSummaryStatistics statsMoyenne = groupes.stream()
            .filter(g -> g.taille() > 0)
            .mapToDouble(Groupe::moyenneGroupe)
            .summaryStatistics();
        double M = (statsMoyenne.getCount() > 0) ? (statsMoyenne.getMax() - statsMoyenne.getMin()) : 0.0;
        
        // 2. Critère N : Max étudiants sans entreprise (Équilibre social) [cite: 83]
        int N = groupes.stream()
            .mapToInt(Groupe::getNbSansEntreprise)
            .max().orElse(0);

        // 3. Critère P : Pénalités de respect des objectifs (Anglophone, Genre, etc.) [cite: 52]
        double P = 0;
        for (Groupe g : groupes) {
            // Pénalité Anglophone
            if (g.getObjectif("Anglophone") != null) {
                int cible = g.getObjectif("Anglophone");
                int reel = g.compterSelonCritere("Anglophone");
                // On punit lourdement l'écart (poids x5)
                P += Math.abs(cible - reel) * 5.0; 
            }
            
            
        }

        return M + N + P;
    }
}