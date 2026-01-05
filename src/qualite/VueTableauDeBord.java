package qualite;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import algorithme.*;
import classe.*;

public class VueTableauDeBord extends JPanel {

    private GestionGroupesApp app;
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JTextArea resultArea;
    private JSpinner spinNbGroupes;
    private JComboBox<StrategieRegroupement> comboStrategie;

    private List<Etudiant> cacheEtudiantsPourAlgo = new ArrayList<>();

    public VueTableauDeBord(GestionGroupesApp app) {
        this.app = app;
        setLayout(new BorderLayout());

        initToolbar();
        initMainContent();
        initFormulaireBas();
    }

    // 1. BARRE D'OUTILS (HAUT)
    private void initToolbar() {
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        
        JButton btnRefresh = new JButton("Actualiser la liste (API)");
        btnRefresh.setIcon(UIManager.getIcon("FileView.floppyDriveIcon")); 
        btnRefresh.addActionListener(e -> rafraichirDonnees());
        
        JButton btnLogout = new JButton("Déconnexion");
        btnLogout.addActionListener(e -> app.montrerLogin());
        
        toolbar.add(btnRefresh);
        toolbar.add(Box.createHorizontalGlue());
        toolbar.add(btnLogout);
        
        add(toolbar, BorderLayout.NORTH);
    }

    // 2. CONTENU CENTRAL (SPLIT GAUCHE / DROITE)
    private void initMainContent() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.5); 

        String[] columns = {"ID", "Nom", "Prénom", "Email", "Rôle"};
        tableModel = new DefaultTableModel(columns, 0);
        userTable = new JTable(tableModel);
        splitPane.setLeftComponent(new JScrollPane(userTable));
        splitPane.setRightComponent(creerPanneauAlgo());    
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel creerPanneauAlgo() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Générateur de Groupes"));
        JPanel configPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
       
        gbc.gridx = 0; gbc.gridy = 0;
        configPanel.add(new JLabel("Stratégie :"), gbc);
        
        gbc.gridx = 1;
        comboStrategie = new JComboBox<>();
        comboStrategie.addItem(new premier());        
        comboStrategie.addItem(new AlgoForceBrute()); 
        comboStrategie.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof StrategieRegroupement) {
                    setText(((StrategieRegroupement) value).getNomStrategie());
                }
                return this;
            }
        });
        configPanel.add(comboStrategie, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        configPanel.add(new JLabel("Nb Groupes :"), gbc);
        
        gbc.gridx = 1;
        spinNbGroupes = new JSpinner(new SpinnerNumberModel(2, 1, 50, 1));
        configPanel.add(spinNbGroupes, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton btnGenerer = new JButton("Lancer la répartition");
        btnGenerer.setBackground(new Color(46, 204, 113));
        btnGenerer.setForeground(Color.WHITE);
        btnGenerer.setFont(new Font("Arial", Font.BOLD, 12));
        btnGenerer.addActionListener(e -> lancerGeneration());
        configPanel.add(btnGenerer, gbc);

        panel.add(configPanel, BorderLayout.NORTH);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 11)); 
        panel.add(new JScrollPane(resultArea), BorderLayout.CENTER);

        return panel;
    }

    // 3. FORMULAIRE D'AJOUT (BAS) - Avec critères détaillés
    private void initFormulaireBas() {
        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Ajout Étudiant & Critères (Pour Algo)"));
        formPanel.setPreferredSize(new Dimension(0, 80));

        JTextField txtNom = new JTextField(8); txtNom.setToolTipText("Nom");
        JTextField txtPrenom = new JTextField(8); txtPrenom.setToolTipText("Prénom");
        JTextField txtEmail = new JTextField(12); txtEmail.setToolTipText("Email (sert d'ID)");

        JComboBox<String> cbGenre = new JComboBox<>(new String[]{"M", "F", "NB"});
        JCheckBox chkAnglo = new JCheckBox("Anglophone");
        JCheckBox chkAlternance = new JCheckBox("Alternance");
        JComboBox<String> cbOption = new JComboBox<>(new String[]{"Maths", "Marketing", "Gestion", "Droit"});

        JButton btnAdd = new JButton("Ajouter & Placer");
        btnAdd.setBackground(new Color(230, 126, 34));
        btnAdd.setForeground(Color.WHITE);

        btnAdd.addActionListener(e -> {
            String msg = app.getApi().createUser(
                txtNom.getText(), txtPrenom.getText(), txtEmail.getText(), "1234", "ETUDIANT"
            );

            if (msg.contains("succès") || msg.contains("installée")) {
                // Création de l'objet COMPLET pour le cache local de l'algorithme
                double moyenneSimu = Math.round((10 + Math.random() * 8) * 10.0) / 10.0; 
                
                Etudiant nouveau = new Etudiant(
                    txtEmail.getText(), // ID temporaire
                    txtNom.getText(),
                    txtPrenom.getText(),
                    moyenneSimu,
                    (String) cbGenre.getSelectedItem(),
                    chkAlternance.isSelected(),
                    chkAnglo.isSelected(),
                    (String) cbOption.getSelectedItem()
                );
                cacheEtudiantsPourAlgo.add(nouveau);
                
                JOptionPane.showMessageDialog(this, "Étudiant ajouté !\nCritères : " 
                    + cbGenre.getSelectedItem() + ", " + (chkAlternance.isSelected()?"Alt":"Standard") 
                    + ", " + (String) cbOption.getSelectedItem());
                
                
                txtNom.setText(""); txtPrenom.setText(""); txtEmail.setText("");

                rafraichirDonnees();
            } else {
                JOptionPane.showMessageDialog(this, "Erreur API : " + msg, "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        formPanel.add(new JLabel("Nom:")); formPanel.add(txtNom);
        formPanel.add(new JLabel("Prénom:")); formPanel.add(txtPrenom);
        formPanel.add(new JLabel("Email:")); formPanel.add(txtEmail);
        
        formPanel.add(new JSeparator(SwingConstants.VERTICAL));
        formPanel.add(new JLabel("Critères:"));
        formPanel.add(cbGenre);
        formPanel.add(chkAnglo);
        formPanel.add(chkAlternance);
        formPanel.add(cbOption);
        
        formPanel.add(btnAdd);

        add(formPanel, BorderLayout.SOUTH);
    }

    // 4. LOGIQUE MÉTIER & ALGORITHMIQUE

    public void rafraichirDonnees() {
        tableModel.setRowCount(0);
        List<Utilisateur> apiUsers = app.getApi().getUsers();
        for (Utilisateur u : apiUsers) {
            tableModel.addRow(new Object[]{u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getRole()});
        }
    }

    private void lancerGeneration() {
        if (cacheEtudiantsPourAlgo.isEmpty()) {
            chargerDonneesInitialesAvecSimulation();
        }

        if (cacheEtudiantsPourAlgo.isEmpty()) {
             resultArea.setText("Aucun étudiant disponible pour la répartition.");
             return;
        }

        int nbGroupes = (int) spinNbGroupes.getValue();
        List<Groupe> groupes = new ArrayList<>();
        int tailleMax = (int) Math.ceil((double) cacheEtudiantsPourAlgo.size() / nbGroupes) + 2;
        
        for (int i = 0; i < nbGroupes; i++) {
            String nomGroupe = "Groupe " + (char)('A' + i); 
            groupes.add(new Groupe(i, nomGroupe, tailleMax));
        }
        
        long nbAnglophonesTotal = cacheEtudiantsPourAlgo.stream().filter(Etudiant::isAnglophone).count();
        int nbGroupesCibles = (int) Math.ceil(nbGroupes / 2.0);
        int cibleParGroupe = (nbGroupesCibles > 0) ? (int)(nbAnglophonesTotal / nbGroupesCibles): 0;
        for (int i = 0; i < nbGroupes; i++) {
        	Groupe g = groupes.get(i);
            if (i < nbGroupesCibles) {
                g.setObjectif("Anglophone", cibleParGroupe);
            } else {
                g.setObjectif("Anglophone", 0);
            }
        }
        
        
        long nbAlternantsTotal = cacheEtudiantsPourAlgo.stream().filter(Etudiant::hasCompany).count();
        int cibleAlternant = (nbGroupes > 0) ? (int)(nbAlternantsTotal / nbGroupes) : 0;
        for(Groupe g : groupes) {
            g.setObjectif("Alternance", cibleAlternant);
        }
        
        StrategieRegroupement strategie = (StrategieRegroupement) comboStrategie.getSelectedItem();
        
        resultArea.setText("Calcul en cours avec " + strategie.getNomStrategie() + "...\n");
        resultArea.paintImmediately(resultArea.getVisibleRect());

        long debut = System.nanoTime();
        
        List<Groupe> resultat = strategie.formerGroupes(cacheEtudiantsPourAlgo, groupes);
        
        long fin = System.nanoTime();

        // 5. Affichage Détaillé
        afficherResultatsDetailles(resultat, strategie.getNomStrategie(), (fin - debut));

    }


    private void afficherResultatsDetailles(List<Groupe> groupes, String nomAlgo, long dureeNs) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RÉSULTATS DÉTAILLÉS (" + nomAlgo + ") ===\n");
        sb.append("Temps calcul: " + (dureeNs / 1000000) + " ms\n");
        sb.append("Score Global (M+N): " + String.format("%.2f", CalculateurScore.calculerScore(groupes)) + "\n\n");

        for (Groupe g : groupes) {
            sb.append(String.format("█ %s (Moy: %.2f | %d/%d étudiants | Sans Entr.: %d)\n", 
                g.getNom(), g.moyenneGroupe(), g.taille(), g.getTailleMax(), g.getNbSansEntreprise()));
            
            // En-tête du tableau par groupe
            sb.append(String.format("   %-12s %-12s | %-5s | %-4s | %-5s | %-5s | %-10s\n", 
                "Nom", "Prénom", "Moy", "Gen", "Alt.", "Angl.", "Option"));
            sb.append("   ----------------------------------------------------------------------\n");

            for (Etudiant e : g.getMembres()) {
                sb.append(String.format("   %-12s %-12s | %5.2f | %-4s | %-5s | %-5s | %-10s\n",
                    e.getNom(), 
                    e.getPrenom(), 
                    e.getMoyenne(),
                    e.getGenre(),
                    (e.hasCompany() ? "OUI" : "-"),
                    (e.isAnglophone() ? "OUI" : "-"),
                    (e.getOptions().isEmpty() ? "-" : e.getOptions().get(0))
                ));
            }
            sb.append("\n");
        }
        resultArea.setText(sb.toString());
        resultArea.setCaretPosition(0); 
    }


    private void chargerDonneesInitialesAvecSimulation() {
        List<Utilisateur> apiUsers = app.getApi().getUsers();
        boolean aTrouveEtudiant = false;
        
        for (Utilisateur u : apiUsers) {
            if ("ETUDIANT".equalsIgnoreCase(u.getRole())) {
                aTrouveEtudiant = true;
                // Simulation aléatoire
                boolean isAlt = Math.random() < 0.4; 
                boolean isAnglo = Math.random() < 0.3; 
                String genre = Math.random() < 0.5 ? "M" : "F";
                String opt = Math.random() < 0.5 ? "Maths" : "Marketing";
                double moy = 8 + Math.random() * 12;

                cacheEtudiantsPourAlgo.add(new Etudiant(
                    String.valueOf(u.getId()), u.getNom(), u.getPrenom(), moy,
                    genre, isAlt, isAnglo, opt
                ));
            }
        }
        
        if (aTrouveEtudiant) {
            resultArea.setText("INFO : Données API chargées et critères simulés pour " + cacheEtudiantsPourAlgo.size() + " étudiants.\n");
        }
    }
}