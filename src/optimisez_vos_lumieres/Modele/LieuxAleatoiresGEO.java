package optimisez_vos_lumieres.Modele;

import java.util.ArrayList;
import java.util.Random;

/**
 * Classe qui génère une liste de lieux avec des coordonnées géographiques
 * aléatoires Les lieux sont positionnés sur Terre avec latitude et longitude.
 *
 * @author Romane ***
 */
public class LieuxAleatoiresGEO implements ListeDeLieux {

    private String typeDesLieux;
    private ArrayList<Lieu> listeDesLieux;
    private int nombreDeLieux;
    private double[][] matriceDistances;

    /**
     * Constructeur qui génère une liste de lieux avec des coordonnées
     * géographiques aléatoires
     *
     * @param nbLieux le nombre de lieux à générer
     */
    public LieuxAleatoiresGEO(int nbLieux) {
        this.typeDesLieux = "GEO";
        this.listeDesLieux = new ArrayList<>();
        Random rand = new Random();

        for (int i = 1; i <= nbLieux; i++) {
            // Latitude : entre -85 et 85 (pour éviter les pôles car on ne les voit pas bien dans JXMapViewer)
            // Longitude : entre -180 et 180
            double lat = -85 + rand.nextDouble() * 170;
            double lon = -180 + rand.nextDouble() * 360;

            Lieu l = new Lieu(i, lat, lon);
            listeDesLieux.add(l);
        }

        this.nombreDeLieux = nbLieux;
        recalculerMatriceDistances();
    }

    /**
     * Retourne le type des lieux (GEO pour géographique)
     *
     * @return le type des lieux
     */
    public String getTypeDesLieux() {
        return typeDesLieux;
    }

    /**
     * Retourne la liste des lieux.
     *
     * @return la liste des lieux
     */
    public ArrayList<Lieu> getListeDesLieux() {
        return listeDesLieux;
    }

    /**
     * Retourne le nombre de lieux dans la liste.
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
     * distance géographique pour le calcul.
     */
    @Override
    public void recalculerMatriceDistances() {
        int n = listeDesLieux.size();
        matriceDistances = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                matriceDistances[i][j] = (i == j) ? 0.0
                        : listeDesLieux.get(i).distance(listeDesLieux.get(j), typeDesLieux);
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
