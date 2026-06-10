package optimisez_vos_lumieres.Vue;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import optimisez_vos_lumieres.Controleur.ControleurMenu;

/**
 * Fenêtre d'accueil de l'application
 *
 * Cette classe représente l'interface graphique du menu principal de
 * l'application Elle permet à l'utilisateur de choisir entre générer une liste
 * de lieux aléatoires ou récupérer une liste depuis un fichier
 *
 * @author Romane ***, Ahmet-Selim ***
 */
public class FenetreMenuVue extends JFrame {

    private final JLabel texteBienvenue = new JLabel("Bienvenue sur l'interface 'Optimisez vos lumières !'");
    private final JLabel demandeChoix = new JLabel("Faites votre choix : ");
    private final JButton boutonGenererListeLieuxAlea = new JButton("Générer une liste de lieux aléatoires.");
    private final JButton boutonRecupererListeLieux = new JButton("Récupérer une liste de lieux depuis un fichier.");

    private final Font titreFont = new Font("SansSerif", Font.BOLD, 28);
    private final Font labelFont = new Font("SansSerif", Font.PLAIN, 20);
    private final Font boutonFont = new Font("SansSerif", Font.PLAIN, 18);
    private final Font textfieldFont = new Font("SansSerif", Font.PLAIN, 18);

    private final Dimension TAILLE_PANNEAU = new Dimension(800, 600);
    private final Dimension TAILLE_BOUTON_PRINCIPAL = new Dimension(400, 50);
    private final Dimension TAILLE_BOUTON_RETOUR = new Dimension(200, 30);
    private final Dimension TAILLE_BOUTON_VALIDER = new Dimension(250, 50);
    private final Dimension TAILLE_BOUTON_FICHIER = new Dimension(200, 50);
    private final Dimension TAILLE_LABEL_INSTRUCTION = new Dimension(600, 50);
    private final Dimension TAILLE_TEXTFIELD_CHEMIN = new Dimension(300, 30);

    private final Insets MARGES_COMPOSANTS = new Insets(5, 5, 5, 5);

    private boolean modeNouveauActif = false;
    private boolean modeOuvrirActif = false;

    private ControleurMenu controleur;

    private JPanel panneau;
    private GridBagConstraints gc;

    /**
     * Constructeur de la fenêtre principale du menu Initialise tous les
     * composants graphiques et configure l'interface
     */
    public FenetreMenuVue() {
        super("Menu principal");
        this.controleur = new ControleurMenu(this);
        this.initialiserFenetre();
        this.initComposants();
        this.createMenuBar();
        this.finaliserFenetre();
    }

    /**
     * Initialise les paramètres de base de la fenêtre Configure la fermeture
     * par défaut et centre la fenêtre
     */
    private void initialiserFenetre() {
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
    }

    /**
     * Finalise la configuration de la fenêtre Met la fenêtre en plein écran et
     * la rend visible
     */
    private void finaliserFenetre() {
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        this.setVisible(true);
    }

    /**
     * Initialise tous les composants graphiques de la fenêtr Configure le
     * panneau, les composants et ajoute les écouteurs d'événements
     */
    public void initComposants() {
        this.configurerPanneau();
        this.configurerComposants();
        this.ajouterComposantsAccueil();
        this.configurerEcouteursAccueil();
        this.setContentPane(panneau);
        this.pack();
    }

    /**
     * Configure le panneau principal avec son layout et ses contraintes
     * GridBagLayout pour l'organisation des composants
     */
    private void configurerPanneau() {
        panneau = new JPanel();
        panneau.setPreferredSize(TAILLE_PANNEAU);
        panneau.setLayout(new GridBagLayout());

        gc = new GridBagConstraints();
        gc.insets = MARGES_COMPOSANTS;
        gc.gridy = 0;
    }

    /**
     * Configure l'apparence des composants graphiques Définit les polices
     * tailles et alignements
     */
    private void configurerComposants() {

        texteBienvenue.setFont(titreFont);
        demandeChoix.setFont(labelFont);
        boutonGenererListeLieuxAlea.setFont(boutonFont);
        boutonRecupererListeLieux.setFont(boutonFont);

        boutonGenererListeLieuxAlea.setPreferredSize(TAILLE_BOUTON_PRINCIPAL);
        boutonRecupererListeLieux.setPreferredSize(TAILLE_BOUTON_PRINCIPAL);

        texteBienvenue.setHorizontalAlignment(JLabel.CENTER);
        demandeChoix.setHorizontalAlignment(JLabel.CENTER);
    }

    /**
     * Ajoute les composants de l'écran d'accueil au panneau principal Organise
     * les éléments selon la grille définie
     */
    private void ajouterComposantsAccueil() {
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        panneau.add(texteBienvenue, gc);

        gc.gridy++;
        panneau.add(demandeChoix, gc);

        gc.fill = GridBagConstraints.NONE;
        gc.weightx = 0;
        gc.gridy++;
        panneau.add(boutonGenererListeLieuxAlea, gc);

        gc.gridy++;
        panneau.add(boutonRecupererListeLieux, gc);
    }

    /**
     * Configure les écouteurs d'événements pour les boutons Relie les boutons
     * au contrôleur
     */
    private void configurerEcouteursAccueil() {
        boutonGenererListeLieuxAlea.addActionListener(e -> controleur.afficherVueGenerationAleatoire());
        boutonRecupererListeLieux.addActionListener(e -> controleur.afficherVueSelectionFichier());
    }

    /**
     * Affiche la vue de génération aléatoire de lieux Permet à l'utilisateur de
     * spécifier le nombre de lieux et le type de distance
     */
    public void afficherVueGenerationAleatoire() {
        panneau.removeAll();

        JButton boutonRetour = creerBoutonRetour();
        JLabel combienDeLieux = new JLabel("Combien de lieux voulez-vous pour la liste aléatoire ?");
        combienDeLieux.setFont(labelFont);
        combienDeLieux.setHorizontalAlignment(JLabel.CENTER);

        JLabel labelTypeDistance = new JLabel("Type de distance à utiliser :");
        labelTypeDistance.setFont(labelFont);
        labelTypeDistance.setHorizontalAlignment(JLabel.CENTER);

        JRadioButton radioGeographique = new JRadioButton("Distance géographique", true);
        radioGeographique.setFont(new Font("SansSerif", Font.PLAIN, 16));
        radioGeographique.setHorizontalAlignment(JRadioButton.CENTER);

        JRadioButton radioEuclidienne = new JRadioButton("Distance euclidienne", false);
        radioEuclidienne.setFont(new Font("SansSerif", Font.PLAIN, 16));
        radioEuclidienne.setHorizontalAlignment(JRadioButton.CENTER);

        ButtonGroup groupeDistance = new ButtonGroup();
        groupeDistance.add(radioGeographique);
        groupeDistance.add(radioEuclidienne);

        JTextField champNbLieux = new JTextField(10);
        champNbLieux.setFont(labelFont);

        JButton boutonValider = new JButton("Valider");
        boutonValider.setFont(boutonFont);
        boutonValider.setPreferredSize(TAILLE_BOUTON_VALIDER);

        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.gridy++;
        panneau.add(combienDeLieux, gc);

        gc.gridy++;
        panneau.add(labelTypeDistance, gc);

        gc.gridy++;
        panneau.add(radioGeographique, gc);

        gc.gridy++;
        panneau.add(radioEuclidienne, gc);

        gc.fill = GridBagConstraints.NONE;
        gc.weightx = 1.0;
        gc.gridy++;
        panneau.add(champNbLieux, gc);

        gc.weightx = 0;
        gc.gridy++;
        panneau.add(boutonValider, gc);

        gc.gridy++;
        panneau.add(boutonRetour, gc);

        panneau.revalidate();
        panneau.repaint();

        boutonValider.addActionListener(e -> controleur.traiterGenerationAleatoire(
                champNbLieux.getText(),
                radioGeographique.isSelected()
        ));
    }

    /**
     * Affiche la vue de sélection de fichier Permet à l'utilisateur de choisir
     * un fichier ou saisir le chemin
     */
    public void afficherVueSelectionFichier() {
        panneau.removeAll();

        JButton boutonRetour = creerBoutonRetour();

        JLabel instruction = new JLabel("Veuillez sélectionner un fichier .txt contenant la liste des lieux ou saisir son chemin :");
        instruction.setFont(labelFont);
        instruction.setPreferredSize(TAILLE_LABEL_INSTRUCTION);
        instruction.setHorizontalAlignment(JLabel.CENTER);

        JButton boutonChoisirFichier = new JButton("Choisir un fichier");
        boutonChoisirFichier.setFont(boutonFont);
        boutonChoisirFichier.setPreferredSize(TAILLE_BOUTON_FICHIER);

        JTextField champChemin = new JTextField();
        champChemin.setFont(textfieldFont);
        champChemin.setPreferredSize(TAILLE_TEXTFIELD_CHEMIN);

        JButton boutonValiderChemin = new JButton("Valider");
        boutonValiderChemin.setFont(boutonFont);
        boutonValiderChemin.setPreferredSize(TAILLE_BOUTON_VALIDER);

        JLabel labelErreur = new JLabel("");
        labelErreur.setHorizontalAlignment(JLabel.CENTER);

        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.gridy++;
        panneau.add(instruction, gc);

        gc.fill = GridBagConstraints.NONE;
        gc.weightx = 0;
        gc.gridy++;
        panneau.add(boutonChoisirFichier, gc);

        gc.weightx = 1.0;
        gc.gridy++;
        panneau.add(champChemin, gc);

        gc.weightx = 0;
        gc.gridy++;
        panneau.add(boutonValiderChemin, gc);

        gc.weightx = 1.0;
        gc.gridy++;
        panneau.add(labelErreur, gc);

        gc.weightx = 0;
        gc.gridy++;
        panneau.add(boutonRetour, gc);

        panneau.revalidate();
        panneau.repaint();

        boutonValiderChemin.addActionListener(e -> controleur.traiterCheminFichier(labelErreur, champChemin.getText()));
        boutonChoisirFichier.addActionListener(e -> controleur.traiterSelectionFichier(labelErreur));
    }

    /**
     * Bouton de retour vers l'accueil
     *
     * @return JButton Le bouton de retour configuré
     */
    private JButton creerBoutonRetour() {
        JButton boutonRetour = new JButton("Retour");
        boutonRetour.setFont(boutonFont);
        boutonRetour.setPreferredSize(TAILLE_BOUTON_RETOUR);
        boutonRetour.addActionListener(e -> controleur.retournerAccueil());
        return boutonRetour;
    }

    /**
     * Retourne à l'écran d'accueil principal Remet à zéro l'interface et
     * réaffiche les composants d'accueil
     */
    public void retournerAccueil() {
        panneau.removeAll();
        gc.gridy = 0;
        gc.fill = GridBagConstraints.NONE;
        gc.weightx = 0;
        this.ajouterComposantsAccueil();
        panneau.revalidate();
        panneau.repaint();
        modeNouveauActif = false;
        modeOuvrirActif = false;
    }

    /**
     * Affiche un message d'erreur
     *
     * @param message Le message d'erreur à afficher
     */
    public void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    /**
     * Affiche la vue de lieux aléa Active le mode nouveau si il n'est pas déjà
     * actif
     */
    private void afficherVueNouveau() {
        if (!modeNouveauActif) {
            panneau.removeAll();
            modeNouveauActif = true;
            modeOuvrirActif = false;
            controleur.afficherVueGenerationAleatoire();
        }
    }

    /**
     * Affiche la vue d'ouverture d'un fichier existant Active le mode ouverture
     * si il n'est pas déjà actif
     */
    private void afficherVueOuvrir() {
        if (!modeOuvrirActif) {
            panneau.removeAll();
            modeNouveauActif = false;
            modeOuvrirActif = true;
            controleur.afficherVueSelectionFichier();
        }
    }

    /**
     * Crée et configure la barre de menu principale Ajoute les menus Fichier et
     * Aide à la fenêtre
     */
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        menuBar.add(creerMenuFichier());
        menuBar.add(creerMenuAide());

        setJMenuBar(menuBar);
    }

    /**
     * Crée le menu Fichier avec ses options
     *
     * @return JMenu Le menu Fichier configuré
     */
    private JMenu creerMenuFichier() {
        JMenu menuFichier = new JMenu("Fichier");

        JMenuItem itemNouveau = new JMenuItem("Nouveau");
        itemNouveau.addActionListener(e -> afficherVueNouveau());

        JMenuItem itemOuvrir = new JMenuItem("Ouvrir");
        itemOuvrir.addActionListener(e -> afficherVueOuvrir());

        JMenuItem itemQuitter = new JMenuItem("Quitter");
        itemQuitter.addActionListener(e -> System.exit(0));

        menuFichier.add(itemNouveau);
        menuFichier.add(itemOuvrir);
        menuFichier.add(itemQuitter);

        return menuFichier;
    }

    /**
     * Crée le menu Aide avec ses options
     *
     * @return JMenu Le menu Aide configuré
     */
    private JMenu creerMenuAide() {
        JMenu menuAide = new JMenu("Aide");

        JMenuItem itemManuel = new JMenuItem("Manuel d'utilisation");
        itemManuel.addActionListener(e -> afficherManuel());

        JMenuItem itemAPropos = new JMenuItem("À propos");
        itemAPropos.addActionListener(e -> afficherAPropos());

        menuAide.add(itemManuel);
        menuAide.add(itemAPropos);

        return menuAide;
    }

    /**
     * Affiche le manuel d'utilisation de l'application
     */
    private void afficherManuel() {
        String message = "Cette application a pour but de calculer et afficher les plus courts chemins entre plusieurs lieux.\n\n"
                + "Au lancement, l'utilisateur peut choisir :\n"
                + "- Générer une liste de lieux aléatoires\n"
                + "- Charger une liste de lieux depuis un fichier\n\n"
                + "Dans les deux cas, une carte avec un panneau de boutons à droite est affichée.\n\n"
                + "Fonctionnalités principales :\n"
                + "- Tracer Chemin : ouvre une fenêtre pour sélectionner les algorithmes.\n"
                + "    ¤ Résultats affichés par algorithme : nom, distance, chemin.\n"
                + "    ¤ Bouton Sauvegarder pour enregistrer les résultats dans des fichiers .txt.\n"
                + "    ¤ Bouton Effacer pour supprimer tous les résultats des algorithmes\n"
                + "    ¤ Bouton Retour pour fermer la fenêtre.\n"
                + "- Voir tous les lieux : affiche une liste des lieux avec ID et coordonnées.\n"
                + "- Afficher les distances : ouvre une matrice des distances entre chaque point.\n"
                + "- Ajouter un lieu : ajoute un lieu en cliquant sur la carte.\n"
                + "- Supprimer un lieu : supprime un lieu sélectionné sur la carte.\n\n"
                + "Un bouton Retour permet de revenir à l'accueil.";

        JOptionPane.showMessageDialog(this, message, "Manuel d'utilisation", JOptionPane.QUESTION_MESSAGE);
    }

    /**
     * Affiche les informations à propos de l'application.
     */
    private void afficherAPropos() {
        String message = "Optimisez vos lumières - Version 1.0\n\n"
                + "Auteur: Romane *** et Ahmet-Selim ***\n\n"
                + "IUT Informatique de la Doua, 43 Boulevard du 11 Novembre 1918, 69100 Villeurbanne Lyon\n\n"
                + "Description: Optimisez vos lumières est une application qui aide à trouver le chemin le plus\n"
                + "court et efficace à parcourir lors de la Fête des Lumières à Lyon, en optimisant les trajets\n"
                + "entre les différents sites de l'événement.\n\n"
                + "Dernière mise à jour le: 22/06/2025";

        JOptionPane.showMessageDialog(this, message, "À propos", JOptionPane.INFORMATION_MESSAGE);
    }
}
