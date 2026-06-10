package optimisez_vos_lumieres.Controleur;

import optimisez_vos_lumieres.Vue.FenetreMenuVue;
import optimisez_vos_lumieres.Vue.FenetreProgrammeVue;
import optimisez_vos_lumieres.Modele.*;
import java.io.File;
import javax.swing.JLabel;
import javax.swing.JFileChooser;

/**
 * Contrôleur pour la fenêtre principale du menu Gère les interactions entre la
 * vu du menu et le modèle notamment la navigation et le traitement des données
 *
 * @auteur : Romane ***
 */
public class ControleurMenu {

    private FenetreMenuVue vue;
    private ModeleMenu modele;

    /**
     * Constructeur du contrôleur de menu Initialise la vue et le modèle
     * associés
     *
     * @param vue La vue du menu à contrôler
     */
    public ControleurMenu(FenetreMenuVue vue) {
        this.vue = vue;
        this.modele = new ModeleMenu();
    }

    // === MÉTHODES DE NAVIGATION ===
    /**
     * Affiche la vue de génération aléatoire de lieux
     */
    public void afficherVueGenerationAleatoire() {
        vue.afficherVueGenerationAleatoire();
    }

    /**
     * Affiche la vue de sélection de fichier
     */
    public void afficherVueSelectionFichier() {
        vue.afficherVueSelectionFichier();
    }

    /**
     * Retourne à la vue d'accueil du menu principal
     */
    public void retournerAccueil() {
        vue.retournerAccueil();
    }

    // === MÉTHODES DE TRAITEMENT ===
    /**
     * Traite la génération aléatoire de lieux Vérifie la validité du nombre
     * saisi et génère une liste de lieux aléatoires
     *
     * @param texteSaisie Le texte contenant le nombre de lieux à générer
     * @param modeDistanceGeographique True pour des distances géographiques et
     * false pour euclidiennes
     */
    public void traiterGenerationAleatoire(String texteSaisie, boolean modeDistanceGeographique) {
        try {
            int nbLieux = Integer.parseInt(texteSaisie);
            if (nbLieux <= 1) {
                throw new NumberFormatException("Le nombre doit être strictement positif");
            }

            modele.setTypeLieux(modeDistanceGeographique ? "GEO" : "EUC_2D");

            optimisez_vos_lumieres.Modele.ListeDeLieux liste = modele.genererListeAleatoire(nbLieux);

            new FenetreProgrammeVue(liste);
            vue.dispose();
        } catch (NumberFormatException ex) {
            vue.afficherErreur("Erreur : Veuillez entrer un entier positif et supérieur à 1.");
        }
    }

    /**
     * Traite la sélection d'un fichier via un sélecteur de fichiers Ouvre une
     * fenetre pour choisir un fichier .txt contenant des lieux
     *
     * @param labelErreur Le label pour afficher les messages d'erreur
     */
    public void traiterSelectionFichier(JLabel labelErreur) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Sélectionnez un fichier texte");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        int resultat = fileChooser.showOpenDialog(null);

        if (resultat == JFileChooser.APPROVE_OPTION) {
            File fichierSelectionne = fileChooser.getSelectedFile();
            String cheminSaisie = fichierSelectionne.getAbsolutePath();

            if (!cheminSaisie.endsWith(".txt")) {
                labelErreur.setText("Erreur : le fichier doit être un .txt");
                return;
            }

            try {
                optimisez_vos_lumieres.Modele.ListeDeLieux liste = modele.chargerListeDepuisFichier(cheminSaisie);
                System.out.println("Type de lieux : " + liste.getTypeDesLieux());
                System.out.println("Nombre de lieux : " + liste.getNombreDeLieux());
                System.out.println(liste.getListeDesLieux());
                labelErreur.setText("Fichier chargé avec succès !");

                new FenetreProgrammeVue(liste);
                vue.dispose();
            } catch (optimisez_vos_lumieres.Modele.FormatFichierException ex) {
                labelErreur.setText("Erreur : " + ex.getMessage());
            }
        }
    }

    /**
     * Traite le chargement d'un fichier à partir d'un chemin saisi Vérifie
     * l'existence et le format du fichier avant de le charger
     *
     * @param labelErreur Le label pour afficher les messages d'erreur
     * @param champchemin Le chemin du fichier saisi par l'utilisateur
     */
    public void traiterCheminFichier(JLabel labelErreur, String champchemin) {

        if (champchemin == null || champchemin.isEmpty()) {
            labelErreur.setText("Erreur : Veuillez saisir un chemin de fichier.");
            return;
        }

        File fichier = new File(champchemin);

        if (!fichier.exists()) {
            labelErreur.setText("Erreur : Le fichier spécifié n'existe pas.");
            return;
        }

        if (!champchemin.endsWith(".txt")) {
            labelErreur.setText("Erreur : Le fichier doit être un .txt");
            return;
        }

        try {

            optimisez_vos_lumieres.Modele.ListeDeLieux liste = modele.chargerListeDepuisFichier(champchemin);
            System.out.println("Type de lieux : " + liste.getTypeDesLieux());
            System.out.println("Nombre de lieux : " + liste.getNombreDeLieux());
            System.out.println(liste.getListeDesLieux());

            labelErreur.setText("Fichier chargé avec succès !");

            new FenetreProgrammeVue(liste);
            vue.dispose();
        } catch (optimisez_vos_lumieres.Modele.FormatFichierException ex) {
            labelErreur.setText("Erreur : " + ex.getMessage());
        } catch (Exception ex) {
            labelErreur.setText("Erreur : Un problème est survenu lors du chargement du fichier.");
        }
    }

}
