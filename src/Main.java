/**
 * Point d'entrée principal de l'application Jeu de la Vie.
 * Lance l'interface graphique avec gestion du thème FlatLaf.
 * 
 * @author MOALI & TALAMALEK & SAAOUI & HAMISSI
 * @version 1.0
 */
import vue.VueGrande;
import javax.swing.SwingUtilities;

public class Main {
    
    /**
     * Méthode principale - point d'entrée du programme.
     * Tente de charger le thème FlatDarkLaf (FlatLaf) pour une apparence moderne,
     * sinon utilise le thème par défaut. Lance ensuite l'interface graphique
     * dans l'Event Dispatch Thread (SwingUtilities.invokeLater).
     * 
     * @param args Arguments de ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        System.out.println("Lancement de l'interface graphique en cours...");
        SwingUtilities.invokeLater(() -> {
            try {
                Class.forName("com.formdev.flatlaf.FlatDarkLaf");
                com.formdev.flatlaf.FlatDarkLaf.setup();
                System.out.println("Thème FlatLaf chargé");
            } catch (ClassNotFoundException e) {
                System.out.println("FlatLaf non trouvé, thème par défaut");
            }
            new VueGrande().setVisible(true);
        });
    }
}