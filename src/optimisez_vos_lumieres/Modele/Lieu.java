package optimisez_vos_lumieres.Modele;

/**
 * Classe représentant un lieu avec ses coordonnées Peut gérer des coordonnées
 * euclidiennes ou géographiques et calculer les distances entre des lieux
 *
 * @auteur : Romane ***
 */
public class Lieu {

    private int id;
    private double x, y;

    /**
     * Constructeur d'un lieu avec identifiant et coordonnées
     *
     * @param id L'identifiant unique du lieu
     * @param x La coordonnée x (ou latitude pour les coordonnées géographiques)
     * @param y La coordonnée y (ou longitude pour les coordonnées
     * géographiques)
     */
    public Lieu(int id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    /**
     * Retourne l'identifiant du lieu
     *
     * @return L'identifiant du lieu
     */
    public int getId() {
        return id;
    }

    /**
     * Retourne la coordonnée x du lieu
     *
     * @return La coordonnée x
     */
    public double getX() {
        return x;
    }

    /**
     * Retourne la coordonnée y du lieu
     *
     * @return La coordonnée y
     */
    public double getY() {
        return y;
    }

    /**
     * Retourne la latitude du lieu (pareille que pour getX mais pour le cas
     * géographique)
     *
     * @return La latitude
     */
    public double getLatitude() {
        return x;
    }

    /**
     * Retourne la longitude du lieu (pareille que getY mais pour le cas
     * géographique)
     *
     * @return La longitude
     */
    public double getLongitude() {
        return y;
    }

    /**
     * Représentation textuelle du lieu
     *
     * @return Une chaîne décrivant le lieu avec son ID et ses coordonnées
     */
    @Override
    public String toString() {
        return "Lieu " + id + " (" + x + ", " + y + ")";
    }

    /**
     * Calcule la distance entre ce lieu et un autre lieu Utilise soit la
     * distance géographique soit euclidienne selon le type spécifié
     *
     * @param lieu L'autre lieu pour calculer la distance
     * @param typeDesLieux Le type de coordonnées ("GEO" ou "EUC_2D")
     * @return La distance entre les deux lieux
     */
    public double distance(Lieu lieu, String typeDesLieux) {
        if ("GEO".equals(typeDesLieux)) {
            return calculerDistanceGeo(lieu);
        } else if ("EUC_2D".equals(typeDesLieux)) {
            return calculerDistanceEuclidienne(lieu);
        } else {
            return calculerDistanceEuclidienne(lieu);
        }
    }

    /**
     * Calcule la distance euclidienne entre ce lieu et un autre lieu
     *
     * @param lieu L'autre lieu
     * @return La distance euclidienne
     */
    private double calculerDistanceEuclidienne(Lieu lieu) {
        double dx = this.x - lieu.x;
        double dy = this.y - lieu.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Calcule la distance géographique entre ce lieu et un autre lieu Utilise
     * la formule de la distance fournit en aide pour la SAE
     *
     * @param lieu L'autre lieu
     * @return La distance géographique en kilomètres
     */
    private double calculerDistanceGeo(Lieu lieu) {
        final int RAYON_TERRE = 6378;

        double phi1 = convertirEnRadians(this.getLatitude());
        double lambda1 = convertirEnRadians(this.getLongitude());
        double phi2 = convertirEnRadians(lieu.getLatitude());
        double lambda2 = convertirEnRadians(lieu.getLongitude());

        double angle = Math.acos(
                Math.sin(phi1) * Math.sin(phi2)
                + Math.cos(phi1) * Math.cos(phi2) * Math.cos(lambda1 - lambda2)
        );

        return RAYON_TERRE * angle;
    }

    /**
     * Convertit une coordonnée géographique en radians Gère le format
     * degrés-minutes décimales
     *
     * @param coord La coordonnée à convertir
     * @return La coordonnée en radians
     */
    private double convertirEnRadians(double coord) {
        double signe = coord < 0 ? -1 : 1;
        coord = Math.abs(coord);
        int degres = (int) coord;
        double minutes = (coord - degres) * 100;
        double degresDecimaux = degres + minutes / 60.0;
        return Math.toRadians(degresDecimaux) * signe;
    }

}
