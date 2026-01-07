package algorithme;

import classe.Covoiturage;
import classe.Etudiant;
import java.util.*;

public class CovoitUtils {

    // Transforme la liste d'étudiants en blocs (covoiturages) : List<List<Etudiant>>
    public static List<List<Etudiant>> construireBlocs(List<Etudiant> etudiants) {
        if (etudiants == null || etudiants.isEmpty()) {
            throw new IllegalArgumentException("Liste d'étudiants vide.");
        }

        Map<String, List<Etudiant>> blocs = new LinkedHashMap<>();
        Set<String> dejaPris = new HashSet<>();

        for (Etudiant e : etudiants) {
            Covoiturage c = e.getCovoiturage();

            // étudiant sans covoit => bloc solo
            if (c == null) {
                blocs.put("SOLO_" + e.getId(), Arrays.asList(e));
                continue;
            }

            String idC = c.getIdCovoiturage();
            if (dejaPris.contains(idC)) continue;

            List<Etudiant> participants = new ArrayList<>(c.getParticipants());

            if (participants.size() < 1) {
                throw new IllegalArgumentException("Covoiturage " + idC + " vide (interdit).");
            }
            if (participants.size() > 3) {
                throw new IllegalArgumentException("Covoiturage " + idC + " > 3 étudiants (interdit).");
            }

            blocs.put(idC, participants);
            dejaPris.add(idC);
        }

        return new ArrayList<>(blocs.values());
    }
}
