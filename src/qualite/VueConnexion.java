package qualite;

import javax.swing.*;
import java.awt.*;

public class VueConnexion extends JPanel {

    private GestionGroupesApp app; 
    private JTextField emailField;
    private JPasswordField passField;

    public VueConnexion(GestionGroupesApp app) {
        this.app = app;
        setLayout(new GridBagLayout());
        setBackground(new Color(240, 240, 240));

        initComposants();
    }

    private void initComposants() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel title = new JLabel("Connexion Responsable");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        add(title, gbc);

        gbc.gridy++;
        emailField = new JTextField(20);
        emailField.setBorder(BorderFactory.createTitledBorder("Email"));
        emailField.setText("admin@byflash.fr"); 
        add(emailField, gbc);

        gbc.gridy++;
        passField = new JPasswordField(20);
        passField.setBorder(BorderFactory.createTitledBorder("Mot de passe"));
        passField.setText("admin");
        add(passField, gbc);
        
        gbc.gridy++;
        JButton btnLogin = new JButton("Se connecter");
        btnLogin.setBackground(new Color(70, 130, 180));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setPreferredSize(new Dimension(200, 35));
        
        btnLogin.addActionListener(e -> traiterConnexion());
        add(btnLogin, gbc);
    }

    private void traiterConnexion() {
        boolean success = app.getApi().login(emailField.getText(), new String(passField.getPassword()));
        
        if (success) {
            app.montrerDashboard();
        } else {
            JOptionPane.showMessageDialog(this, "Identifiants incorrects", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
