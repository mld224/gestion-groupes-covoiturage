package qualite;

import javax.swing.*;
import java.awt.*;

public class GestionGroupesApp extends JFrame {

    private ApiClient api;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    // Références vers les vues
    private VueConnexion vueConnexion;
    private VueTableauDeBord vueDashboard;

    public GestionGroupesApp() {
        api = new ApiClient();
  
        setTitle("Application Gestion de Groupes - Projet S3");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);


        vueConnexion = new VueConnexion(this);
        vueDashboard = new VueTableauDeBord(this);


        mainPanel.add("LOGIN", vueConnexion);
        mainPanel.add("DASHBOARD", vueDashboard);

        add(mainPanel);
    }

    public ApiClient getApi() {
        return api;
    }


    public void montrerDashboard() {
        vueDashboard.rafraichirDonnees(); 
        cardLayout.show(mainPanel, "DASHBOARD");
    }

    public void montrerLogin() {
        cardLayout.show(mainPanel, "LOGIN");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        
        SwingUtilities.invokeLater(() -> new GestionGroupesApp().setVisible(true));
    }
}