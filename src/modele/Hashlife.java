/**
 * Implémentation de l'algorithme Hashlife pour le Jeu de la Vie.
 * 
 * <p>Principe du cache Hashlife :</p>
 * <ul>
 *   <li>La grille est décomposée en blocs 4×4 (niveau 2 du quadtree)</li>
 *   <li>Si deux régions de la grille ont exactement le même motif 4×4,
 *       elles partagent le même objet Noeud (canonicalisation)</li>
 *   <li>Leur évolution n'est calculée qu'une seule fois, puis mise en cache</li>
 * </ul>
 * 
 * <p>Sur des grilles contenant beaucoup de vide ou de motifs répétés
 * (Canon de Gosper, oscillateurs), le gain est considérable.</p>
 * 
 * <p>step() : 1 génération exacte via HashLife niveau-2 + cache</p>
 * <p>step(int n) : n générations (cache réutilisé à chaque appel)</p>
 * 
 * @author MOALI & TALAMALEK & SAAOUI & HAMISSI
 */
package modele;

import java.util.HashMap;
import java.util.Map;

public class Hashlife {

    /** Grille courante (indexée [ligne][colonne]) */
    private boolean[][] grille;

    /** Taille logique fixe — puissance de 2, minimum 32 */
    private int tailleLogique;

    /**
     * Cache d'évolution HashLife.
     * Clé : identité du nœud de niveau 2 (4×4 canonique)
     * Valeur : nœud de niveau 1 (2×2) représentant le centre évolué
     */
    private final Map<Integer, Noeud> cacheEvolution = new HashMap<>();

    /**
     * Constructeur à partir d'un pattern.
     * Ajuste la grille à une taille puissance de 2 (minimum 32)
     * et centre le pattern dans la grille.
     * 
     * @param pattern Matrice booléenne représentant l'état initial
     */
    public Hashlife(boolean[][] pattern) {
        int maxD = Math.max(pattern.length, pattern[0].length);
        int t = 32;
        while (t < maxD) t *= 2;
        this.tailleLogique = t;
        this.grille = new boolean[t][t];

        int offL = (t - pattern.length)    / 2;
        int offC = (t - pattern[0].length) / 2;
        for (int l = 0; l < pattern.length; l++)
            for (int c = 0; c < pattern[0].length; c++) {
                int gl = offL + l, gc = offC + c;
                if (gl >= 0 && gl < t && gc >= 0 && gc < t)
                    grille[gl][gc] = pattern[l][c];
            }
    }

    /**
     * Calcule exactement 1 génération via HashLife.
     * Pour chaque bloc 2×2 de la grille résultat, on construit le
     * nœud de niveau 2 (4×4) qui l'entoure, on consulte le cache,
     * et on calcule le centre évolué seulement si nécessaire.
     */
    public void step() {
        boolean[][] suivante = new boolean[tailleLogique][tailleLogique];

        for (int l = 0; l < tailleLogique; l += 2) {
            for (int c = 0; c < tailleLogique; c += 2) {
                Noeud bloc = construireBloc4x4(l - 1, c - 1);
                Noeud centre = evoluerNiveau2(bloc);

                suivante[l    ][c    ] = centre.getHg().getPopulation() == 1;
                suivante[l    ][c + 1] = centre.getHd().getPopulation() == 1;
                suivante[l + 1][c    ] = centre.getBg().getPopulation() == 1;
                suivante[l + 1][c + 1] = centre.getBd().getPopulation() == 1;
            }
        }
        this.grille = suivante;
    }

    /**
     * Consulte le cache ou calcule l'évolution d'un nœud de niveau 2.
     * C'est ici que réside l'optimisation HashLife : si ce motif 4×4
     * a déjà été rencontré, le résultat est retourné immédiatement.
     * 
     * @param bloc Nœud de niveau 2 (4×4)
     * @return Nœud de niveau 1 (2×2) — centre après 1 génération
     */
    private Noeud evoluerNiveau2(Noeud bloc) {
        int cle = System.identityHashCode(bloc);
        Noeud cached = cacheEvolution.get(cle);
        if (cached != null) return cached;

        boolean[][] cells = extraire4x4(bloc);

        boolean hg = appliquerRegle(cells, 1, 1);
        boolean hd = appliquerRegle(cells, 2, 1);
        boolean bg = appliquerRegle(cells, 1, 2);
        boolean bd = appliquerRegle(cells, 2, 2);

        Noeud resultat = Noeud.creerNoeudinterne(
            Noeud.creerFeuille(hg ? 1 : 0),
            Noeud.creerFeuille(hd ? 1 : 0),
            Noeud.creerFeuille(bg ? 1 : 0),
            Noeud.creerFeuille(bd ? 1 : 0)
        );

        cacheEvolution.put(cle, resultat);
        return resultat;
    }

    /**
     * Extrait le tableau 4×4 de cellules depuis un nœud de niveau 2.
     * Convention : cells[x][y] avec x=colonne, y=ligne dans le 4×4.
     * 
     * @param n Nœud de niveau 2
     * @return Matrice 4×4 des valeurs booléennes
     */
    private boolean[][] extraire4x4(Noeud n) {
        boolean[][] c = new boolean[4][4];

        c[0][0] = n.getHg().getHg().getPopulation() == 1;
        c[1][0] = n.getHg().getHd().getPopulation() == 1;
        c[0][1] = n.getHg().getBg().getPopulation() == 1;
        c[1][1] = n.getHg().getBd().getPopulation() == 1;

        c[2][0] = n.getHd().getHg().getPopulation() == 1;
        c[3][0] = n.getHd().getHd().getPopulation() == 1;
        c[2][1] = n.getHd().getBg().getPopulation() == 1;
        c[3][1] = n.getHd().getBd().getPopulation() == 1;

        c[0][2] = n.getBg().getHg().getPopulation() == 1;
        c[1][2] = n.getBg().getHd().getPopulation() == 1;
        c[0][3] = n.getBg().getBg().getPopulation() == 1;
        c[1][3] = n.getBg().getBd().getPopulation() == 1;

        c[2][2] = n.getBd().getHg().getPopulation() == 1;
        c[3][2] = n.getBd().getHd().getPopulation() == 1;
        c[2][3] = n.getBd().getBg().getPopulation() == 1;
        c[3][3] = n.getBd().getBd().getPopulation() == 1;

        return c;
    }

    /**
     * Applique les règles du Jeu de la Vie (B3/S23) à une cellule.
     * 
     * @param cells Matrice 4×4 des cellules
     * @param x Colonne de la cellule (0-3)
     * @param y Ligne de la cellule (0-3)
     * @return true si la cellule est vivante à la génération suivante
     */
    private boolean appliquerRegle(boolean[][] cells, int x, int y) {
        int voisins = 0;
        for (int dy = -1; dy <= 1; dy++)
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                int nx = x + dx, ny = y + dy;
                if (nx >= 0 && nx < 4 && ny >= 0 && ny < 4)
                    if (cells[nx][ny]) voisins++;
            }
        boolean vivante = cells[x][y];
        return vivante ? (voisins == 2 || voisins == 3) : (voisins == 3);
    }

    /**
     * Construit un nœud de niveau 2 (4×4) depuis la grille.
     * 
     * @param startLigne Ligne du coin supérieur gauche (peut être < 0)
     * @param startColonne Colonne du coin supérieur gauche (peut être < 0)
     * @return Nœud de niveau 2 représentant le bloc 4×4
     */
    private Noeud construireBloc4x4(int startLigne, int startColonne) {
        Noeud hg = construireBloc2x2(startLigne,     startColonne    );
        Noeud hd = construireBloc2x2(startLigne,     startColonne + 2);
        Noeud bg = construireBloc2x2(startLigne + 2, startColonne    );
        Noeud bd = construireBloc2x2(startLigne + 2, startColonne + 2);
        return Noeud.creerNoeudinterne(hg, hd, bg, bd);
    }

    /**
     * Construit un nœud de niveau 1 (2×2) depuis la grille.
     * 
     * @param ligne Ligne du coin supérieur gauche
     * @param colonne Colonne du coin supérieur gauche
     * @return Nœud de niveau 1 représentant le bloc 2×2
     */
    private Noeud construireBloc2x2(int ligne, int colonne) {
        return Noeud.creerNoeudinterne(
            feuille(ligne,     colonne    ),
            feuille(ligne,     colonne + 1),
            feuille(ligne + 1, colonne    ),
            feuille(ligne + 1, colonne + 1)
        );
    }

    /**
     * Crée une feuille (niveau 0) depuis la grille.
     * 
     * @param l Ligne
     * @param c Colonne
     * @return Nœud feuille (0 ou 1)
     */
    private Noeud feuille(int l, int c) {
        if (l < 0 || l >= tailleLogique || c < 0 || c >= tailleLogique)
            return Noeud.creerFeuille(0);
        return Noeud.creerFeuille(grille[l][c] ? 1 : 0);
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
     * Vérifie si une cellule est vivante.
     * 
     * @param col Colonne (x)
     * @param ligne Ligne (y)
     * @return true si la cellule est vivante, false sinon
     */
    public boolean getCellule(int col, int ligne) {
        if (col < 0 || col >= tailleLogique || ligne < 0 || ligne >= tailleLogique)
            return false;
        return grille[ligne][col];
    }

    /**
     * Bascule l'état d'une cellule.
     * 
     * @param col Colonne (x)
     * @param ligne Ligne (y)
     */
    public void toggleCellule(int col, int ligne) {
        if (col < 0 || col >= tailleLogique || ligne < 0 || ligne >= tailleLogique)
            return;
        grille[ligne][col] = !grille[ligne][col];
    }

    /**
     * Efface complètement la grille.
     */
    public void effacer() {
        grille = new boolean[tailleLogique][tailleLogique];
        cacheEvolution.clear();
    }

    /**
     * Calcule la population totale.
     * 
     * @return Nombre de cellules vivantes
     */
    public long getPopulation() {
        long pop = 0;
        for (boolean[] row : grille)
            for (boolean cell : row)
                if (cell) pop++;
        return pop;
    }

    /**
     * Retourne la taille de la grille.
     * 
     * @return Taille (dimension)
     */
    public int getTaille() { return tailleLogique; }
    
    /**
     * Retourne l'instance courante.
     * 
     * @return this
     */
    public Hashlife getCurrent() { return this; }

    /**
     * Convertit la grille en tableau de booléens.
     * 
     * @return Copie de la grille
     */
    public boolean[][] toArray() {
        boolean[][] res = new boolean[tailleLogique][tailleLogique];
        for (int l = 0; l < tailleLogique; l++)
            System.arraycopy(grille[l], 0, res[l], 0, tailleLogique);
        return res;
    }

    /**
     * Affiche la grille dans la console.
     */
    public void afficher() {
        for (boolean[] row : grille) {
            for (boolean cell : row) System.out.print(cell ? "█" : "░");
            System.out.println();
        }
    }
}