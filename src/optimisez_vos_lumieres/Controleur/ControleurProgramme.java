package optimisez_vos_lumieres.Controleur;

import java.io.File;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import optimisez_vos_lumieres.Vue.*;
import optimisez_vos_lumieres.Modele.*;

/**
 * Contrôleur principal gérant les interactions entre la vue programme et le
 * modèle de lieux. Permet l'ajout/suppression de lieux, l'ouverture des
 * fenêtres d'algorithmes, et la sauvegarde des résultats de voyages.
 *
 * @author Romane ***
 */
public class ControleurProgramme {

    private ListeDeLieux modele;
    private FenetreProgrammeVue vue;

    /**
     * Constructeur du contrôleur programme.
     *
     * @param modele Le modèle contenant la liste des lieux
     * @param vue La vue de la fenêtre programme
     */
    public ControleurProgramme(ListeDeLieux modele, FenetreProgrammeVue vue) {
        this.modele = modele;
        this.vue = vue;
    }

    /**
     * Ajoute un nouveau lieu aux coordonnées spécifiées. Génère automatiquement
     * un nouvel ID pour le lieu.
     *
     * @param x Coordonnée X (latitude si géographique)
     * @param y Coordonnée Y (longitude si géographique)
     */
    public void ajouterLieu(double x, double y) {
        try {
            int nouvelId = genererNouvelId();
            Lieu nouveauLieu;

            // Créer le lieu selon le type de coordonnées
            if (modele.getTypeDesLieux().equals("GEO")) {
                nouveauLieu = new Lieu(nouvelId, x, y);
            } else {
                nouveauLieu = new Lieu(nouvelId, x, y);
            }

            modele.ajouterLieu(nouveauLieu);

        } catch (Exception e) {
            vue.afficherMessage("Erreur lors de l'ajout du lieu : " + e.getMessage());
        }
    }

    /**
     * Génère un nouvel ID unique pour un lieu
     *
     * Recherche l'ID maximum existant et retourne max + 1.
     *
     * @return Le nouvel ID généré
     */
    private int genererNouvelId() {
        if (modele.getListeDesLieux().isEmpty()) {
            return 1;
        }
        int maxId = 0;
        for (Lieu lieu : modele.getListeDesLieux()) {
            if (lieu.getId() > maxId) {
                maxId = lieu.getId();
            }
        }
        return maxId + 1;
    }

    /**
     * Supprime un lieu après confirmation de l'utilisateur
     *
     * @param lieu Le lieu à supprimer
     */
    public void supprimerLieu(Lieu lieu) {
        if (lieu != null) {
            int confirmation = JOptionPane.showConfirmDialog(
                    vue,
                    "Voulez-vous vraiment supprimer le lieu " + lieu.getId() + " ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation == JOptionPane.YES_OPTION) {
                modele.supprimerLieu(lieu);
            }
        }
    }

    /**
     * Trouve le lieu le plus proche des coordonnées données dans une certaine
     * tolérance
     *
     * @param x Coordonnée X de recherche
     * @param y Coordonnée Y de recherche
     * @param tolerance Distance maximale de recherche
     * @return Le lieu trouvé ou null si aucun lieu dans la tolérance
     */
    public Lieu trouverLieuProche(double x, double y, double tolerance) {
        for (Lieu lieu : modele.getListeDesLieux()) {
            double distance;

            if (modele.getTypeDesLieux().equals("GEO")) {
                // Distance géographique
                distance = Math.sqrt(
                        Math.pow(x - lieu.getLatitude(), 2)
                        + Math.pow(y - lieu.getLongitude(), 2)
                );
            } else {
                // Distance euclidienne
                distance = Math.sqrt(
                        Math.pow(x - lieu.getX(), 2)
                        + Math.pow(y - lieu.getY(), 2)
                );
            }

            if (distance < tolerance) {
                return lieu;
            }
        }
        return null;
    }

    /**
     * Ouvre la fenêtre des algorithmes
     */
    public void ouvrirFenetreAlgorithmes() {
        new FenetreAlgoVue(modele);
    }

    /**
     * Ferme la fenêtre actuelle et retourne au menu principal.
     */
    public void retourMenuPrincipal() {
        vue.dispose();
        FenetreMenuVue fenetreMenuVue = new FenetreMenuVue();
        fenetreMenuVue.setVisible(true);
    }

    /**
     * Affiche le résultat d'un algorithme dans la vue et trace son circuit
     *
     * @param resultat Le résultat de l'algorithme à afficher
     * @param nomAlgo Le nom de l'algorithme utilisé
     */
    public void afficherResultat(FenetreAlgoVue.ResultatAlgorithme resultat, String nomAlgo) {
        vue.afficherResultat(resultat, nomAlgo);
        vue.tracerCircuit(resultat.circuit);
    }

    /**
     * Sauvegarde les résultats des algorithmes dans un fichier voyage.txt dans
     * le dossier groupe_7_bis
     */
    public void sauvegarderResultats() {
        Map<String, FenetreAlgoVue.ResultatAlgorithme> resultats = vue.getResultatsStockes();

        FenetreAlgoVue.ResultatAlgorithme resultatActuel = vue.getResultatActuel();

        if (resultats.isEmpty() && resultatActuel == null) {
            vue.afficherMessage("Aucun résultat à sauvegarder. Veuillez d'abord exécuter un algorithme.");
            return;
        }

        int numeroVoyage = obtenirProchainNumeroVoyage();
        String nomFichier = "voyage" + numeroVoyage + ".txt";
        // Initialisation à -1 pour indiquer que les distances n'ont pas encore été calculées.
        double distanceGlouton = -1;
        double distanceInsertion = -1;
        double distanceMeilleurAlgo = -1;

        FenetreAlgoVue.ResultatAlgorithme resultatGlouton = null;
        FenetreAlgoVue.ResultatAlgorithme resultatInsertion = null;
        FenetreAlgoVue.ResultatAlgorithme resultatMeilleurAlgoFinal = null;

        // Récupérer les distances pour tous les algorithmes
        if (resultats.containsKey("glouton")) {
            resultatGlouton = resultats.get("glouton");
            distanceGlouton = resultatGlouton.getDistance();
        } else {
            List<Lieu> circuit = ModeleAlgorithme.testerTousLesPointsDeDepart(
                    modele.getListeDesLieux(), modele, "glouton");
            distanceGlouton = ModeleAlgorithme.calculerDistanceTotale(circuit, modele);
            resultatGlouton = new FenetreAlgoVue.ResultatAlgorithme("glouton", circuit, distanceGlouton);
        }

        if (resultats.containsKey("insertion")) {
            resultatInsertion = resultats.get("insertion");
            distanceInsertion = resultatInsertion.getDistance();
        } else {
            List<Lieu> circuit = ModeleAlgorithme.testerTousLesPointsDeDepart(
                    modele.getListeDesLieux(), modele, "insertion");
            distanceInsertion = ModeleAlgorithme.calculerDistanceTotale(circuit, modele);
            resultatInsertion = new FenetreAlgoVue.ResultatAlgorithme("insertion", circuit, distanceInsertion);
        }

        if (resultats.containsKey("meilleuralgo")) {
            resultatMeilleurAlgoFinal = resultats.get("meilleuralgo");
            distanceMeilleurAlgo = resultatMeilleurAlgoFinal.getDistance();
        } else {
            List<Lieu> circuit = ModeleAlgorithme.testerTousLesPointsDeDepart(
                    modele.getListeDesLieux(), modele, "meilleurAlgo");
            distanceMeilleurAlgo = ModeleAlgorithme.calculerDistanceTotale(circuit, modele);
            resultatMeilleurAlgoFinal = new FenetreAlgoVue.ResultatAlgorithme("meilleurAlgo", circuit, distanceMeilleurAlgo);
        }

        // on cherche le meilleur résultat (distance minimale)
        FenetreAlgoVue.ResultatAlgorithme meilleurResultat = resultatGlouton;
        double meilleureDistance = distanceGlouton;

        if (distanceInsertion < meilleureDistance) {
            meilleureDistance = distanceInsertion;
            meilleurResultat = resultatInsertion;
        }

        if (distanceMeilleurAlgo < meilleureDistance) {
            meilleureDistance = distanceMeilleurAlgo;
            meilleurResultat = resultatMeilleurAlgoFinal;
        }

        if (meilleurResultat != null) {
            ModeleAlgorithme.sauvegarder(meilleurResultat.circuit, modele, nomFichier,
                    distanceGlouton, distanceInsertion, distanceMeilleurAlgo);
            vue.afficherMessage("Résultats sauvegardés dans le fichier : " + nomFichier);
        } else {
            vue.afficherMessage("Erreur : Aucun résultat valide trouvé.");
        }
    }

    /**
     * Détermine le prochain numéro de voyage.txt disponible en regardant les
     * fichiers existants
     *
     * @return Le prochain numéro pour voyage.txt à utiliser
     */
    private int obtenirProchainNumeroVoyage() {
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
                        String numeroStr = nom.substring(6, nom.length() - 4);
                        int numero = Integer.parseInt(numeroStr);
                        maxNumero = Math.max(maxNumero, numero);
                    } catch (NumberFormatException e) {
                        // on ignore  les fichiers avec des noms non conformes
                    }
                }
            }
        }

        return maxNumero + 1;
    }
}
