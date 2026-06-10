package optimisez_vos_lumieres.Modele;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import optimisez_vos_lumieres.Vue.*;

/**
 * Modèle principal du programme gérant les opérations sur les lieux et circuits
 * Fournit les fonctionnalités de calcul, validation, recherche et sauvegarde
 *
 * @author Romane ***
 */
public class ModeleProgramme {

    private ListeDeLieux listeDeLieux;

    /**
     * Constructeur du modèle de programme
     *
     * @param listeDeLieux Liste de lieux à gérer
     */
    public ModeleProgramme(ListeDeLieux listeDeLieux) {
        this.listeDeLieux = listeDeLieux;
    }

    /**
     * Génère un nouvel ID unique pour un lieu
     *
     * @return Nouvel ID disponible
     */
    public int genererNouvelId() {
        if (listeDeLieux.getListeDesLieux().isEmpty()) {
            return 1;
        }
        return listeDeLieux.getListeDesLieux()
                .get(listeDeLieux.getListeDesLieux().size() - 1)
                .getId() + 1;
    }

    /**
     * Trouve le lieu le plus proche d'une position donnée dans une tolérance
     *
     * @param x Coordonnée X (ou longitude pour GEO)
     * @param y Coordonnée Y (ou latitude pour GEO)
     * @param tolerance Tolérance de recherche
     * @return Lieu le plus proche trouvé, ou null si aucun dans la tolérance
     */
    public Lieu trouverLieuLePlusProche(double x, double y, double tolerance) {
        Lieu lieuLePlusProche = null;
        double distanceMin = Double.MAX_VALUE;

        for (Lieu lieu : listeDeLieux.getListeDesLieux()) {
            double distance;

            if (listeDeLieux.getTypeDesLieux().equals("GEO")) {
                // Calcul de distance géographique simple
                distance = Math.sqrt(
                        Math.pow(y - lieu.getLatitude(), 2)
                        + Math.pow(x - lieu.getLongitude(), 2)
                );
            } else {
                // Calcul de distance euclidienne 2D
                distance = Math.sqrt(
                        Math.pow(x - lieu.getX(), 2)
                        + Math.pow(y - lieu.getY(), 2)
                );
            }

            if (distance < tolerance && distance < distanceMin) {
                distanceMin = distance;
                lieuLePlusProche = lieu;
            }
        }

        return lieuLePlusProche;
    }

    /**
     * Valide des coordonnées selon le type de lieux
     *
     * @param x Coordonnée X (ou longitude pour GEO)
     * @param y Coordonnée Y (ou latitude pour GEO)
     * @return true si les coordonnées sont valides, false sinon
     */
    public boolean validerCoordonnees(double x, double y) {
        if (listeDeLieux.getTypeDesLieux().equals("GEO")) {
            return (y >= -90 && y <= 90) && (x >= -180 && x <= 180);
        }
        // Pour EUC_2D, accepter toutes les valeurs
        return true;
    }

    /**
     * Calcule la distance totale d'un circuit incluant le retour au départ
     *
     * @param circuit Circuit dont calculer la distance
     * @return Distance totale du circuit
     */
    public double calculerDistanceTotaleCircuit(List<Lieu> circuit) {
        if (circuit == null || circuit.size() < 2) {
            return 0.0;
        }

        double distanceTotale = 0.0;

        // Distance entre chaque point consécutif
        for (int i = 0; i < circuit.size() - 1; i++) {
            int indexLieu1 = listeDeLieux.getListeDesLieux().indexOf(circuit.get(i));
            int indexLieu2 = listeDeLieux.getListeDesLieux().indexOf(circuit.get(i + 1));

            if (indexLieu1 != -1 && indexLieu2 != -1) {
                distanceTotale += listeDeLieux.getDistance(indexLieu1, indexLieu2);
            }
        }

        // Distance de retour au point de départ
        if (circuit.size() > 0) {
            int indexPremier = listeDeLieux.getListeDesLieux().indexOf(circuit.get(0));
            int indexDernier = listeDeLieux.getListeDesLieux().indexOf(circuit.get(circuit.size() - 1));

            if (indexPremier != -1 && indexDernier != -1) {
                distanceTotale += listeDeLieux.getDistance(indexDernier, indexPremier);
            }
        }

        return distanceTotale;
    }

    /**
     * Sauvegarde les résultats dans des fichiers .txt et .csv Crée le dossier
     * de destination si nécessaire
     *
     * @param circuit Circuit à sauvegarder
     * @param contexte Contexte contenant la matrice des distances
     * @param nomFichier Nom du fichier de sauvegarde
     * @param distanceGlouton Distance obtenue par l'algorithme glouton
     * @param distanceInsertion Distance obtenue par l'algorithme d'insertion
     * @param meilleurDistance Meilleure distance obtenue
     */
    public static void sauvegarder(List<Lieu> circuit, ListeDeLieux contexte, String nomFichier,
            double distanceGlouton, double distanceInsertion, double meilleurDistance) {
        // Vérifier si le dossier "groupe_7_bis" existe, sinon le créer
        File dossier = new File("groupe_7_bis");
        if (!dossier.exists()) {
            if (dossier.mkdirs()) {
                System.out.println("Le dossier 'groupe_7_bis' a été créé.");
            } else {
                System.err.println("Erreur lors de la création du dossier 'groupe_7_bis'.");
                return;
            }
        }

        // créer le fichier .txt avec le meilleur circuit
        File fichierTxt = new File(dossier, nomFichier);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fichierTxt))) {
            for (Lieu lieu : circuit) {
                writer.write(String.valueOf(lieu.getId()));
                writer.newLine();
            }
            // Ajouter le retour au point de départ
            writer.write(String.valueOf(circuit.get(0).getId()));
            System.out.println("Fichier '" + nomFichier + "' enregistré avec succès.");
        } catch (IOException e) {
            System.err.println("Erreur lors de l'écriture du fichier .txt : " + e.getMessage());
            return;
        }

        // Créer/Mettre à jour le fichier .csv unique avec les statistiques
        String nomFichierCsv = "resultatsX_Y";
        File fichierCsv = new File(dossier, nomFichierCsv);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fichierCsv, true))) {

            // Ajouter la ligne de données
            writer.write(String.format("%s;%.2f;%.2f;%.2f",
                    nomFichier, distanceGlouton, distanceInsertion, meilleurDistance));
            writer.newLine();

            System.out.println("Statistiques ajoutées au fichier '" + nomFichierCsv + "'.");
        } catch (IOException e) {
            System.err.println("Erreur lors de l'écriture du fichier .csv : " + e.getMessage());
        }
    }

    /**
     * Détermine le prochain numéro de voyage disponible Parcourt les fichiers
     * existants pour éviter les doublons
     *
     * @return Prochain numéro de voyage disponible
     */
    private static int obtenirProchainNumeroVoyage() {
        File dossier = new File("groupe_7_bis");
        if (!dossier.exists()) {
            return 1;
        }

        int maxNumero = 0;
        File[] fichiers = dossier.listFiles();
        if (fichiers != null) {
            for (File fichier : fichiers) {
                String nom = fichier.getName();
                if (nom.startsWith("voyage") && nom.endsWith(".txt")) {
                    try {
                        String numeroStr = nom.substring(6, nom.length() - 4); // Extrait le numéro
                        int numero = Integer.parseInt(numeroStr);
                        maxNumero = Math.max(maxNumero, numero);
                    } catch (NumberFormatException e) {
                        // Ignorer les fichiers avec des noms non conformes
                    }
                }
            }
        }

        return maxNumero + 1;
    }

    /**
     * Génère un tableau de données pour l'affichage des lieux
     *
     * @return Tableau de données formatées pour l'interface
     */
    public String[][] genererDonneesTableauLieux() {
        List<Lieu> lieux = listeDeLieux.getListeDesLieux();
        String[][] donnees = new String[lieux.size()][3];

        for (int i = 0; i < lieux.size(); i++) {
            Lieu lieu = lieux.get(i);
            donnees[i][0] = String.valueOf(lieu.getId());
            if (listeDeLieux.getTypeDesLieux().equals("GEO")) {
                donnees[i][1] = String.format("%.6f", lieu.getLatitude());
                donnees[i][2] = String.format("%.6f", lieu.getLongitude());
            } else {
                donnees[i][1] = String.format("%.2f", lieu.getX());
                donnees[i][2] = String.format("%.2f", lieu.getY());
            }
        }

        return donnees;
    }

    /**
     * Génère un tableau de données pour l'affichage de la matrice des distances
     *
     * @return Tableau de données formatées pour l'interface
     */
    public String[][] genererDonneesTableauDistances() {
        List<Lieu> lieux = listeDeLieux.getListeDesLieux();
        int n = lieux.size();
        String[][] donnees = new String[n + 1][n + 1];

        // En-têtes
        donnees[0][0] = "Id Lieu";
        for (int i = 0; i < n; i++) {
            String id = String.valueOf(lieux.get(i).getId());
            donnees[0][i + 1] = id;
            donnees[i + 1][0] = id;
        }

        // Distances
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double distance = listeDeLieux.getDistance(i, j);
                donnees[i + 1][j + 1] = String.format("%.1f", distance);
            }
        }

        return donnees;
    }

    /**
     * Récupère la liste de lieux gérée par ce modèle
     *
     * @return Liste de lieux
     */
    public ListeDeLieux getListeDeLieux() {
        return listeDeLieux;
    }
}
