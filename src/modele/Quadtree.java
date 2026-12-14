/**
 * Structure de données Quadtree pour représenter la grille du Jeu de la Vie.
 * Utilise la classe Noeud pour stocker la hiérarchie.
 * 
 * @author MOALI & TALAMALEK & SAAOUI & HAMISSI
 */
package modele;

public class Quadtree {
    private Noeud racine;
    private int taille;

    /**
     * Construit un quadtree à partir d'un pattern.
     * 
     * @param pattern Matrice booléenne représentant l'état initial
     */
    public Quadtree(boolean[][] pattern) {
        int maxD = Math.max(pattern.length, pattern[0].length);
        int taille = 1;
        while (taille < maxD) {
            taille *= 2;
        }
        this.taille = taille;
        this.racine = construireArbre(pattern, 0, 0, taille);
    }

    /**
     * Construit un quadtree à partir d'une racine et d'une taille donnée.
     * 
     * @param racine Nœud racine du quadtree
     * @param taille Taille de la grille
     */
    public Quadtree(Noeud racine, int taille) {
        this.racine = racine;
        this.taille = taille;
    }

    /**
     * Construit récursivement l'arbre quaternaire.
     * 
     * @param pattern Matrice source
     * @param x Coordonnée X du coin supérieur gauche
     * @param y Coordonnée Y du coin supérieur gauche
     * @param taille Taille du bloc courant
     * @return Nœud du quadtree pour cette région
     */
    private Noeud construireArbre(boolean[][] pattern, int x, int y, int taille) {
        if (taille == 1) {
            if (x < pattern.length && y < pattern[0].length) {
                return Noeud.creerFeuille(pattern[x][y] ? 1 : 0);
            } else {
                return Noeud.creerFeuille(0);
            }
        }
        int demi = taille / 2;
        Noeud hg = construireArbre(pattern, x, y, demi);
        Noeud hd = construireArbre(pattern, x + demi, y, demi);
        Noeud bg = construireArbre(pattern, x, y + demi, demi);
        Noeud bd = construireArbre(pattern, x + demi, y + demi, demi);
        return Noeud.creerNoeudinterne(hg, hd, bg, bd);
    }

    /**
     * Vérifie si une cellule est vivante.
     * 
     * @param x Coordonnée X (colonne)
     * @param y Coordonnée Y (ligne)
     * @return true si la cellule est vivante
     */
    public boolean getCellule(int x, int y) {
        if (x < 0 || x >= taille || y < 0 || y >= taille) {
            return false;
        }
        return getCelluleRec(racine, x, y, taille);
    }

    /**
     * Méthode récursive pour récupérer une cellule.
     * 
     * @param noeud Nœud courant
     * @param x Coordonnée X dans le sous-bloc
     * @param y Coordonnée Y dans le sous-bloc
     * @param taille Taille du bloc courant
     * @return true si la cellule est vivante
     */
    private boolean getCelluleRec(Noeud noeud, int x, int y, int taille) {
        if (noeud == null) return false;
        if (taille == 1) return noeud.getPopulation() == 1;
        
        int demi = taille / 2;
        if (x < demi) {
            if (y < demi) {
                return getCelluleRec(noeud.getHg(), x, y, demi);
            } else {
                return getCelluleRec(noeud.getBg(), x, y - demi, demi);
            }
        } else {
            if (y < demi) {
                return getCelluleRec(noeud.getHd(), x - demi, y, demi);
            } else {
                return getCelluleRec(noeud.getBd(), x - demi, y - demi, demi);
            }
        }
    }

    /**
     * Calcule la population totale.
     * 
     * @return Population totale
     */
    public long getPopulation() {
        return racine.getPopulation();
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
     * Retourne la racine du quadtree.
     * 
     * @return Nœud racine
     */
    public Noeud getRacine() {
        return racine;
    }

    /**
     * Affiche la grille dans la console.
     */
    public void afficher() {
        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                System.out.print(getCellule(x, y) ? "█" : "░");
            }
            System.out.println();
        }
    }

    /**
     * Convertit le quadtree en tableau de booléens.
     * 
     * @return Matrice booléenne
     */
    public boolean[][] toArray() {
        boolean[][] resultat = new boolean[taille][taille];
        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                resultat[y][x] = getCellule(x, y);
            }
        }
        return resultat;
    }
}