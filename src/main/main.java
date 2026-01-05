package main;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

import classe.*;
import algorithme.*;

public class main {

    private static List<Etudiant> listeEtudiants = new ArrayList<>();

    public static void main(String[] args) {
        
        // 1. Création des étudiants (Constructeur : Nom, Prenom, ID, Moyenne, Genre, Anglophone?, Options)
        listeEtudiants.add(new Etudiant("Durand", "Alice", "E001", 12.5, "F", true, Arrays.asList("Info", "Anglais")));
        listeEtudiants.add(new Etudiant("Martin", "Bob", "E002", 15.0, "M", false, Arrays.asList("Info")));
        listeEtudiants.add(new Etudiant("Lefevre", "Chloé", "E003", 9.5, "F", true, Arrays.asList("Marketing", "Anglais")));
        listeEtudiants.add(new Etudiant("Dubois", "David", "E004", 11.0, "M", false, Arrays.asList("Info")));
        listeEtudiants.add(new Etudiant("Moreau", "Emma", "E005", 14.0, "F", false, Arrays.asList("Info")));
        listeEtudiants.add(new Etudiant("Petit", "Francois", "E006", 10.0, "M", true, Arrays.asList("Marketing")));

        // 2. Initialisation des Groupes initiaux avec contraintes spécifiques
        List<Groupe> groupesExistants = new ArrayList<>();

        Groupe groupeAnglais = new Groupe(1, "Groupe Anglophone", 1);
        groupeAnglais.ajouterContrainte(new Contrainte("C1", "ANGLOPHONE", "true"));
        groupesExistants.add(groupeAnglais);

        Groupe groupeInfo = new Groupe(2, "Groupe Info", 2);
        // Pas de contrainte stricte ici pour l'exemple, mais on pourrait en ajouter
        groupesExistants.add(groupeInfo);

        // 4. Lancement de l'algorithme
        StrategieRegroupement strategie = new premier(); // Utilisation de l'algo glouton
        
        System.out.println("--- DÉBUT DU REGROUPEMENT ---");
        System.out.println("Étudiants à placer : " + listeEtudiants.size());

        try {
            // Paramètres : étudiants, groupes existants, contraintes, tailleMin, tailleMax
            List<Groupe> resultat = strategie.formerGroupes(
                listeEtudiants, 
                groupesExistants
            );

            System.out.println("\n--- RÉSULTATS ---");
            for (Groupe g : resultat) {
                System.out.println(g.toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur lors du regroupement : " + e.getMessage());
        }
    }
}