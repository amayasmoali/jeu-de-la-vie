/**
 * Contrôleur principal de l'application.
 * Implémente le pattern MVC (Modèle-Vue-Contrôleur).
 * Gère les interactions entre la vue (VueGrande) et les modèles
 * (Hashlife ou Naif), contrôle le timer d'animation et traite
 * les commandes utilisateur (démarrage, pause, changement de pattern, etc.).
 * 
 * @author MOALI & TALAMALEK & SAAOUI & HAMISSI
 */
package controleur;

import modele.Generateur;
import modele.Hashlife;
import modele.Naif;
import modele.Noeud;
import vue.VueGrande;

import javax.swing.Timer;

public class ControleurGUI {

    /** Instance du modèle actif (Hashlife ou Naif) */
    private Object modele;
    
    /** Référence vers la fenêtre principale (vue) */
    private VueGrande vue;
    
    /** Timer Swing pour l'animation automatique des générations */
    private Timer timer;
    
    /** Numéro de la génération courante */
    private int generation = 0;
    
    /** Indique si l'algorithme Hashlife est utilisé (true) ou Naif (false) */
    private boolean useHashlife = true;

    /** Liste des noms de patterns disponibles dans l'interface */
    private static final String[] NOMS_PATTERNS = {
        "Clignotant", "Bloc", "Planeur", "Beacon", "Ligne", "Aléatoire"
    };

    /**
     * Retourne la liste des noms de patterns disponibles.
     * 
     * @return Tableau des noms de patterns
     */
    public static String[] getNomsPatterns() {
        return NOMS_PATTERNS;
    }

    /**
     * Constructeur du contrôleur.
     * Initialise la vue, le timer d'animation (150ms par défaut)
     * et crée une nouvelle grille vide de taille 128×128.
     * 
     * @param vue La fenêtre principale associée à ce contrôleur
     */
    public ControleurGUI(VueGrande vue) {
        this.vue = vue;
        this.vue.setControleur(this);
        this.timer = new Timer(150, e -> step());
        creerNouvelleGrille(128);
    }

    /**
     * Active ou désactive l'utilisation de l'algorithme Hashlife.
     * Si un pattern est chargé, il est rechargé pour appliquer le changement.
     * 
     * @param useHashlife true pour utiliser Hashlife, false pour Naif
     */
    public void setUseHashlife(boolean useHashlife) {
        this.useHashlife = useHashlife;
        String nom = vue.getCurrentPattern();
        if (nom != null && !nom.isEmpty()) {
            chargerPattern(nom, 128);
        }
    }

    /**
     * Indique si l'algorithme Hashlife est actuellement utilisé.
     * 
     * @return true si Hashlife est actif, false si Naif est actif
     */
    public boolean isUseHashlife() {
        return useHashlife;
    }

    /**
     * Démarre la simulation automatique avec la vitesse spécifiée.
     * 
     * @param vitesse Délai entre deux générations en millisecondes
     */
    public void demarrer(int vitesse) {
        timer.setDelay(vitesse);
        if (!timer.isRunning()) timer.start();
    }

    /**
     * Arrête la simulation automatique.
     * Le timer est stoppé mais la grille reste affichée.
     */
    public void arreter() {
        if (timer != null && timer.isRunning()) timer.stop();
    }

    /**
     * Avance d'une génération.
     * Met à jour le modèle selon l'algorithme actif (Hashlife ou Naif)
     * et incrémente le compteur de générations.
     */
    public void step() {
        if (modele != null) {
            if (useHashlife) ((Hashlife) modele).step();
            else             ((Naif)     modele).step();
            generation++;
            mettreAJourVue();
        }
    }

    /**
     * Avance de n générations d'un coup.
     * La simulation est automatiquement arrêtée avant l'exécution.
     * 
     * @param n Nombre de générations à sauter
     */
    public void sauterGenerations(int n) {
        if (modele != null) {
            arreter();
            if (useHashlife) ((Hashlife) modele).step(n);
            else             ((Naif)     modele).step(n);
            generation += n;
            mettreAJourVue();
        }
    }

    /**
     * Modifie la vitesse de simulation.
     * 
     * @param vitesse Nouveau délai entre générations en millisecondes
     */
    public void changerVitesse(int vitesse) {
        if (timer != null) timer.setDelay(vitesse);
    }

    /**
     * Centre un motif dans une grille de taille donnée.
     * 
     * @param pattern Motif à centrer (matrice boolean)
     * @param taille Taille de la grille destination
     * @return Grille centrée de taille × taille
     */
    private boolean[][] centrerPattern(boolean[][] pattern, int taille) {
        boolean[][] resultat = new boolean[taille][taille];
        int offsetX = (taille - pattern[0].length) / 2;
        int offsetY = (taille - pattern.length)    / 2;
        for (int y = 0; y < pattern.length    && y + offsetY < taille; y++)
            for (int x = 0; x < pattern[0].length && x + offsetX < taille; x++)
                resultat[y + offsetY][x + offsetX] = pattern[y][x];
        return resultat;
    }

    /**
     * Place un planeur en position (2,2) dans une grille.
     * 
     * @param pattern Motif du planeur
     * @param taille Taille de la grille destination
     * @return Grille avec le planeur placé en haut à gauche
     */
    private boolean[][] placerPlaneur(boolean[][] pattern, int taille) {
        boolean[][] grille = new boolean[taille][taille];
        for (int y = 0; y < pattern.length    && 2 + y < taille; y++)
            for (int x = 0; x < pattern[0].length && 2 + x < taille; x++)
                grille[2 + y][2 + x] = pattern[y][x];
        return grille;
    }

    /**
     * Charge un pattern prédéfini dans la grille.
     * Les patterns disponibles sont : Clignotant, Bloc, Planeur,
     * Beacon, Ligne, Aléatoire.
     * La simulation est automatiquement arrêtée avant le chargement.
     * 
     * @param nom Nom du pattern à charger
     * @param tailleSaisie Taille de la grille (non utilisée, taille fixe 128)
     */
    public void chargerPattern(String nom, int tailleSaisie) {
        arreter();
        int taille = 128;
        boolean[][] grille;

        switch (nom) {
            case "Clignotant": grille = centrerPattern(Generateur.clignotant(),   taille); break;
            case "Bloc":       grille = centrerPattern(Generateur.bloc(),         taille); break;
            case "Planeur":    grille = placerPlaneur (Generateur.planeur(),      taille); break;
            case "Beacon":     grille = centrerPattern(Generateur.beacon(),       taille); break;
            case "Ligne":      grille = centrerPattern(Generateur.ligne(20),      taille); break;
            case "Aléatoire":  grille = Generateur.aleatoire(taille, taille, 0.3);         break;
            default:           grille = centrerPattern(Generateur.planeur(),      taille);
        }

        modele = useHashlife ? new Hashlife(grille) : new Naif(grille);
        generation = 0;
        mettreAJourVue();
    }

    /**
     * Crée une nouvelle grille vide.
     * 
     * @param tailleSaisie Taille de la grille (non utilisée, taille fixe 128)
     */
    public void creerNouvelleGrille(int tailleSaisie) {
        arreter();
        boolean[][] vide = new boolean[128][128];
        modele = useHashlife ? new Hashlife(vide) : new Naif(vide);
        generation = 0;
        mettreAJourVue();
    }

    /**
     * Efface complètement la grille (toutes les cellules mortes).
     * La simulation est automatiquement arrêtée.
     */
    public void effacer() {
        arreter();
        if (modele != null) {
            boolean[][] vide = new boolean[getTaille()][getTaille()];
            modele = useHashlife ? new Hashlife(vide) : new Naif(vide);
            generation = 0;
            mettreAJourVue();
        }
    }

    /**
     * Gère le clic sur une cellule pour basculer son état (vivante/morte).
     * La simulation est arrêtée avant la modification.
     * 
     * @param x Coordonnée X (colonne) de la cellule
     * @param y Coordonnée Y (ligne) de la cellule
     */
    public void clicSurCellule(int x, int y) {
        if (modele == null) return;
        int taille = getTaille();
        if (x >= taille || y >= taille) return;
        arreter();

        boolean[][] grid = useHashlife
            ? ((Hashlife) modele).getCurrent().toArray()
            : ((Naif)     modele).getGrille();

        grid[y][x] = !grid[y][x];
        modele = useHashlife ? new Hashlife(grid) : new Naif(grid);
        mettreAJourVue();
    }

    /**
     * Met à jour l'affichage de la vue avec les données actuelles.
     * Transmet le modèle, le numéro de génération, la taille du cache
     * et l'algorithme utilisé.
     */
    private void mettreAJourVue() {
        int tailleCache = (modele != null && useHashlife) ? Noeud.getTailleCache() : 0;
        vue.actualiserAffichage(modele, generation, tailleCache, useHashlife);
    }

    /**
     * Retourne la taille de la grille.
     * 
     * @return Taille (dimension) de la grille
     */
    private int getTaille() {
        if (modele == null) return 0;
        return useHashlife ? ((Hashlife) modele).getTaille() : ((Naif) modele).getTaille();
    }

    /**
     * Calcule la population totale (nombre de cellules vivantes).
     * 
     * @return Nombre de cellules vivantes
     */
    public long getPopulation() {
        if (modele == null) return 0;
        return useHashlife ? ((Hashlife) modele).getPopulation() : ((Naif) modele).getPopulation();
    }

    /**
     * Vérifie si une cellule est vivante.
     * 
     * @param x Coordonnée X (colonne)
     * @param y Coordonnée Y (ligne)
     * @return true si la cellule est vivante, false sinon
     */
    public boolean getCellule(int x, int y) {
        if (modele == null) return false;
        return useHashlife
            ? ((Hashlife) modele).getCurrent().getCellule(x, y)
            : ((Naif)     modele).getCellule(x, y);
    }

    /**
     * Retourne le numéro de génération courant.
     * 
     * @return Numéro de génération
     */
    public int getGeneration() { return generation; }
}