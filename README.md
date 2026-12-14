#  Simulateur du Jeu de la Vie – HashLife

Simulateur interactif du **Jeu de la Vie** de John Conway, en Java, avec une implémentation de l'algorithme **HashLife** (Bill Gosper) basé sur un Quadtree et la mémoïsation.
Projet réalisé en équipe de 4 à l'Université de Caen Normandie (2025-2026).
![Aperçu du simulateur](apercu.png)
## Performances

Grille 128×128, 1000 générations, densité 50 % :

| Algorithme | Temps total | Temps moyen / génération |
|------------|-------------|--------------------------|
| **HashLife** | **245 ms** | **0,245 ms** |
| Naïf | 15 847 ms | 15,85 ms |

 **HashLife est environ 65 fois plus rapide que l'approche naïve.**

## Fonctionnalités
- Play / Pause / Step, saut de +100 générations quasi instantané
- Vitesse réglable (10 ms → 500 ms)
- Patterns prédéfinis (bloc, planeur…)
- Mode édition : clic/glisser pour dessiner des cellules
- Barre d'état : génération, population, taille du cache

## Architecture (MVC)
- **modele** : `Hashlife`, `Naif`, `Quadtree`, `Noeud`, `Generateur`
- **vue** : `VueGrande` (Swing + FlatLaf)
- **controleur** : `ControleurGUI`

Points techniques : Quadtree avec partage des zones identiques, cache global de nœuds (un seul objet par état), calcul récursif de l'évolution par décomposition en 9 sous-carrés, gestion des bordures entre sous-arbres.

## Lancer le projet

Prérequis : Java (JDK) et Apache Ant.

```bash
ant run      # compile et lance le simulateur
```

| Commande | Action |
|----------|--------|
| `ant compile` | Compile le projet |
| `ant run` | Exécute le programme |
| `ant all` | Nettoie, compile et exécute |
| `ant javadoc` | Génère la documentation |
| `ant clean` | Supprime les fichiers générés |
