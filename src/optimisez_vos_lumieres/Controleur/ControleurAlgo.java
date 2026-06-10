package optimisez_vos_lumieres.Controleur;

import optimisez_vos_lumieres.Vue.*;
import optimisez_vos_lumieres.Modele.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import javax.swing.SwingWorker;
import java.io.File;

/**
 * Contrôleur gérant l'exécution des algorithmes de calcul de circuits. Permet
 * de lancer individuellement ou collectivement les algorithmes, de gérer leurs
 * résultats et de les sauvegarder.
 *
 * @author Ahmet-Selim ***
 */
public class ControleurAlgo {

    private FenetreAlgoVue vue;
    private ListeDeLieux liste;
    private Map<String, FenetreAlgoVue.ResultatAlgorithme> resultats;

    private static final String[] ALGORITHMES = {
        "glouton", "insertion", "aleatoire", "meilleuralgo"
    };

    /**
     * Constructeur du contrôleur d'algorithmes
     *
     * @param liste La liste des lieux sur laquelle appliquer les algorithmes
     * @param vue La vue de la fenêtre des algorithmes
     */
    public ControleurAlgo(ListeDeLieux liste, FenetreAlgoVue vue) {
        this.liste = liste;
        this.resultats = new HashMap<>();
        this.vue = vue;
    }

    /**
     * Lance tous les algorithmes disponibles de manière asynchrone. Met à jour
     * l'affichage une fois tous les calculs terminés.
     */
    public void lancerTousLesAlgorithmes() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (String algo : ALGORITHMES) {
                    executerAlgorithme(algo);
                }
                return null;
            }

            @Override
            protected void done() {
                vue.mettreAJourAffichage(resultats);
                vue.mettreAJourMeilleur(resultats);
            }
        }.execute();
    }

    /**
     * Lance un algorithme spécifique de manière asynchrone (en parallèle)
     *
     * @param nomAlgo Le nom de l'algorithme à exécuter
     */
    public void lancerAlgorithme(String nomAlgo) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                executerAlgorithme(nomAlgo);
                return null;
            }

            @Override
            protected void done() {
                vue.mettreAJourAffichage(resultats);
                vue.mettreAJourMeilleur(resultats);
            }
        }.execute();
    }

    /**
     * Exécute un algorithme et stocke son résultat. Calcule le circuit optimal
     * et la distance totale.
     *
     * @param nomAlgorithme Le nom de l'algorithme à exécuter
     */
    private void executerAlgorithme(String nomAlgorithme) {
        List<Lieu> circuit = ModeleAlgorithme.testerTousLesPointsDeDepart(
                liste.getListeDesLieux(), liste, nomAlgorithme);
        double distance = ModeleAlgorithme.calculerDistanceTotale(circuit, liste);

        FenetreAlgoVue.ResultatAlgorithme resultat = new FenetreAlgoVue.ResultatAlgorithme(nomAlgorithme, circuit, distance);
        resultats.put(nomAlgorithme, resultat);
    }

    /**
     * Efface tous les résultats stockés et vide l'affichage.
     */
    public void effacerResultats() {
        resultats.clear();
        vue.viderResultats();
    }

    /**
     * Supprime le résultat de l'algorithme en parametre
     *
     * @param nomAlgo Le nom de l'algorithme dont supprimer le résultat
     */
    public void fermerResultat(String nomAlgo) {
        resultats.remove(nomAlgo);
        vue.mettreAJourAffichage(resultats);
        vue.mettreAJourMeilleur(resultats);
    }

    /**
     * Utilise le résultat d'un algorithme pour tracer le circuit dans la
     * fenêtre principale. Cela ferme la fenêtre des algorithmes
     *
     * @param nomAlgo Le nom de l'algorithme dont utiliser le résultat
     */
    public void utiliserAlgorithme(String nomAlgo) {
        FenetreAlgoVue.ResultatAlgorithme resultat = resultats.get(nomAlgo);
        if (resultat != null) {
            for (java.awt.Window window : java.awt.Window.getWindows()) {
                if (window instanceof FenetreProgrammeVue && window.isDisplayable()) {
                    FenetreProgrammeVue fenetrePrincipale = (FenetreProgrammeVue) window;
                    fenetrePrincipale.tracerCircuit(resultat.circuit);
                    fenetrePrincipale.afficherResultat(resultat, nomAlgo.toLowerCase());
                    break;
                }
            }
            vue.dispose();
        } else {
            vue.afficherMessage("Erreur : Aucun résultat trouvé pour l'algorithme " + nomAlgo);
        }
    }

    /**
     * Sauvegarde les résultats des algorithmes dans un fichier voyage.txt dans
     * le dossier groupe_7_bis
     */
    public void sauvegarderResultats() {
        if (resultats.isEmpty()) {
            vue.afficherMessage("Aucun résultat à sauvegarder. Veuillez d'abord exécuter un algorithme.");
            return;
        }

        // Obtenir le prochain numéro de voyage
        int numeroVoyage = obtenirProchainNumeroVoyage();
        String nomFichier = "voyage" + numeroVoyage + ".txt";

        // initialiser les distances
        double distanceGlouton = -1;
        double distanceInsertion = -1;
        double distanceMeilleurAlgo = -1;

        // Récupérer les distances pour tous les algorithmes
        for (Map.Entry<String, FenetreAlgoVue.ResultatAlgorithme> entry : resultats.entrySet()) {
            String algoNom = entry.getKey().toLowerCase();
            double distance = entry.getValue().getDistance();

            switch (algoNom) {
                case "glouton" ->
                    distanceGlouton = distance;
                case "insertion" ->
                    distanceInsertion = distance;
                case "meilleuralgo" ->
                    distanceMeilleurAlgo = distance;
            }
        }

        // Calculer les distances manquantes
        if (distanceGlouton == -1) {
            List<Lieu> circuitGlouton = ModeleAlgorithme.testerTousLesPointsDeDepart(
                    liste.getListeDesLieux(), liste, "glouton");
            distanceGlouton = ModeleAlgorithme.calculerDistanceTotale(circuitGlouton, liste);
        }

        if (distanceInsertion == -1) {
            List<Lieu> circuitInsertion = ModeleAlgorithme.testerTousLesPointsDeDepart(
                    liste.getListeDesLieux(), liste, "insertion");
            distanceInsertion = ModeleAlgorithme.calculerDistanceTotale(circuitInsertion, liste);
        }

        if (distanceMeilleurAlgo == -1) {
            List<Lieu> circuitMeilleurAlgo = ModeleAlgorithme.testerTousLesPointsDeDepart(
                    liste.getListeDesLieux(), liste, "meilleurAlgo");
            distanceMeilleurAlgo = ModeleAlgorithme.calculerDistanceTotale(circuitMeilleurAlgo, liste);
        }

        // on cherche le meilleur résultat (distance minimale)
        FenetreAlgoVue.ResultatAlgorithme meilleurResultat = null;
        double meilleurDistance = Double.MAX_VALUE;

        if (distanceGlouton < meilleurDistance) {
            meilleurDistance = distanceGlouton;
            if (resultats.containsKey("glouton")) {
                meilleurResultat = resultats.get("glouton");
            } else {
                List<Lieu> circuitGlouton = ModeleAlgorithme.testerTousLesPointsDeDepart(
                        liste.getListeDesLieux(), liste, "glouton");
                meilleurResultat = new FenetreAlgoVue.ResultatAlgorithme("glouton", circuitGlouton, distanceGlouton);
            }
        }

        if (distanceInsertion < meilleurDistance) {
            meilleurDistance = distanceInsertion;
            if (resultats.containsKey("insertion")) {
                meilleurResultat = resultats.get("insertion");
            } else {
                List<Lieu> circuitInsertion = ModeleAlgorithme.testerTousLesPointsDeDepart(
                        liste.getListeDesLieux(), liste, "insertion");
                meilleurResultat = new FenetreAlgoVue.ResultatAlgorithme("insertion", circuitInsertion, distanceInsertion);
            }
        }

        if (distanceMeilleurAlgo < meilleurDistance) {
            meilleurDistance = distanceMeilleurAlgo;
            if (resultats.containsKey("meilleuralgo")) {
                meilleurResultat = resultats.get("meilleuralgo");
            } else {
                List<Lieu> circuitMeilleurAlgo = ModeleAlgorithme.testerTousLesPointsDeDepart(
                        liste.getListeDesLieux(), liste, "meilleurAlgo");
                meilleurResultat = new FenetreAlgoVue.ResultatAlgorithme("meilleuralgo", circuitMeilleurAlgo, distanceMeilleurAlgo);
            }
        }

        // Vérifier qu'on a bien trouvé un meilleur résultat
        if (meilleurResultat != null) {
            // Appeler la méthode sauvegarder avec tous les paramètres nécessaires
            ModeleAlgorithme.sauvegarder(meilleurResultat.circuit, liste, nomFichier,
                    distanceGlouton, distanceInsertion, distanceMeilleurAlgo);
            vue.afficherMessage("Résultats sauvegardés dans le fichier : " + nomFichier);
        } else {
            vue.afficherMessage("Erreur : Impossible de déterminer le meilleur résultat.");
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
