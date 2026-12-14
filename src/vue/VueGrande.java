/**
 * Interface graphique principale de l'application Jeu de la Vie.
 * Implémente une fenêtre Swing avec une grille interactive,
 * des contrôles de simulation, un sélecteur de patterns,
 * et un affichage des statistiques.
 * 
 * @author MOALI & TALAMALEK & SAAOUI & HAMISSI
 */
package vue;

import controleur.ControleurGUI;
import modele.Hashlife;
import modele.Naif;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class VueGrande extends JFrame {

    private ControleurGUI controleur;
    private Hashlife modelePourAffichage;
    private Naif naifPourAffichage;

    private GrillePanel grillePanel;
    private boolean modeEdition = false;

    private JLabel lblInfos;
    private JLabel lblDescription;
    private JComboBox<String> patternCombo;
    private JSlider vitesseSlider;
    private JLabel lblVitesse;
    private JToggleButton algoToggle;

    private static final int FENETRE_LARGEUR = 1200;
    private static final int FENETRE_HAUTEUR = 1024;
    private static final int GRILLE_TAILLE   = 128;
    private static final int CELL_SIZE       = 7;

    private static final Color BG_DARK    = new Color(18, 18, 22);
    private static final Color BG_PANEL   = new Color(30, 30, 38);
    private static final Color BG_CARD    = new Color(42, 42, 52);
    private static final Color ACCENT     = new Color(99, 179, 237);
    private static final Color ACCENT2    = new Color(104, 211, 145);
    private static final Color TXT_MAIN   = new Color(220, 220, 230);
    private static final Color TXT_MUTED  = new Color(130, 130, 150);
    private static final Color BORDER_CLR = new Color(55, 55, 70);

    private static final java.util.Map<String, String> DESCRIPTIONS = new java.util.LinkedHashMap<>();
    static {
        DESCRIPTIONS.put("Clignotant", "Oscillateur période 2 — 3 cellules en ligne");
        DESCRIPTIONS.put("Bloc",       "Structure stable — 4 cellules immobiles");
        DESCRIPTIONS.put("Planeur",    "Vaisseau — se déplace en diagonale");
        DESCRIPTIONS.put("Beacon",     "Oscillateur période 2 — 2 blocs qui clignotent");
        DESCRIPTIONS.put("Ligne",      "Ligne de 20 cellules — oscille comme un clignotant");
        DESCRIPTIONS.put("Aléatoire",  "Grille 128x128 générée aléatoirement");
    }

    /**
     * Constructeur par défaut.
     * Initialise l'interface utilisateur et crée le contrôleur associé.
     */
    public VueGrande() {
        initUI();
        this.controleur = new ControleurGUI(this);
    }

    /**
     * Définit le contrôleur associé à cette vue.
     * 
     * @param controleur Instance du contrôleur
     */
    public void setControleur(ControleurGUI controleur) {
        this.controleur = controleur;
    }

    /**
     * Retourne le nom du pattern actuellement sélectionné.
     * 
     * @return Nom du pattern sélectionné
     */
    public String getCurrentPattern() {
        return (String) patternCombo.getSelectedItem();
    }

    /**
     * Initialise tous les composants de l'interface graphique.
     */
    private void initUI() {
        setTitle("Jeu de la Vie ");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_DARK);

        setSize(FENETRE_LARGEUR, FENETRE_HAUTEUR);
        setMinimumSize(new Dimension(FENETRE_LARGEUR, FENETRE_HAUTEUR));
        setMaximumSize(new Dimension(FENETRE_LARGEUR, FENETRE_HAUTEUR));
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(BG_DARK);

        grillePanel = new GrillePanel();
        grillePanel.setPreferredSize(new Dimension(GRILLE_TAILLE * CELL_SIZE, GRILLE_TAILLE * CELL_SIZE));
        grillePanel.setBackground(BG_DARK);
        grillePanel.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1));

        JScrollPane scroll = new JScrollPane(grillePanel);
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        statusBar.setBackground(BG_PANEL);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));
        lblInfos = new JLabel("Génération: 0 | Population: 0 | Grille: 128x128 | Hashlife | Cache: 0 nœuds");
        lblInfos.setForeground(TXT_MUTED);
        lblInfos.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statusBar.add(lblInfos);

        leftPanel.add(scroll, BorderLayout.CENTER);
        leftPanel.add(statusBar, BorderLayout.SOUTH);

        add(leftPanel,          BorderLayout.CENTER);
        add(buildRightPanel(),  BorderLayout.EAST);

        MouseAdapter editListener = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e)  { handleClick(e); }
            @Override public void mouseDragged(MouseEvent e)  { handleClick(e); }
        };
        grillePanel.addMouseListener(editListener);
        grillePanel.addMouseMotionListener(editListener);
    }

    /**
     * Construit le panneau latéral droit contenant tous les contrôles.
     * 
     * @return Panneau JPanel configuré
     */
    private JPanel buildRightPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_PANEL);
        panel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER_CLR));
        panel.setPreferredSize(new Dimension(280, 0));

        JLabel title = makeLabel("JEU DE LA VIE", ACCENT, 15, Font.BOLD);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 4, 0));
        panel.add(centered(title));
        JLabel subtitle = makeLabel("Hashlife", TXT_MUTED, 11, Font.ITALIC);
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        panel.add(centered(subtitle));
        panel.add(separator());

        panel.add(sectionLabel("PATTERN"));
        panel.add(Box.createRigidArea(new Dimension(0, 6)));

        patternCombo = new JComboBox<>(new String[]{
            "Clignotant", "Bloc", "Planeur", "Beacon", "Ligne", "Aléatoire"
        });
        styleCombo(patternCombo);
        patternCombo.addActionListener(e -> {
            String sel = (String) patternCombo.getSelectedItem();
            if (controleur != null) controleur.chargerPattern(sel, GRILLE_TAILLE);
            lblDescription.setText(DESCRIPTIONS.getOrDefault(sel, ""));
        });
        panel.add(centered(patternCombo));
        panel.add(Box.createRigidArea(new Dimension(0, 6)));

        lblDescription = makeLabel(DESCRIPTIONS.get("Clignotant"), TXT_MUTED, 11, Font.ITALIC);
        lblDescription.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblDescription.setMaximumSize(new Dimension(250, 40));
        panel.add(centered(lblDescription));
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(separator());

        panel.add(sectionLabel("SIMULATION"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        panel.add(btn("▶ Démarrer", ACCENT2, BG_DARK, e -> {
            if (controleur != null) controleur.demarrer(vitesseSlider.getValue());
        }));
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(btn("⏸ Pause", TXT_MAIN, BG_CARD, e -> {
            if (controleur != null) controleur.arreter();
        }));
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(btn("⏭ Étape", TXT_MAIN, BG_CARD, e -> {
            if (controleur != null) controleur.step();
        }));
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(btn("🚀 +100 générations", ACCENT, BG_DARK, e -> {
            if (controleur != null) controleur.sauterGenerations(100);
        }));
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(separator());

        panel.add(sectionLabel("ALGORITHME"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        algoToggle = new JToggleButton("⚡ Hashlife", true);
        algoToggle.setMaximumSize(new Dimension(250, 38));
        algoToggle.setBackground(ACCENT);
        algoToggle.setForeground(BG_DARK);
        algoToggle.setFocusPainted(false);
        algoToggle.setBorder(BorderFactory.createLineBorder(BORDER_CLR));
        algoToggle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        algoToggle.setAlignmentX(Component.CENTER_ALIGNMENT);
        algoToggle.addActionListener(e -> {
            boolean isHashlife = algoToggle.isSelected();
            algoToggle.setText(isHashlife ? "⚡ Hashlife" : "🐌 Naïf");
            algoToggle.setBackground(isHashlife ? ACCENT : ACCENT2);
            if (controleur != null) controleur.setUseHashlife(isHashlife);
        });
        panel.add(centered(algoToggle));
        JLabel algoDesc = makeLabel("Hashlife: ultra-rapide (cache)", TXT_MUTED, 10, Font.PLAIN);
        algoDesc.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        panel.add(centered(algoDesc));
        panel.add(separator());

        panel.add(sectionLabel("VITESSE"));
        panel.add(Box.createRigidArea(new Dimension(0, 6)));

        vitesseSlider = new JSlider(10, 500, 150);
        vitesseSlider.setMaximumSize(new Dimension(250, 30));
        vitesseSlider.setBackground(BG_PANEL);
        vitesseSlider.setForeground(ACCENT);
        vitesseSlider.setInverted(true);
        vitesseSlider.addChangeListener(e -> {
            if (controleur != null) controleur.changerVitesse(vitesseSlider.getValue());
            lblVitesse.setText(vitesseSlider.getValue() + " ms / génération");
        });
        panel.add(centered(vitesseSlider));
        lblVitesse = makeLabel("150 ms / génération", TXT_MUTED, 11, Font.PLAIN);
        lblVitesse.setBorder(BorderFactory.createEmptyBorder(2, 0, 4, 0));
        panel.add(centered(lblVitesse));
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(separator());

        panel.add(sectionLabel("GRILLE"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(btn("↺ Recharger pattern", TXT_MAIN, BG_CARD, e -> {
            if (controleur != null)
                controleur.chargerPattern((String) patternCombo.getSelectedItem(), GRILLE_TAILLE);
        }));
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(btn("🗑 Effacer tout", TXT_MAIN, BG_CARD, e -> {
            if (controleur != null) controleur.effacer();
        }));
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(separator());

        panel.add(sectionLabel("ÉDITION"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        JToggleButton editToggle = new JToggleButton("✎ Mode Édition");
        editToggle.setMaximumSize(new Dimension(250, 38));
        editToggle.setBackground(BG_CARD);
        editToggle.setForeground(TXT_MAIN);
        editToggle.setFocusPainted(false);
        editToggle.setBorder(BorderFactory.createLineBorder(BORDER_CLR));
        editToggle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        editToggle.setAlignmentX(Component.CENTER_ALIGNMENT);
        editToggle.addActionListener(e -> modeEdition = editToggle.isSelected());
        panel.add(centered(editToggle));

        panel.add(Box.createVerticalGlue());
        JLabel footer = makeLabel("Grille 128x128 — Projet Hashlife", TXT_MUTED, 10, Font.PLAIN);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 0, 12, 0));
        panel.add(centered(footer));

        return panel;
    }

    /**
     * Met à jour l'affichage avec les données actuelles du modèle.
     * 
     * @param modele Modèle actif (Hashlife ou Naif)
     * @param generation Numéro de génération courant
     * @param tailleCache Taille du cache Hashlife (0 pour Naif)
     * @param useHashlife true si Hashlife est utilisé
     */
    public void actualiserAffichage(Object modele, int generation, int tailleCache, boolean useHashlife) {
        if (useHashlife) {
            this.modelePourAffichage = (Hashlife) modele;
            this.naifPourAffichage   = null;
        } else {
            this.modelePourAffichage = null;
            this.naifPourAffichage   = (Naif) modele;
        }
        grillePanel.repaint();

        String algo = useHashlife ? "Hashlife" : "Naïf";
        if (modele != null) {
            long pop = useHashlife
                ? ((Hashlife) modele).getPopulation()
                : ((Naif)     modele).getPopulation();
            lblInfos.setText(String.format(
                "Gén: %d  |  Pop: %,d  |  Grille: 128x128  |  %s | Cache: %,d nœuds",
                generation, pop, algo, tailleCache
            ));
        }
    }

    /**
     * Gère les clics et les glissements de souris sur la grille.
     * En mode édition, bascule l'état de la cellule survolée.
     * 
     * @param e Événement souris
     */
    private void handleClick(MouseEvent e) {
        if (!modeEdition || controleur == null) return;
        if (modelePourAffichage == null && naifPourAffichage == null) return;
        int x = e.getX() / CELL_SIZE;
        int y = e.getY() / CELL_SIZE;
        if (x >= 0 && x < GRILLE_TAILLE && y >= 0 && y < GRILLE_TAILLE)
            controleur.clicSurCellule(x, y);
    }

    /**
     * Panneau interne personnalisé pour le dessin de la grille.
     */
    private class GrillePanel extends JPanel {
        public GrillePanel() {
            setPreferredSize(new Dimension(GRILLE_TAILLE * CELL_SIZE, GRILLE_TAILLE * CELL_SIZE));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            if (controleur == null) return;
            boolean useHashlife = controleur.isUseHashlife();
            if (useHashlife  && modelePourAffichage == null) return;
            if (!useHashlife && naifPourAffichage   == null) return;

            // Fond
            g2.setColor(new Color(15, 15, 18));
            g2.fillRect(0, 0, GRILLE_TAILLE * CELL_SIZE, GRILLE_TAILLE * CELL_SIZE);

            // Cellules vivantes
            for (int y = 0; y < GRILLE_TAILLE; y++) {
                for (int x = 0; x < GRILLE_TAILLE; x++) {
                    boolean vivante = useHashlife
                        ? modelePourAffichage.getCurrent().getCellule(x, y)
                        : naifPourAffichage.getCellule(x, y);
                    if (vivante) {
                        float ratio = (float) y / GRILLE_TAILLE;
                        g2.setColor(new Color(
                            40  + (int)(60  * ratio),
                            200 - (int)(60  * ratio),
                            80  + (int)(100 * ratio)
                        ));
                        g2.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE - 1, CELL_SIZE - 1);
                    }
                }
            }

            // Lignes de la grille
            g2.setColor(new Color(38, 38, 50));
            for (int i = 0; i <= GRILLE_TAILLE; i++) {
                g2.drawLine(0, i * CELL_SIZE, GRILLE_TAILLE * CELL_SIZE, i * CELL_SIZE);
                g2.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, GRILLE_TAILLE * CELL_SIZE);
            }

            // Surbrillance en mode édition
            if (modeEdition) {
                Point mp = getMousePosition();
                if (mp != null) {
                    int cx = mp.x / CELL_SIZE, cy = mp.y / CELL_SIZE;
                    if (cx >= 0 && cx < GRILLE_TAILLE && cy >= 0 && cy < GRILLE_TAILLE) {
                        g2.setColor(new Color(255, 220, 80, 180));
                        g2.setStroke(new BasicStroke(2));
                        g2.drawRect(cx * CELL_SIZE, cy * CELL_SIZE, CELL_SIZE - 1, CELL_SIZE - 1);
                    }
                }
                g2.setColor(new Color(255, 200, 50, 70));
                g2.setStroke(new BasicStroke(3));
                g2.drawRect(1, 1, GRILLE_TAILLE * CELL_SIZE - 3, GRILLE_TAILLE * CELL_SIZE - 3);
            }
        }
    }

    /**
     * Crée un label de section (avec marge et couleur d'accent).
     * 
     * @param text Texte du label
     * @return Label configuré
     */
    private JLabel sectionLabel(String text) {
        JLabel l = makeLabel(text, ACCENT, 11, Font.BOLD);
        l.setBorder(BorderFactory.createEmptyBorder(14, 0, 4, 0));
        return centered(l);
    }

    /**
     * Fabrique un label avec les propriétés spécifiées.
     * 
     * @param text Texte
     * @param fg Couleur de premier plan
     * @param size Taille de police
     * @param style Style de police (Font.BOLD, Font.ITALIC, etc.)
     * @return Label configuré
     */
    private JLabel makeLabel(String text, Color fg, int size, int style) {
        JLabel l = new JLabel(text);
        l.setForeground(fg);
        l.setFont(new Font("Segoe UI", style, size));
        return l;
    }

    /**
     * Crée un bouton stylisé avec gestion du survol.
     * 
     * @param text Texte du bouton
     * @param fg Couleur du texte
     * @param bg Couleur de fond
     * @param al ActionListener à attacher
     * @return Bouton configuré
     */
    private JButton btn(String text, Color fg, Color bg, ActionListener al) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(250, 38));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(BORDER_CLR));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.addMouseListener(new MouseAdapter() {
            Color origBg = bg;
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(origBg.brighter()); }
            @Override public void mouseExited (MouseEvent e) { b.setBackground(origBg); }
        });
        b.addActionListener(al);
        return b;
    }

    /**
     * Applique un style personnalisé à une JComboBox.
     * 
     * @param cb ComboBox à styliser
     */
    private void styleCombo(JComboBox<String> cb) {
        cb.setMaximumSize(new Dimension(250, 30));
        cb.setBackground(BG_CARD);
        cb.setForeground(TXT_MAIN);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBorder(BorderFactory.createLineBorder(BORDER_CLR));
        cb.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    /**
     * Crée un séparateur horizontal stylisé.
     * 
     * @return Séparateur JSeparator
     */
    private JSeparator separator() {
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setMaximumSize(new Dimension(250, 1));
        sep.setForeground(BORDER_CLR);
        sep.setAlignmentX(Component.CENTER_ALIGNMENT);
        return sep;
    }

    /**
     * Centre un composant horizontalement.
     * 
     * @param c Composant à centrer
     * @return Le même composant (pour chaînage)
     */
    private <T extends JComponent> T centered(T c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }
}