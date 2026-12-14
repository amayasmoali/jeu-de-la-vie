/**
 * Nœud d'un quadtree pour l'algorithme Hashlife.
 * Représente une région carrée de la grille de taille 2^niveau.
 * 
 * <p>Le pattern "canonicalisation" garantit que deux nœuds représentant
 * exactement la même configuration sont partagés (même objet).</p>
 * 
 * @author MOALI & TALAMALEK & SAAOUI & HAMISSI
 */
package modele;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Noeud {
    private Noeud hg;
    private Noeud hd;
    private Noeud bg;
    private Noeud bd;
    private int niveau;
    private long population;
    private static final Map<Long, Noeud> cache = new HashMap<>();
    
    /**
     * Constructeur pour une feuille (niveau 0).
     * 
     * @param valeur 0 pour cellule morte, 1 pour cellule vivante
     * @throws IllegalArgumentException si valeur n'est ni 0 ni 1
     */
    public Noeud(int valeur) {
        this.hg = null;
        this.hd = null;
        this.bg = null;
        this.bd = null;
        this.niveau = 0;
        this.population = valeur;
        if (valeur != 0 && valeur != 1) {
            throw new IllegalArgumentException("Une feuille doit avoir valeur 0 ou 1");
        }
    }
    
    /**
     * Constructeur pour un nœud interne.
     * 
     * @param hg Sous-nœud haut-gauche
     * @param hd Sous-nœud haut-droit
     * @param bg Sous-nœud bas-gauche
     * @param bd Sous-nœud bas-droit
     */
    public Noeud(Noeud hg, Noeud hd, Noeud bg, Noeud bd) {
        this.hg = hg;
        this.hd = hd;
        this.bg = bg;
        this.bd = bd;
        this.niveau = hg.niveau + 1;
        this.population = hg.population + hd.population + bg.population + bd.population;
    }
    
    /**
     * Crée ou récupère une feuille depuis le cache.
     * 
     * @param valeur 0 ou 1
     * @return Instance canonique de la feuille
     */
    public static Noeud creerFeuille(int valeur) {
        Long key = (long) valeur;
        Noeud feuille = cache.get(key);
        if (feuille != null) return feuille;
        feuille = new Noeud(valeur);
        cache.put(key, feuille);
        return feuille;
    }
    
    /**
     * Crée ou récupère un nœud interne depuis le cache.
     * 
     * @param hg Sous-nœud haut-gauche
     * @param hd Sous-nœud haut-droit
     * @param bg Sous-nœud bas-gauche
     * @param bd Sous-nœud bas-droit
     * @return Instance canonique du nœud interne
     */
    public static Noeud creerNoeudinterne(Noeud hg, Noeud hd, Noeud bg, Noeud bd) {
        if (hg == null || hd == null || bg == null || bd == null) {
            return creerFeuille(0);
        }
        
        long keycom = (long) Objects.hash(
            System.identityHashCode(hg),
            System.identityHashCode(hd),
            System.identityHashCode(bg),
            System.identityHashCode(bd)
        );
        Noeud noeud = cache.get(keycom);
        if (noeud == null) {
            noeud = new Noeud(hg, hd, bg, bd);
            cache.put(keycom, noeud);
        }
        return noeud;
    }
    
    /**
     * Retourne le sous-nœud haut-gauche.
     * 
     * @return Sous-nœud hg
     */
    public Noeud getHg() { return hg; }
    
    /**
     * Retourne le sous-nœud haut-droit.
     * 
     * @return Sous-nœud hd
     */
    public Noeud getHd() { return hd; }
    
    /**
     * Retourne le sous-nœud bas-gauche.
     * 
     * @return Sous-nœud bg
     */
    public Noeud getBg() { return bg; }
    
    /**
     * Retourne le sous-nœud bas-droit.
     * 
     * @return Sous-nœud bd
     */
    public Noeud getBd() { return bd; }
    
    /**
     * Retourne le niveau du nœud.
     * 
     * @return Niveau (0 pour feuille)
     */
    public int getNiveau() { return niveau; }
    
    /**
     * Retourne la population totale de la région.
     * 
     * @return Nombre de cellules vivantes
     */
    public long getPopulation() { return population; }
    
    /**
     * Indique si le nœud est une feuille.
     * 
     * @return true si niveau == 0
     */
    public boolean estFeuille() { return niveau == 0; }
    
    /**
     * Retourne la taille du cache global.
     * 
     * @return Nombre d'entrées dans le cache
     */
    public static int getTailleCache() {
        return cache.size();
    }
    
    /**
     * Représentation textuelle du nœud.
     * 
     * @return Chaîne décrivant le nœud
     */
    @Override
    public String toString() {
        if (niveau == 0) {
            return "Feuille(" + population + ")";
        } else {
            return "Noeud(niv=" + niveau + ", pop=" + population + ")";
        }
    }
}