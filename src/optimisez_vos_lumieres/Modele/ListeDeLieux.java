package optimisez_vos_lumieres.Modele;

import java.util.ArrayList;

/**
 * Interface définissant les opérations sur une liste de lieux Permet de gérer
 * une ensemble de lieux avec calcul automatique des distances et gestion des
 * types de coordonnées
 *
 * @auteur : Romane ***
 */
public interface ListeDeLieux {

    /**
     * Retourne la liste des lieux
     *
     * @return La liste contenant tous les lieux
     */
    public ArrayList<Lieu> getListeDesLieux();

    /**
     * Retourne le nombre de lieux dans la liste
     *
     * @return Le nombre de lieux
     */
    public int getNombreDeLieux();

    /**
     * Retourne le type de coordonnées utilisé pour les lieux
     *
     * @return Le type de lieux ("GEO", "EUC_2D", etc.)
     */
    public String getTypeDesLieux();

    /**
     * Ajoute un lieu à la liste
     *
     * @param lieu Le lieu à ajouter
     */
    public void ajouterLieu(Lieu lieu);

    /**
     * Supprime un lieu de la liste
     *
     * @param lieu Le lieu à supprimer
     */
    public void supprimerLieu(Lieu lieu);

    /**
     * Recalcule la matrice des distances entre tous les lieux Doit être appelée
     * après toute modification de la liste
     */
    public void recalculerMatriceDistances();

    /**
     * Retourne la distance entre deux lieux identifié par leurs indices
     *
     * @param i L'indice du premier lieu
     * @param j L'indice du second lieu
     * @return La distance entre les deux lieux
     */
    double getDistance(int i, int j);

}
