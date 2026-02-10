package main;

import algorithme.*;
import classe.Covoiturage;
import classe.Etudiant;
import classe.Groupe;
import java.util.ArrayList;
import java.util.List;

public class main {

    public static void main(String[] args) {

        // ===============================
        //        ETUDIANTS
        // ===============================
        List<Etudiant> etudiants = new ArrayList<>();

        etudiants.add(new Etudiant("1", "Ali", "A", 12.5, "M", false, false, ""));
        etudiants.add(new Etudiant("2", "Sara", "S", 14.0, "F", false, false, ""));
        etudiants.add(new Etudiant("3", "Omar", "O", 10.0, "M", false, false, ""));
        etudiants.add(new Etudiant("4", "Lina", "L", 13.0, "F", false, false, ""));
        etudiants.add(new Etudiant("5", "Yassine", "Y", 11.0, "M", false, false, ""));
        etudiants.add(new Etudiant("6", "Nour", "N", 15.0, "F", false, false, ""));
        etudiants.add(new Etudiant("7", "Amine", "Am", 9.5, "M", false, false, ""));
        etudiants.add(new Etudiant("8", "Ines", "I", 16.0, "F", false, false, ""));
        etudiants.add(new Etudiant("9", "Karim", "K", 12.0, "M", false, false, ""));
        etudiants.add(new Etudiant("10", "Maya", "Ma", 13.5, "F", false, false, ""));
        etudiants.add(new Etudiant("11", "Rayan", "R", 10.5, "M", false, false, ""));
        etudiants.add(new Etudiant("12", "Salma", "Sa", 14.5, "F", false, false, ""));

        // ===============================
        //        COVOITURAGES
        // ===============================
        Covoiturage c1 = new Covoiturage("COV1");
        lier(c1, etudiants.get(0));
        lier(c1, etudiants.get(1));

        Covoiturage c2 = new Covoiturage("COV2");
        lier(c2, etudiants.get(2));
        lier(c2, etudiants.get(3));
        lier(c2, etudiants.get(4));

        Covoiturage c3 = new Covoiturage("COV3");
        lier(c3, etudiants.get(5));
        lier(c3, etudiants.get(6));
        lier(c3, etudiants.get(7));

        Covoiturage c4 = new Covoiturage("COV4");
        lier(c4, etudiants.get(8));
        lier(c4, etudiants.get(9));

        // 11 et 12 restent solos

        int nbGroupes = 4;
        int tailleMax = 3;

        // ===============================
        //        TEST DES ALGOS
        // ===============================
        tester(new CovoitGloutonBestFit(), etudiants, nbGroupes, tailleMax);
        tester(new CovoitGloutonRoundRobin(), etudiants, nbGroupes, tailleMax);
        tester(new CovoitForceBrute(), etudiants, nbGroupes, tailleMax);
    }

    // ===============================
    //        TESTEUR
    // ===============================
    private static void tester(StrategieRegroupement algo,
                               List<Etudiant> etudiants,
                               int nbGroupes,
                               int tailleMax) {

        List<Groupe> groupes = new ArrayList<>();
        for (int i = 0; i < nbGroupes; i++) {
            groupes.add(new Groupe(i, "G" + i, tailleMax));
        }

        System.out.println("\n==============================");
        System.out.println(algo.getNomStrategie());
        System.out.println("==============================");

        // IMPORTANT : force brute retourne une nouvelle liste
        groupes = algo.formerGroupes(etudiants, groupes);

        for (Groupe g : groupes) {
            System.out.println("Groupe " + g.getId() + " : " + g.getMembres());
        }
    }

    // ===============================
    //        UTIL
    // ===============================
    private static void lier(Covoiturage c, Etudiant e) {
        c.ajouterParticipant(e);
        e.setCovoiturage(c);
    }
}
