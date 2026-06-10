package optimisez_vos_lumieres.Modele;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Classe regroupant plusieurs algorithmes Implémente les algorithmes : Glouton,
 * Insertion, Aléatoire et un algorithme hybride optimisé (meilleurAlgo) Utilise
 * une matrice de distances pré-calculée pour optimiser les performances
 *
 * @author Ahmet-Selim ***
 */
public class ModeleAlgorithme {

    /**
     * Teste tous les points de départ possibles pour un algorithme donné et
     * retourne le meilleur circuit
     *
     * @param lieux Liste des lieux à visiter
     * @param contexte Contexte contenant la matrice des distances
     * @param nomAlgorithme Nom de l'algorithme à utiliser
     * ("glouton","insertion", "aleatoire", "meilleuralgo")
     * @return Le meilleur circuit trouvé
     */
    public static List<Lieu> testerTousLesPointsDeDepart(List<Lieu> lieux, ListeDeLieux contexte, String nomAlgorithme) {
        double meilleureDistance = Double.MAX_VALUE;
        List<Lieu> meilleurCircuit = null;

        // Hormis pour l'algorithme aléatoire, on teste tous les points de départ
        if (nomAlgorithme.equalsIgnoreCase("aleatoire")) {
            return aleatoire(lieux, contexte);
        }

        for (int i = 0; i < lieux.size(); i++) {
            List<Lieu> nouvelleListe = new ArrayList<>();
            nouvelleListe.add(lieux.get(i));
            for (int j = 0; j < lieux.size(); j++) {
                if (j != i) {
                    nouvelleListe.add(lieux.get(j));
                }
            }

            // Applique l'algorithme correspondant
            List<Lieu> resultat = null;
            if (nomAlgorithme.equalsIgnoreCase("glouton")) {
                resultat = glouton(nouvelleListe, contexte);
            } else if (nomAlgorithme.equalsIgnoreCase("insertion")) {
                resultat = insertion(nouvelleListe, contexte);
            } else if (nomAlgorithme.equalsIgnoreCase("meilleuralgo")) {
                resultat = meilleurAlgo(nouvelleListe, contexte);
            } else {
                System.err.println("Algorithme non reconnu : " + nomAlgorithme);
                return null;
            }

            double distance = calculerDistanceTotale(resultat, contexte);

            // Garde le meilleur
            if (distance < meilleureDistance) {
                meilleureDistance = distance;
                meilleurCircuit = resultat;
            }
        }

        return meilleurCircuit;
    }

    /**
     * Algorithme Glouton À chaque étape on choisit le lieu le plus proche
     * encore non visité
     *
     * @param lieux Liste des lieux à visiter
     * @param contexte Contexte contenant la matrice des distances
     * @return Circuit calculé par l'algorithme glouton
     */
    public static List<Lieu> glouton(List<Lieu> lieux, ListeDeLieux contexte) {
        List<Lieu> reste = new ArrayList<>(lieux);
        List<Lieu> circuit = new ArrayList<>();
        List<Lieu> lieuComplet = contexte.getListeDesLieux(); // Liste complète pour garder les index en memoire

        if (reste.isEmpty()) {
            return circuit;
        }

        Lieu courant = reste.remove(0);
        circuit.add(courant);

        while (!reste.isEmpty()) { // Tant qu'il reste des lieux à visiter
            Lieu plusProche = null;
            double distanceMin = Double.MAX_VALUE;
            int indexCourant = lieuComplet.indexOf(courant);

            // on recherche du lieu le plus proche
            for (Lieu candidat : reste) {
                int indexCandidat = lieuComplet.indexOf(candidat);
                double distance = contexte.getDistance(indexCourant, indexCandidat);

                if (distance < distanceMin) {
                    distanceMin = distance;
                    plusProche = candidat;
                }
            }

            courant = plusProche;
            circuit.add(courant);
            reste.remove(courant);
        }

        return circuit;
    }

    /**
     * Algorithme par insertion Commence par le lieu de départ et son plus
     * proche voisin, puis insère les autres lieux (triés par ID croissant) à la
     * position qui minimise l'augmentation de distance
     *
     * @param lieux Liste des lieux à visiter
     * @param contexte Contexte contenant la matrice des distances
     * @return Circuit calculé par l'algorithme d'insertion
     */
    public static List<Lieu> insertion(List<Lieu> lieux, ListeDeLieux contexte) {

        List<Lieu> lieuComplet = contexte.getListeDesLieux();

        // V1 = premier lieu de la liste(point de départ)
        Lieu v1 = lieux.get(0);

        // Recherche du lieu le plus proche de V1 dans la liste des lieux
        Lieu plusProche = null;
        double distanceMin = Double.MAX_VALUE;
        int indexV1 = lieuComplet.indexOf(v1);

        for (Lieu candidat : lieux) {
            if (candidat.getId() != v1.getId()) {
                int indexCandidat = lieuComplet.indexOf(candidat);
                double distance = contexte.getDistance(indexV1, indexCandidat);
                if (distance < distanceMin) {
                    distanceMin = distance;
                    plusProche = candidat;
                }
            }
        }

        // Création du circuit initial : V1 -> plus proche -> V1
        List<Lieu> circuit = new ArrayList<>();
        circuit.add(v1); // Départ
        if (plusProche != null) {
            circuit.add(plusProche); // Ajout du plus proche
        }
        circuit.add(v1); // Retour à V1

        // Préparation de la liste des lieux restants triés par ID croissant
        List<Lieu> reste = new ArrayList<>();
        for (Lieu lieu : lieux) {
            if (lieu.getId() != v1.getId() && (plusProche == null || lieu.getId() != plusProche.getId())) {
                reste.add(lieu);
            }
        }
        reste.sort(Comparator.comparingInt(Lieu::getId)); // Tri par ID

        // Insertion des lieux restants dans le circuit aux meilleures positions
        for (Lieu prochainLieu : reste) {
            int indexProchain = lieuComplet.indexOf(prochainLieu);

            int meilleurIndex = 1; // Index initial où insérer
            double minAugmentation = Double.MAX_VALUE;

            // Recherche de la meilleure position d'insertion dans le circuit
            for (int i = 1; i < circuit.size(); i++) {
                Lieu precedent = circuit.get(i - 1);
                Lieu suivant = circuit.get(i);

                int indexPrecedent = lieuComplet.indexOf(precedent);
                int indexSuivant = lieuComplet.indexOf(suivant);

                // Calcul du coût actuel et du coût potentiel si le prochain lieu est inséré
                double coutActuel = contexte.getDistance(indexPrecedent, indexSuivant);
                double coutNouveau = contexte.getDistance(indexPrecedent, indexProchain)
                        + contexte.getDistance(indexProchain, indexSuivant);
                double augmentation = coutNouveau - coutActuel;

                // Si l'insertion réduit l'augmentation du coût, c'est la meilleure position
                if (augmentation < minAugmentation) {
                    minAugmentation = augmentation;
                    meilleurIndex = i;
                }
            }

            // Insertion du lieu au meilleur endroi  trouvé
            circuit.add(meilleurIndex, prochainLieu);
        }

        // on enleve le doublon du premier lieu (V1)
        return circuit.subList(0, circuit.size() - 1);
    }

    /**
     * Algorithme aléatoire Choisit un point de départ au hasard puis visite les
     * lieux restants dans un ordre aléatoire
     *
     * @param lieux Liste des lieux à visiter
     * @param contexte Contexte contenant la matrice des distances
     * @return Circuit calculé aléatoirement
     */
    public static List<Lieu> aleatoire(List<Lieu> lieux, ListeDeLieux contexte) {
        if (lieux.isEmpty()) {
            return new ArrayList<>();
        }

        List<Lieu> reste = new ArrayList<>(lieux);
        List<Lieu> circuit = new ArrayList<>();
        Random random = new Random();

        // Point de départ tiré au hasard
        Lieu depart = reste.remove(random.nextInt(reste.size()));
        circuit.add(depart);

        // a chaque itération prend un lieu au hasard parmi ceux non visités
        while (!reste.isEmpty()) {
            Lieu suivant = reste.remove(random.nextInt(reste.size()));
            circuit.add(suivant);
        }

        return circuit;
    }

    /**
     * Algorithme hybride optimisé combinant Glouton, amélioration 2-opt et un
     * seuil Compare les résultats de Glouton et Insertion puis applique
     * l'optimisation 2-opt selon le seuil
     *
     * @param lieux Liste des lieux à visiter
     * @param contexte Contexte contenant la matrice des distances
     * @return Circuit optimisé
     */
    public static List<Lieu> meilleurAlgo(List<Lieu> lieux, ListeDeLieux contexte) {

        // Construire le circuit initial avec Glouton
        List<Lieu> circuit = construireCheminGlouton(lieux, contexte);

        // Calculer la distance de l'algorithme Glouton
        double distanceGlouton = calculerDistanceTotale(circuit, contexte);

        // Appliquer l'algorithme d'insertion et calculer sa distance
        List<Lieu> circuitInsertion = insertion(lieux, contexte);
        double distanceInsertion = calculerDistanceTotale(circuitInsertion, contexte);

        //passe les résultats à la fonction d'amélioration 2-opt
        return ameliorerAvec2Opt(circuit, contexte, distanceGlouton, distanceInsertion);
    }

    /**
     * Construit un circuit initial avec l'algorithme glouton Méthode auxiliaire
     * pour le meilleur algorithme
     *
     * @param lieux Liste des lieux à visiter
     * @param contexte Contexte contenant la matrice des distances
     * @return Circuit initial construit avec l'approche gloutonne
     */
    private static List<Lieu> construireCheminGlouton(List<Lieu> lieux, ListeDeLieux contexte) {
        // stocke l'ordre des lieux
        List<Lieu> circuit = new ArrayList<>();

        // Set pour garder une trace des lieux déjà visités (pas de doublon)
        Set<Lieu> visites = new HashSet<>();

        // Liste des lieux (utilisée pour accéder aux distances)
        List<Lieu> lieuComplet = contexte.getListeDesLieux();

        Lieu courant = lieux.get(0);
        circuit.add(courant);
        visites.add(courant);

        //tant qu'il reste des lieux à visiter
        while (visites.size() < lieux.size()) {
            Lieu plusProche = null;
            double distanceMin = Double.MAX_VALUE;  // Distance minimale, on commence avec une valeur très grande
            int indexCourant = lieuComplet.indexOf(courant);  // Trouver l'indice du lieu courant

            // On parcourt tous les candidats et on cherche le plus proche
            for (Lieu candidat : lieux) {
                if (!visites.contains(candidat)) {   //si le lieu non visité
                    int indexCandidat = lieuComplet.indexOf(candidat);
                    double distance = contexte.getDistance(indexCourant, indexCandidat);

                    if (distance < distanceMin) {
                        distanceMin = distance;
                        plusProche = candidat;
                    }
                }
            }

            // Si un lieu proche a été trouvé, on l'ajoute au circuit
            if (plusProche != null) {
                circuit.add(plusProche);   // Ajouter à la liste du circuit
                visites.add(plusProche);   // Marquer comme visité
                courant = plusProche;      // Le lieu courant devient ce lieu proche
            }
        }

        return circuit;
    }

    /**
     * Améliore un circuit existant avec l'heuristique 2-opt Applique des
     * échanges d'arêtes pour réduire la distance totale
     *
     * @param circuit Circuit à améliorer
     * @param contexte Contexte contenant la matrice des distances
     * @param distanceGlouton Distance obtenue par l'algorithme glouton
     * @param distanceInsertion Distance obtenue par l'algorithme d'insertion
     * @return Circuit amélioré
     */

    private static List<Lieu> ameliorerAvec2Opt(List<Lieu> circuit, ListeDeLieux contexte, double distanceGlouton, double distanceInsertion) {
        List<Lieu> meilleurCircuit = new ArrayList<>(circuit);

        // Liste complète des lieux (pour obtenir les indices et les distances)
        List<Lieu> lieuComplet = contexte.getListeDesLieux();

        boolean amelioration = true;

        // linite d'itérations pour éviter une boucle infini
        int maxIterations = 100;
        int iteration = 0;

        // Déterminer le seuil d'amélioration (basé sur la taille du problème)
        double seuilAmelioration;
        if (lieuComplet.size() <= 100) {
            seuilAmelioration = Math.min(distanceGlouton, distanceInsertion) * 50.0; // Seuil strict pour petits problèmes
        } else {
            seuilAmelioration = Math.min(distanceGlouton, distanceInsertion) * 1.01; // Seuil plus souple pour grands problèmes
        }

        // Tant qu'on peut améliorer et qu'on n'a pas atteint le maximum d'itérations
        while (amelioration && iteration < maxIterations) {
            amelioration = false;
            iteration++;

            // Calcul distance totale du circuit actuel
            double distanceCourante = calculerDistanceTotale(meilleurCircuit, contexte);

            // Si la distance dépasse le seuil d'amélioration, on stop
            if (distanceCourante >= seuilAmelioration) {
                break;
            }

            //applique l'algorithme 2-opt pour ameliorer le circuit
            for (int i = 0; i < meilleurCircuit.size() - 1; i++) {
                for (int j = i + 2; j < meilleurCircuit.size(); j++) {
                    // Eviter de tester les cases qui seraient un  échange entre le premier et le dernier (circuit fermé)
                    if (j == meilleurCircuit.size() - 1 && i == 0) {
                        continue;
                    }

                    // Tester si un échange entre les deux indices peut améliorer la solution
                    if (test2Opt(meilleurCircuit, i, j, contexte, lieuComplet)) {
                        // Si true, effectuer l'échange
                        echange2Opt(meilleurCircuit, i, j);
                        amelioration = true;  // indique qu'une amélioration a eu lieu
                    }
                }
            }
        }
        return meilleurCircuit;
    }

    /**
     * Teste si un échange 2-opt améliore le circuit Compare la distance avant
     * et après l'échange potentiel
     *
     * @param circuit Circuit à tester
     * @param i Premier index de l'échange
     * @param j Second index de l'échange
     * @param contexte Contexte contenant la matrice des distances
     * @param lieuComplet Liste complète des lieux pour les index
     * @return true si l'échange améliore le circuit, false sinon
     */
    private static boolean test2Opt(List<Lieu> circuit, int i, int j, ListeDeLieux contexte, List<Lieu> lieuComplet) {
        Lieu lieu1 = circuit.get(i);
        Lieu lieu2 = circuit.get(i + 1);
        Lieu lieu3 = circuit.get(j);
        Lieu lieu4 = circuit.get((j + 1) % circuit.size()); // % pour gérer le cas du dernier élément (circuit fermé)

        // recuperer indices des lieux dans la liste complète des lieux
        int index1 = lieuComplet.indexOf(lieu1);
        int index2 = lieuComplet.indexOf(lieu2);
        int index3 = lieuComplet.indexOf(lieu3);
        int index4 = lieuComplet.indexOf(lieu4);

        // Calculer la distance actuelle entre les deux segments
        double distanceActuelle = contexte.getDistance(index1, index2) + contexte.getDistance(index3, index4);

        // Calculer la distance après l'échange des segments
        double nouvelleDistance = contexte.getDistance(index1, index3) + contexte.getDistance(index2, index4);

        // Retourner vrai SI l'échange réduit la distance
        return nouvelleDistance < distanceActuelle;
    }

    /**
     * Effectue un échange 2-opt sur le circuit Inverse l'ordre des lieux entre
     * les positions i+1 et j
     *
     * @param circuit Circuit à modifier
     * @param i Premier index de l'échange
     * @param j Second index de l'échange
     */
    private static void echange2Opt(List<Lieu> circuit, int i, int j) {
        int debut = i + 1;
        int fin = j;

        // inversement des lieux entre 'debut' et 'fin' pour améliorer le circuit
        while (debut < fin) {
            Collections.swap(circuit, debut, fin);
            debut++;
            fin--;
        }
    }

    /**
     * Calcule la distance totale d'un circuit en utilisant la matrice de
     * distances Inclut le retour au point de départ
     *
     * @param circuit Circuit dont calculer la distance
     * @param contexte Contexte contenant la matrice des distances
     * @return Distance totale du circuit
     */
    public static double calculerDistanceTotale(List<Lieu> circuit, ListeDeLieux contexte) {
        if (circuit == null || circuit.size() <= 1) {
            return 0;
        }

        List<Lieu> lieuComplet = contexte.getListeDesLieux();
        double distanceTotale = 0;

        // Additionne les distances entre chaque paire de lieux successifs
        for (int i = 0; i < circuit.size() - 1; i++) {
            int index1 = lieuComplet.indexOf(circuit.get(i));
            int index2 = lieuComplet.indexOf(circuit.get(i + 1));
            distanceTotale += contexte.getDistance(index1, index2);
        }

        // Ajoute la distance du dernier lieu au premier pour compléter le circuit
        int indexDernier = lieuComplet.indexOf(circuit.get(circuit.size() - 1));
        int indexPremier = lieuComplet.indexOf(circuit.get(0));
        distanceTotale += contexte.getDistance(indexDernier, indexPremier);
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

}
