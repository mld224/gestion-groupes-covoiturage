package algorithme;

import java.util.*;
import classe.Etudiant;
import classe.Groupe;

public class CovoitForceBrute implements StrategieRegroupement {

    private List<Groupe> meilleure = null;
    private int meilleurScore = Integer.MAX_VALUE;

    @Override
    public String getNomStrategie() {
        return "Covoiturage - ForceBrute";
    }

    @Override
    public List<Groupe> formerGroupes(List<Etudiant> etudiants, List<Groupe> groupes) {
        List<List<Etudiant>> blocs = CovoitUtils.construireBlocs(etudiants);

        // accélère un peu : gros d'abord
        blocs.sort((a, b) -> Integer.compare(b.size(), a.size()));

        backtrack(blocs, 0, groupes);

        if (meilleure == null) {
            throw new IllegalArgumentException("Aucune solution valide (ForceBrute covoiturage).");
        }
        return meilleure;
    }

    private void backtrack(List<List<Etudiant>> blocs, int i, List<Groupe> groupes) {
        if (i == blocs.size()) {
            int s = ScoreEquilibreTailles.score(groupes);
            if (s < meilleurScore) {
                meilleurScore = s;
                meilleure = copier(groupes);
            }
            return;
        }

        List<Etudiant> bloc = blocs.get(i);

        for (Groupe g : groupes) {
            if (g.taille() + bloc.size() <= g.getTailleMax()) {

                // ajouter le bloc
                for (Etudiant e : bloc) g.ajouter(e);

                backtrack(blocs, i + 1, groupes);

                // retirer le bloc (retour arrière)
                for (Etudiant e : bloc) g.retirer(e);
            }
        }
    }

    private List<Groupe> copier(List<Groupe> groupes) {
        List<Groupe> res = new ArrayList<>();
        for (Groupe g : groupes) {
            res.add(g.copier());
        }
        return res;
    }
}
