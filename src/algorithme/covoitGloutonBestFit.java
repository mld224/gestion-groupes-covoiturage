package algorithme;

import java.util.*;
import classe.Etudiant;
import classe.Groupe;

public class CovoitGloutonBestFit implements StrategieRegroupement {

    @Override
    public String getNomStrategie() {
        return "Covoiturage - Glouton BestFit";
    }

    @Override
    public List<Groupe> formerGroupes(List<Etudiant> etudiants, List<Groupe> groupes) {
        List<List<Etudiant>> blocs = CovoitUtils.construireBlocs(etudiants);

        // 3 puis 2 puis 1
        blocs.sort((a, b) -> Integer.compare(b.size(), a.size()));

        for (List<Etudiant> bloc : blocs) {
            Groupe meilleur = null;
            int resteMin = Integer.MAX_VALUE;

            for (Groupe g : groupes) {
                int taille = g.taille();
                if (taille + bloc.size() <= g.getTailleMax()) {
                    int reste = g.getTailleMax() - (taille + bloc.size());
                    if (reste < resteMin) {
                        resteMin = reste;
                        meilleur = g;
                    }
                }
            }

            if (meilleur == null) {
                throw new IllegalArgumentException("Impossible de placer un covoiturage (BestFit).");
            }

            for (Etudiant e : bloc) {
                if (!meilleur.ajouter(e)) {
                    throw new IllegalArgumentException("Erreur ajout étudiant (BestFit).");
                }
            }
        }

        return groupes;
    }
}
