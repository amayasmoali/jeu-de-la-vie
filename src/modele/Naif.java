/**
 * Implémentation naïve (brute force) du Jeu de la Vie.
 * Calcule chaque génération en parcourant toutes les cellules
 * et en comptant les voisins individuellement.
 * 
 * <p>Complexité : O(n²) par génération où n est la taille de la grille.</p>
 * 
 * @author MOALI & TALAMALEK & SAAOUI & HAMISSI
 */
package modele;

public class Naif {
    
    /** Grille courante des cellules (vivantes/mortes) */
    private boolean[][] grille;
    
    /** Taille de la grille (dimension) */
    private int taille;
    
    /**
     * Constructeur à partir d'un pattern.
     * 
     * @param pattern Matrice booléenne représentant l'état initial
     */
    public Naif(boolean[][] pattern) {
        this.taille = pattern.length;
        this.grille = new boolean[taille][taille];
        for (int i = 0; i < taille; i++) {
            System.arraycopy(pattern[i], 0, grille[i], 0, taille);
        }
    }
    
    /**
     * Calcule une génération.
     * Pour chaque cellule, compte ses voisins vivants et applique
     * les règles du Jeu de la Vie (B3/S23).
     */
    public void step() {
        boolean[][] nouvelle = new boolean[taille][taille];
        
        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                int voisins = compterVoisins(x, y);
                if (grille[y][x]) {
                    nouvelle[y][x] = (voisins == 2 || voisins == 3);
                } else {
                    nouvelle[y][x] = (voisins == 3);
                }
            }
        }
        
        grille = nouvelle;
    }
    
    /**
     * Calcule n générations d'affilée.
     * 
     * @param n Nombre de générations à calculer
     */
    public void step(int n) {
        for (int i = 0; i < n; i++) step();
    }
    
    /**
     * Compte le nombre de voisins vivants d'une cellule.
     * 
     * @param x Coordonnée X (colonne)
     * @param y Coordonnée Y (ligne)
     * @return Nombre de voisins vivants (0 à 8)
     */
    private int compterVoisins(int x, int y) {
        int count = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                int nx = x + dx;
                int ny = y + dy;
                if (nx >= 0 && nx < taille && ny >= 0 && ny < taille) {
                    if (grille[ny][nx]) count++;
                }
            }
        }
        return count;
    }
    
    /**
     * Calcule la population totale.
     * 
     * @return Nombre de cellules vivantes
     */
    public long getPopulation() {
        long pop = 0;
        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                if (grille[y][x]) pop++;
            }
        }
        return pop;
    }
    
    /**
     * Retourne la taille de la grille.
     * 
     * @return Taille (dimension)
     */
    public int getTaille() {
        return taille;
    }
    
    /**
     * Vérifie si une cellule est vivante.
     * 
     * @param x Coordonnée X (colonne)
     * @param y Coordonnée Y (ligne)
     * @return true si la cellule est vivante
     */
    public boolean getCellule(int x, int y) {
        return grille[y][x];
    }
    
    /**
     * Retourne la grille complète.
     * 
     * @return Matrice booléenne
     */
    public boolean[][] getGrille() {
        return grille;
    }
}