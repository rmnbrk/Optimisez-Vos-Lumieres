package optimisez_vos_lumieres.Modele;

import optimisez_vos_lumieres.Optimisez_Vos_Lumieres;

/**
 * Modèle pour la gestion des données du menu principal Gère la configuration
 * des types de lieux et les modes de calcul de distance
 *
 * @author Romane ***
 */
public class ModeleMenu {

    private String typeLieux = "EUC_2D"; // par défaut
    private static boolean modeDistanceGeographique = true; // true = géographique, false = euclidienne

    /**
     * Constructeur par défaut Initialise le modèle avec les paramètres par
     * défaut
     */
    public ModeleMenu() {
    }

    /**
     * Définit le mode de calcul de distance
     *
     * @param modeGeo true pour distance géographique, false pour distance
     * euclidienne
     */
    public void setModeDistanceGeographique(boolean modeGeo) {
        modeDistanceGeographique = modeGeo;
    }

    /**
     * Définit le type de lieux à utiliser
     *
     * @param type Type de lieux ("EUC_2D" ou "GEO")
     */
    public void setTypeLieux(String type) {
        this.typeLieux = type;
    }

    /**
     * Récupère le mode de distance
     *
     * @return true pour géographique false pour euclidienne
     */
    public static boolean getModeDistanceGeographique() {
        return modeDistanceGeographique;
    }

    /**
     * Génère une liste de lieux aléatoires selon le type configuré
     *
     * @param nbLieux nombre de lieux à générer
     * @return la liste de lieux générée aléatoirement
     */
    public ListeDeLieux genererListeAleatoire(int nbLieux) {
        if ("GEO".equals(typeLieux)) {
            return new LieuxAleatoiresGEO(nbLieux);
        } else {
            return new LieuxAleatoiresEUC(nbLieux);
        }
    }

    /**
     * Charge une liste de lieux depuis un fichier.
     *
     * @param cheminFichier Chemin vers le fichier à charger
     * @return Liste de lieux chargée depuis le fichier
     * @throws FormatFichierException Si le format du fichier est incorrect
     */
    public ListeDeLieux chargerListeDepuisFichier(String cheminFichier) throws FormatFichierException {
        Optimisez_Vos_Lumieres.chemin = cheminFichier;
        return new LieuxDepuisFichier();
    }
}
