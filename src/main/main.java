package main;

import algorithme.*;
import classe.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class main {

    private static List<Etudiant> listeEtudiants = new ArrayList<>();

    public static void main(String[] args) {

        listeEtudiants.add(new Etudiant("Durand", "Alice", "E001", 12.5, "F", true, Arrays.asList("Info", "Anglais")));
        listeEtudiants.add(new Etudiant("Martin", "Bob", "E002", 15.0, "M", false, Arrays.asList("Info")));
        listeEtudiants.add(new Etudiant("Lefevre", "Chloé", "E003", 9.5, "F", true, Arrays.asList("Marketing", "Anglais")));
        listeEtudiants.add(new Etudiant("Dubois", "David", "E004", 11.0, "M", false, Arrays.asList("Info")));
        listeEtudiants.add(new Etudiant("Moreau", "Emma", "E005", 14.0, "F", false, Arrays.asList("Info")));
        listeEtudiants.add(new Etudiant("Petit", "Francois", "E006", 10.0, "M", true, Arrays.asList("Marketing")));

        List<Groupe> groupesExistants = new ArrayList<>();

        Groupe groupeAnglais = new Groupe(1, "Groupe Anglophone", 3);
        groupeAnglais.ajouterContrainte(new Contrainte("C1", "ANGLOPHONE", "true"));
        groupesExistants.add(groupeAnglais);

        Groupe groupeInfo = new Groupe(2, "Groupe Info", 3);
        groupesExistants.add(groupeInfo);

        StrategieRegroupement strategie = new premier();

        System.out.println("--- DÉBUT DU REGROUPEMENT (GL0UTON CLASSIQUE) ---");

        try {
            List<Groupe> resultat = strategie.formerGroupes(
                    listeEtudiants,
                    groupesExistants
            );

            for (Groupe g : resultat) {
                System.out.println(g);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        Covoiturage cov1 = new Covoiturage("COV1");
        cov1.ajouterParticipant(listeEtudiants.get(0));
        cov1.ajouterParticipant(listeEtudiants.get(1));

        Covoiturage cov2 = new Covoiturage("COV2");
        cov2.ajouterParticipant(listeEtudiants.get(2));
        cov2.ajouterParticipant(listeEtudiants.get(3));
        cov2.ajouterParticipant(listeEtudiants.get(4));

        listeEtudiants.get(0).setCovoiturage(cov1);
        listeEtudiants.get(1).setCovoiturage(cov1);

        listeEtudiants.get(2).setCovoiturage(cov2);
        listeEtudiants.get(3).setCovoiturage(cov2);
        listeEtudiants.get(4).setCovoiturage(cov2);

        testerStrategie("covoit_bestfit");
        testerStrategie("covoit_roundrobin");
        testerStrategie("covoit_forcebrute");
    }

    private static void testerStrategie(String methode) {
        System.out.println("\n--- Méthode : " + methode + " ---");

        try {
            CreationGroupe cg = new CreationGroupe(
                    listeEtudiants,
                    new ArrayList<>(),
                    1,
                    3
            );

            List<Groupe> groupes = cg.creergroupesG(methode);

            for (Groupe g : groupes) {
                System.out.println(g);
            }

        } catch (Exception e) {
            System.err.println("Erreur (" + methode + ") : " + e.getMessage());
        }
    }
}
