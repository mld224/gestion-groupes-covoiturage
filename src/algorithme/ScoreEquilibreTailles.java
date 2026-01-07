package algorithme;

import java.util.List;
import classe.Groupe;

public class ScoreEquilibreTailles {

    public static int score(List<Groupe> groupes) {
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;

        for (Groupe g : groupes) {
            int t = g.taille();
            if (t < min) min = t;
            if (t > max) max = t;
        }
        return max - min;
    }
}
