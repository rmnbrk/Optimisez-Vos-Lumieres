package optimisez_vos_lumieres.Vue;

import optimisez_vos_lumieres.Modele.*;
import optimisez_vos_lumieres.Controleur.ControleurAlgo;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JOptionPane;

/**
 * Fenêtre principale pour l'interface des algorithmes Permet de lancer
 * différent algorithmes et d'afficher/enregistrer les résultats
 *
 * @auteur : Ahmet-Selim ***
 */
public class FenetreAlgoVue extends JFrame {

    private ListeDeLieux liste;
    private Map<String, ResultatAlgorithme> resultats;
    private JPanel panneauResultats;
    private JLabel labelMeilleur;
    private ControleurAlgo controleur;

    private static final String[] ALGORITHMES = {
        "glouton", "insertion", "aleatoire", "meilleuralgo"
    };

    private static final String[] NOMS_AFFICHAGE = {
        "Glouton", "Insertion", "Aléatoire", "Meilleur Algorithme"
    };

    /**
     * Constructeur de la fenêtre des algorithmes Initialise l'interface
     * graphique et les composants nécessaires
     *
     * @param liste La liste des lieux à optimiser
     */
    public FenetreAlgoVue(ListeDeLieux liste) {
        super("Optimisez vos lumières - Algorithmes");
        this.liste = liste;
        this.resultats = new HashMap<>();
        this.controleur = new ControleurAlgo(liste, this);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        initComposants();
        setVisible(true);
    }

    /**
     * Initialise tous les composants graphiques de la fenêtre Configure la
     * disposition et les événements des boutons
     */
    private void initComposants() {
        JPanel panneauPrincipal = new JPanel(new BorderLayout());

        // Zone de résultat (gauche)
        JPanel panneauCentre = new JPanel(new BorderLayout());
        panneauCentre.setPreferredSize(new Dimension(500, 500));

        // Zone scrollable pour les résultat (petit panneau)
        panneauResultats = new JPanel();
        panneauResultats.setLayout(new GridBagLayout());

        JScrollPane scrollResultats = new JScrollPane(panneauResultats);
        panneauCentre.add(scrollResultats, BorderLayout.CENTER);

        // label meilleur résultat en bas
        JPanel panneauMeilleur = new JPanel();
        JLabel labelTexte = new JLabel("Meilleur algorithme : ");
        labelMeilleur = new JLabel("Aucun algorithme exécuté");
        panneauMeilleur.add(labelTexte);
        panneauMeilleur.add(labelMeilleur);
        panneauCentre.add(panneauMeilleur, BorderLayout.SOUTH);

        // Panneau de commande (droite)
        JPanel panneauCommandes = new JPanel(new GridBagLayout());
        panneauCommandes.setPreferredSize(new Dimension(300, 500));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(15, 20, 15, 20);
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTH;

        // Bouton
        gc.gridy = 0;
        JButton boutonTous = new JButton("Lancer tous les algorithmes");
        boutonTous.addActionListener(e -> controleur.lancerTousLesAlgorithmes());
        panneauCommandes.add(boutonTous, gc);

        for (int i = 0; i < ALGORITHMES.length; i++) {
            gc.gridy++;
            JButton bouton = new JButton(NOMS_AFFICHAGE[i]);
            final String nomAlgo = ALGORITHMES[i];
            bouton.addActionListener(e -> controleur.lancerAlgorithme(nomAlgo));
            panneauCommandes.add(bouton, gc);
        }

        gc.gridy++;
        gc.insets = new Insets(25, 20, 10, 20);
        JButton boutonSauvegarder = new JButton("Sauvegarder les résultats");
        boutonSauvegarder.addActionListener(e -> controleur.sauvegarderResultats());
        panneauCommandes.add(boutonSauvegarder, gc);

        gc.gridy++;
        gc.insets = new Insets(10, 20, 10, 20);
        JButton boutonEffacer = new JButton("Effacer les résultats");
        boutonEffacer.addActionListener(e -> controleur.effacerResultats());
        panneauCommandes.add(boutonEffacer, gc);

        gc.gridy++;
        gc.insets = new Insets(10, 20, 15, 20);
        JButton boutonFermer = new JButton("Fermer la fenêtre");
        boutonFermer.addActionListener(e -> dispose());
        panneauCommandes.add(boutonFermer, gc);

        panneauPrincipal.add(panneauCentre, BorderLayout.WEST);
        panneauPrincipal.add(panneauCommandes, BorderLayout.EAST);

        this.setContentPane(panneauPrincipal);
    }

    /**
     * Crée un panneau d'affichage pour un résultat d'algorithme Inclut le nom,
     * la distance, le chemin et les boutons d'action
     *
     * @param nomAffichage Le nom à afficher pour l'algorithme
     * @param nomAlgo Le nom technique de l'algorithme
     * @param resultat Le résultat de l'algorithme à afficher
     * @return Le panneau configuré pour ce résultat
     */
    private JPanel creerPanneauResultat(String nomAffichage, String nomAlgo, ResultatAlgorithme resultat) {
        JPanel panneau = new JPanel(new BorderLayout());

        // Entête avec nom et distance
        JPanel panneauInfo = new JPanel(new BorderLayout());

        JLabel labelNom = new JLabel(nomAffichage);
        panneauInfo.add(labelNom, BorderLayout.WEST);

        JLabel labelDistance = new JLabel("Distance: " + String.format("%.2f", resultat.distance));
        panneauInfo.add(labelDistance, BorderLayout.CENTER);

        // Panneau et boutons
        JPanel panneauBoutons = new JPanel();

        JButton boutonUtiliser = new JButton("Utiliser Algorithme");
        boutonUtiliser.addActionListener(e -> utiliserAlgorithme(nomAlgo));
        panneauBoutons.add(boutonUtiliser);

        JButton boutonSupprimer = new JButton("X");
        boutonSupprimer.addActionListener(e -> controleur.fermerResultat(nomAlgo));
        panneauBoutons.add(boutonSupprimer);

        panneauInfo.add(panneauBoutons, BorderLayout.EAST);

        panneau.add(panneauInfo, BorderLayout.NORTH);

        // Zone du chemin avec scroll horizontal
        JTextArea texteChemin = new JTextArea(2, 40);
        texteChemin.setEditable(false);
        texteChemin.setLineWrap(false); // desactive le retour à la ligne automatique

        StringBuilder cheminTexte = new StringBuilder();
        for (int i = 0; i < resultat.circuit.size(); i++) {
            cheminTexte.append(resultat.circuit.get(i).getId());
            if (i < resultat.circuit.size() - 1) {
                cheminTexte.append(" → ");
            }
        }
        if (!resultat.circuit.isEmpty()) {
            cheminTexte.append(" → ").append(resultat.circuit.get(0).getId());
        }

        texteChemin.setText(cheminTexte.toString());

        JScrollPane scrollChemin = new JScrollPane(texteChemin);
        scrollChemin.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        panneau.add(scrollChemin, BorderLayout.CENTER);

        return panneau;
    }

    /**
     * Demande au contrôleur d'utiliser l'algorithme spécifié
     *
     * @param nomAlgo Le nom de l'algorithme à utiliser
     */
    private void utiliserAlgorithme(String nomAlgo) {
        controleur.utiliserAlgorithme(nomAlgo);
    }

    /**
     * Convertit le nom technique d'un algorithme en nom d'affichage
     *
     * @param nomAlgo Le nom technique de l'algorithme
     * @return Le nom d'affichage correspondant
     */
    private String getNomAffichage(String nomAlgo) {
        for (int i = 0; i < ALGORITHMES.length; i++) {
            if (ALGORITHMES[i].equals(nomAlgo)) {
                return NOMS_AFFICHAGE[i];
            }
        }
        return nomAlgo;
    }

    /**
     * Met à jour l'affichage des résultats dans l'interface
     *
     * @param resultats La map des résultats à afficher
     */
    public void mettreAJourAffichage(Map<String, ResultatAlgorithme> resultats) {
        panneauResultats.removeAll();

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.insets = new Insets(5, 10, 5, 10);

        for (String nomAlgo : resultats.keySet()) {
            ResultatAlgorithme resultat = resultats.get(nomAlgo);
            String nomAffichage = getNomAffichage(nomAlgo);
            JPanel panneauResultat = creerPanneauResultat(nomAffichage, nomAlgo, resultat);
            panneauResultats.add(panneauResultat, gc);
            gc.gridy++;
        }

        gc.weighty = 1.0;
        panneauResultats.add(new JPanel(), gc);        // panneau vide pour monter le reste en haut

        panneauResultats.revalidate();
        panneauResultats.repaint();
    }

    /**
     * Met à jour l'affichage du meilleur algorithme Détermine quel algorithme a
     * la plus petite distance
     *
     * @param resultats La map des résultats à comparer
     */
    public void mettreAJourMeilleur(Map<String, ResultatAlgorithme> resultats) {
        if (resultats.isEmpty()) {
            labelMeilleur.setText("Aucun algorithme exécuté");
            return;
        }

        ResultatAlgorithme meilleur = null;
        String nomMeilleur = "";

        for (String nomAlgo : resultats.keySet()) {
            ResultatAlgorithme resultat = resultats.get(nomAlgo);
            if (meilleur == null || resultat.distance < meilleur.distance) {
                meilleur = resultat;
                nomMeilleur = getNomAffichage(nomAlgo);
            }
        }

        if (meilleur != null) {
            labelMeilleur.setText(nomMeilleur + " (Distance : " + String.format("%.2f", meilleur.distance) + ")");
        }
    }

    /**
     * Met à jour l'affichage avec les résultats actuels
     */
    public void mettreAJourAffichage() {
        mettreAJourAffichage(this.resultats);
    }

    /**
     * Met à jour l'affichage du meilleur résultat
     */
    public void mettreAJourMeilleurResultat() {
        mettreAJourMeilleur(this.resultats);
    }

    /**
     * Affiche un message
     *
     * @param message Le message à afficher
     */
    public void afficherMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    /**
     * Vide tous les résultats et remet l'interface à zéro
     */
    public void viderResultats() {
        resultats.clear();
        panneauResultats.removeAll();
        panneauResultats.revalidate();
        panneauResultats.repaint();
        labelMeilleur.setText("Aucun algorithme exécuté");
    }

    /**
     * Définit la map des résultats
     *
     * @param resultats La nouvelle map de résultats
     */
    public void setResultats(Map<String, ResultatAlgorithme> resultats) {
        this.resultats = resultats;
    }

    /**
     * Classe interne qui stock les résultats d'un algo (sous forme nom,circuit
     * et distance)
     */
    public static class ResultatAlgorithme {

        String nomAlgorithme;
        public List<Lieu> circuit;
        public double distance;

        /**
         * Constructeur d'un résultat d'algorithme
         *
         * @param nomAlgorithme Le nom de l'algorithme
         * @param circuit La liste des lieux dans l'ordre du circuit
         * @param distance La distance totale du circuit
         */
        public ResultatAlgorithme(String nomAlgorithme, List<Lieu> circuit, double distance) {
            this.nomAlgorithme = nomAlgorithme;
            this.circuit = new ArrayList<>(circuit);
            this.distance = distance;
        }

        /**
         * Retourne la distance totale du circuit
         *
         * @return La distance totale
         */
        public double getDistance() {
            return distance;
        }

        /**
         * Retourne le nom de l'algorithme
         *
         * @return Le nom de l'algorithme
         */
        public String getNomAlgorithme() {
            return nomAlgorithme;
        }
    }
}
