package algorithme;

import java.util.*;
import classe.Etudiant;
import classe.Groupe;

public class CovoitGloutonRoundRobin implements StrategieRegroupement {

    @Override
    public String getNomStrategie() {
        return "Covoiturage - Glouton RoundRobin";
    }

    @Override
    public List<Groupe> formerGroupes(List<Etudiant> etudiants, List<Groupe> groupes) {
        List<List<Etudiant>> blocs = CovoitUtils.construireBlocs(etudiants);

        blocs.sort((a, b) -> Integer.compare(b.size(), a.size()));

        int idx = 0;

        for (List<Etudiant> bloc : blocs) {
            boolean place = false;

            for (int k = 0; k < groupes.size(); k++) {
                Groupe g = groupes.get((idx + k) % groupes.size());
                if (g.taille() + bloc.size() <= g.getTailleMax()) {
                    for (Etudiant e : bloc) {
                        if (!g.ajouter(e)) {
                            throw new IllegalArgumentException("Erreur ajout étudiant (RoundRobin).");
                        }
                    }
                    idx++;
                    place = true;
                    break;
                }
            }

            if (!place) {
                throw new IllegalArgumentException("Impossible de placer un covoiturage (RoundRobin).");
            }
        }

        return groupes;
    }
}
