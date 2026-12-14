/**
 * Générateur de motifs pour le Jeu de la Vie.
 * Fournit des méthodes statiques pour créer différents patterns
 * prédéfinis (planeur, clignotant, bloc, beacon, ligne) ainsi que
 * des grilles aléatoires.
 * 
 * @author MOALI & TALAMALEK & SAAOUI & HAMISSI
 */
package modele;

import java.util.*;

public class Generateur {
    
    /** Générateur de nombres aléatoires pour les grilles aléatoires */
    private static Random rand = new Random();
    
    /**
     * Crée un planeur (glider).
     * Pattern de 3×3 qui se déplace en diagonale.
     * 
     * @return Matrice 3×3 représentant un planeur
     */
    public static boolean[][] planeur() {
        return new boolean[][] {
            {false, true, false},
            {false, false, true},
            {true, true, true}
        };
    }
    
    /**
     * Crée un clignotant (blinker).
     * Oscillateur de période 2 : 3 cellules en ligne horizontale.
     * 
     * @return Matrice 3×3 représentant un clignotant
     */
    public static boolean[][] clignotant() {
        return new boolean[][] {
            {false, false, false},
            {true, true, true},
            {false, false, false}
        };
    }
    
    /**
     * Crée un bloc (block).
     * Structure stable (2×2) immortelle.
     * 
     * @return Matrice 2×2 représentant un bloc
     */
    public static boolean[][] bloc() {
        return new boolean[][] {
            {true, true},
            {true, true}
        };
    }

    /**
     * Crée un beacon.
     * Oscillateur de période 2 composé de deux blocs 2×2
     * positionnés en diagonale qui clignotent alternativement.
     * 
     * @return Matrice 4×4 représentant un beacon
     */
    public static boolean[][] beacon() {
        return new boolean[][] {
            {true,  true,  false, false},
            {true,  true,  false, false},
            {false, false, true,  true },
            {false, false, true,  true }
        };
    }

    /**
     * Crée une ligne horizontale de cellules vivantes.
     * Évolue en oscillateur de période 2 (comme un clignotant) si longueur ≥ 3.
     * La ligne est centrée dans une grille de hauteur 3.
     * 
     * @param longueur Nombre de cellules dans la ligne (largeur)
     * @return Matrice 3×longueur avec la ligne horizontale au milieu
     */
    public static boolean[][] ligne(int longueur) {
        boolean[][] grille = new boolean[3][longueur];
        for (int c = 0; c < longueur; c++) {
            grille[1][c] = true;
        }
        return grille;
    }
    
    /**
     * Génère une grille aléatoire avec une densité donnée.
     * Chaque cellule a une probabilité indépendante d'être vivante.
     * 
     * @param lignes Nombre de lignes de la grille
     * @param colonnes Nombre de colonnes de la grille
     * @param densite Probabilité qu'une cellule soit vivante (entre 0 et 1)
     * @return Grille aléatoire de taille lignes × colonnes
     */
    public static boolean[][] aleatoire(int lignes, int colonnes, double densite) {
        boolean[][] grille = new boolean[lignes][colonnes];
        for (int y = 0; y < lignes; y++) {
            for (int x = 0; x < colonnes; x++) {
                grille[y][x] = rand.nextDouble() < densite;
            }
        }
        return grille;
    }
}