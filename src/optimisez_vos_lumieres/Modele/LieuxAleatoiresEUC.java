package optimisez_vos_lumieres.Modele;

import java.util.ArrayList;

/**
 * Classe qui génère une liste de lieux avec des coordonnées euclidiennes
 * aléatoires Les lieux sont positionnés dans un plan 2D avec des coordonnées X
 * et Y
 *
 * @author Romane ***
 */
public class LieuxAleatoiresEUC implements ListeDeLieux {

    private String typeDesLieux;
    private ArrayList<Lieu> listeDesLieux;
    private int nombreDeLieux;
    private double[][] matriceDistances;

    /**
     * Constructeur qui génère une liste de lieux avec des coordonnées
     * euclidiennes aléatoires
     *
     * @param nbLieux le nombre de lieux à générer
     */
    public LieuxAleatoiresEUC(int nbLieux) {
        this.typeDesLieux = "EUC_2D";

        this.listeDesLieux = new ArrayList<>();
        for (int i = 1; i < nbLieux + 1; i++) {   // car les id des lieux commencent à 1
            double x = (Math.random() * (100 + 1));   // on peut modifier
            double y = (Math.random() * (100 + 1));
            Lieu l = new Lieu(i, x, y);
            listeDesLieux.add(l);
        }

        this.nombreDeLieux = nbLieux;
        recalculerMatriceDistances();
    }

    /**
     * Retourne le type des lieux (EUC_2D pour euclidien)
     *
     * @return le type des lieux
     */
    public String getTypeDesLieux() {
        return typeDesLieux;
    }

    /**
     * Retourne la liste des lieux
     *
     * @return la liste des lieux
     */
    public ArrayList<Lieu> getListeDesLieux() {
        return listeDesLieux;
    }

    /**
     * Retourne le nombre de lieux dans la liste
     *
     * @return le nombre de lieux
     */
    public int getNombreDeLieux() {
        return nombreDeLieux;
    }

    /**
     * Ajoute un lieu à la liste et recalcule la matrice des distances
     *
     * @param lieu le lieu à ajouter
     */
    @Override
    public void ajouterLieu(Lieu lieu) {
        listeDesLieux.add(lieu);
        recalculerMatriceDistances();
    }

    /**
     * Supprime un lieu de la liste et recalcule la matrice des distances
     *
     * @param lieu le lieu à supprimer
     */
    @Override
    public void supprimerLieu(Lieu lieu) {
        this.listeDesLieux.remove(lieu);
        this.nombreDeLieux = listeDesLieux.size();
        recalculerMatriceDistances();
    }

    /**
     * Recalcule la matrice des distances entre tous les lieux Utilise la
     * distance euclidienne pour le calcul.
     */
    @Override
    public void recalculerMatriceDistances() {
        int n = listeDesLieux.size();
        matriceDistances = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    matriceDistances[i][j] = 0.0;
                } else {
                    matriceDistances[i][j] = listeDesLieux.get(i).distance(listeDesLieux.get(j), typeDesLieux);
                }
            }
        }
    }

    /**
     * Retourne la distance entre deux lieux à partir de leurs indices
     *
     * @param i l'indice du premier lieu
     * @param j l'indice du second lieu
     * @return la distance entre les deux lieux
     */
    public double getDistance(int i, int j) {
        return matriceDistances[i][j];
    }
}
