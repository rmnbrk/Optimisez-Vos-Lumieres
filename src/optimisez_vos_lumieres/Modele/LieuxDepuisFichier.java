package optimisez_vos_lumieres.Modele;

import static optimisez_vos_lumieres.Optimisez_Vos_Lumieres.chemin;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import static optimisez_vos_lumieres.Optimisez_Vos_Lumieres.chemin;

/**
 * Implémentation de ListeDeLieux qui charge les lieux depuis un fichier Lit un
 * fichier au format donnee pour extraire les coordonnées des lieux et calcule
 * automatiquement la matrice des distances
 *
 * @auteur : Romane ***
 */
public class LieuxDepuisFichier implements ListeDeLieux {

    private String typeDesLieux;
    private ArrayList<Lieu> listeDesLieux;
    private int nombreDeLieux;
    private double[][] matriceDistances;

    /**
     * Constructeur qui charge automatiquement les lieux depuis le fichier Lit
     * le type de lieux, charge les coordonnées et calcule les distances
     *
     * @throws FormatFichierException Si le fichier est mal formaté ou vide
     */
    public LieuxDepuisFichier() throws FormatFichierException {
        this.typeDesLieux = lireTypeDesLieux();
        this.listeDesLieux = chargerLieux();
        if (listeDesLieux.isEmpty()) {
            throw new FormatFichierException("Le fichier ne contient aucun lieu valide.");
        }
        this.nombreDeLieux = this.listeDesLieux.size();

        recalculerMatriceDistances();

    }

    /**
     * Retourne le type de coordonnées des lieux
     *
     * @return Le type de lieux ("GEO", "EUC_2D", etc.)
     */
    public String getTypeDesLieux() {
        return typeDesLieux;
    }

    /**
     * Retourne le nombre de lieux chargés
     *
     * @return Le nombre de lieux
     */
    public int getNombreDeLieux() {
        return this.nombreDeLieux;
    }

    /**
     * Retourne la liste des lieux chargés
     *
     * @return La liste des lieux
     */
    public ArrayList<Lieu> getListeDesLieux() {
        return listeDesLieux;
    }

    /**
     * Charge tous les lieux depuis le fichier Parse chaque ligne pour extraire
     * l'ID et les coordonnées
     *
     * @return La liste des lieux chargés
     * @throws FormatFichierException Si le fichier est introuvable ou mal
     * formaté
     */
    public ArrayList<Lieu> chargerLieux() throws FormatFichierException {
        ArrayList<Lieu> listeLieux = new ArrayList<>();
        try {
            FileInputStream file = new FileInputStream(chemin);
            Scanner scanner = new Scanner(file);

            while (scanner.hasNextLine()) {
                String ligne = scanner.nextLine().trim();
                if (ligne.equals("EOF")) {
                    break;
                }
                // Vérifie si la ligne correspond bien au format d'un lieu (id x y)
                if (ligne.matches("^[0-9]+\\s+-?(?:[0-9]+(?:\\.[0-9]+)?)\\s+-?(?:[0-9]+(?:\\.[0-9]+)?)$")) {
                    String[] info = ligne.split("\\s+");
                    double x = Double.parseDouble(info[1]);
                    double y = Double.parseDouble(info[2]);

                    if (typeDesLieux.equalsIgnoreCase("GEO")) { //juste 
                        if (x < -90 || x > 90 || y < -180 || y > 180) {
                            System.err.println("Coordonnées GEO invalides ignorées : " + x + ", " + y);
                            continue;
                        }
                    }

                    listeLieux.add(new Lieu(
                            Integer.parseInt(info[0]),
                            x,
                            y
                    ));
                }
                // sinon on ignore la ligne (en-têtes, commentaires, etc.)
            }
            scanner.close();

            if (listeLieux.isEmpty()) {
                throw new FormatFichierException("Aucune coordonnée valide n'a été trouvée dans le fichier.");
            }
        } // Nous avons préféré faire des exceptions personalisées
        catch (FileNotFoundException e) {
            throw new FormatFichierException("Fichier introuvable : " + chemin);
        } catch (NumberFormatException e) {
            throw new FormatFichierException("Format invalide dans le fichier : " + e.getMessage());
        }
        return listeLieux;
    }

    /**
     * Lit le type de coordonnées depuis l'en-tête du fichier Recherche la ligne
     * "EDGE_WEIGHT_TYPE" pour déterminer le type
     *
     * @return Le type de lieux trouvé dans le fichier
     * @throws FormatFichierException Si le fichier est introuvable ou illisible
     */
    public String lireTypeDesLieux() throws FormatFichierException {
        try {
            FileInputStream file = new FileInputStream(chemin);
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String ligne = scanner.nextLine().trim();
                if (ligne.startsWith("EDGE_WEIGHT_TYPE")) {
                    String[] parts = ligne.split(":");
                    if (parts.length == 2) {
                        return parts[1].trim(); // Retourne "EUC_2D" ou "GEO"
                    }
                }
            }
            scanner.close();
            return "INCONNU";
        } catch (FileNotFoundException e) {
            throw new FormatFichierException("Fichier introuvable : " + chemin);
        } catch (Exception e) {
            throw new FormatFichierException("Erreur lors de la lecture du type de lieux : " + e.getMessage());
        }
    }

    /**
     * Ajoute un lieu à la liste et recalcule les distances
     *
     * @param lieu Le lieu à ajouter
     */
    @Override
    public void ajouterLieu(Lieu lieu) {
        listeDesLieux.add(lieu);
        recalculerMatriceDistances();
    }

    /**
     * Supprime un lieu de la liste et recalcule les distances
     *
     * @param lieu Le lieu à supprimer
     */
    @Override
    public void supprimerLieu(Lieu lieu) {
        this.listeDesLieux.remove(lieu);
        this.nombreDeLieux = listeDesLieux.size();
        recalculerMatriceDistances();

    }

    /**
     * Recalcule la matrice des distances entre tous les lieux Utilise la
     * méthode distance appropriée selon le type de coordonnées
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
     * Retourne la distance pré calculée entre 2 lieux
     *
     * @param i L'indice du premier lieu
     * @param j L'indice du second lieu
     * @return La distance entre les deux lieux
     */
    @Override
    public double getDistance(int i, int j) {
        return matriceDistances[i][j];
    }

}
