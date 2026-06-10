package optimisez_vos_lumieres.Vue;

import optimisez_vos_lumieres.Modele.*;
import optimisez_vos_lumieres.Controleur.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.event.MouseInputListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCenter;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;

/**
 * Fenêtre principale de l'application de gestion des lieux et circuits Affiche
 * une carte géographique ou un repère 2D selon le type de données Permet
 * d'ajouter/supprimer des lieux, calculer des circuits optimaux et visualiser
 * les résultats
 *
 * @author Romane ***
 */
public class FenetreProgrammeVue extends JFrame {

    private optimisez_vos_lumieres.Modele.ListeDeLieux liste;
    private boolean modeSuppression = false;
    private boolean modeAjout = false;
    private List<optimisez_vos_lumieres.Modele.Lieu> circuitATracer = null;
    private HashSet<Waypoint> pointsDesLieux;
    private WaypointPainter<Waypoint> marqueurDesLieux;
    private JPanel panneauCommandesResultat;
    private boolean modeResultat = false;
    private FenetreAlgoVue.ResultatAlgorithme resultatActuel;
    private FenetreAlgoVue fenetreAlgoVue;
    private JPanel panneauBoutons;
    private ControleurProgramme controleur;
    private Map<String, FenetreAlgoVue.ResultatAlgorithme> resultatsStockes;

    /**
     * Constructeur de la fenêtre principale
     *
     * @param liste La liste des lieux à afficher
     */
    public FenetreProgrammeVue(optimisez_vos_lumieres.Modele.ListeDeLieux liste) {
        super("Optimisez vos lumières !");
        this.liste = liste;
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(800, 600);  // largeur/hauteur en px
        this.setLocationRelativeTo(null);
        this.resultatsStockes = new HashMap<>();
        initComposants(liste);
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        this.setVisible(true);
        this.setVisible(true);
    }

    /**
     * Initialise tous les composants graphiques de la fenêtre
     *
     * @param liste La liste des lieux à utiliser
     */
    private void initComposants(optimisez_vos_lumieres.Modele.ListeDeLieux liste) {
        JPanel panneauPrincipal = new JPanel(new BorderLayout());
        JPanel panneauCarte = new JPanel(new BorderLayout());
        ControleurProgramme controleur = new ControleurProgramme(liste, this);
        this.controleur = controleur;

        JPanel panneauBoutons = creerPanneauBoutons(liste); //créer le panneau de boutons (bas)

        panneauCommandesResultat = new JPanel(new BorderLayout());
        panneauCommandesResultat.setPreferredSize(new Dimension(300, 600));
        panneauCommandesResultat.setVisible(false);

        if (liste.getTypeDesLieux().equals("GEO")) {
            afficherLieuxCarte(panneauCarte);
        }

        if (liste.getTypeDesLieux().equals("EUC_2D")) {
            afficherLieuxRepere(panneauCarte);
        }

        panneauPrincipal.add(panneauCarte, BorderLayout.CENTER);
        panneauPrincipal.add(panneauBoutons, BorderLayout.SOUTH);
        this.setContentPane(panneauPrincipal);
        this.pack();
    }

    /**
     * Crée le panneau contenant tous les boutons de contrôle
     *
     * @param liste La liste des lieux
     * @return Le panneau de boutons configuré
     */
    private JPanel creerPanneauBoutons(optimisez_vos_lumieres.Modele.ListeDeLieux liste) {
        JPanel panneauBoutons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 10, 10));
        panneauBoutons.setPreferredSize(new Dimension(800, 60));

        JButton boutonTracerChemin = new JButton("Tracer un chemin");
        boutonTracerChemin.addActionListener(e -> ouvrirFenetreTrouverChemin(liste));
        panneauBoutons.add(boutonTracerChemin);

        JButton boutonListeLieux = new JButton("Voir tous les lieux");
        boutonListeLieux.addActionListener(e -> ouvrirFenetreListeLieux(liste));
        panneauBoutons.add(boutonListeLieux);

        JButton boutonDistances = new JButton("Afficher distances");
        boutonDistances.addActionListener(e -> ouvrirFenetreDistances(this.liste));
        panneauBoutons.add(boutonDistances);

        JButton boutonAjouterLieu = new JButton("Ajouter un lieu");
        boutonAjouterLieu.addActionListener(e -> {
            modeAjout = true;
            JOptionPane.showMessageDialog(this, "Cliquez sur la carte ou le repère pour ajouter un lieu.");
        });
        panneauBoutons.add(boutonAjouterLieu);

        JButton boutonSupprimerLieu = new JButton("Supprimer un lieu");
        boutonSupprimerLieu.addActionListener(e -> {
            modeSuppression = true;
            JOptionPane.showMessageDialog(this, "Cliquez sur un lieu pour le supprimer.");
        });
        panneauBoutons.add(boutonSupprimerLieu);

        JButton boutonRetourMenu = new JButton("Retour à l'accueil");
        boutonRetourMenu.addActionListener(e -> retourMenuVue());
        panneauBoutons.add(boutonRetourMenu);

        this.panneauBoutons = panneauBoutons;  //stock la référence pour apres
        return panneauBoutons;
    }

    /**
     * Désactive tous les boutons sauf "Retour à l'accueil" en mode traçage
     */
    private void desactiverBoutons() {
        if (panneauBoutons != null) {
            for (Component comp : panneauBoutons.getComponents()) {
                if (comp instanceof JButton) {
                    JButton bouton = (JButton) comp;
                    if (!bouton.getText().equals("Retour à l'accueil")) {
                        bouton.setEnabled(false);
                    }
                }
            }
        }
    }

    /**
     * Re activer tous les boutons apres le traçage
     */
    private void reactiverBoutons() {
        if (panneauBoutons != null) {
            for (Component comp : panneauBoutons.getComponents()) {
                if (comp instanceof JButton) {
                    comp.setEnabled(true);
                }
            }
        }
    }

    /**
     * Affiche le résultat d'un algorithme dans un panneau latéral
     *
     * @param resultat Le résultat de l'algorithme à afficher
     * @param nomAlgo Le nom de l'algorithme utilisé
     */
    public void afficherResultat(FenetreAlgoVue.ResultatAlgorithme resultat, String nomAlgo) {
        this.resultatActuel = resultat;
        this.modeResultat = true;

        //stocker le résultat avec la bonne clé
        this.resultatsStockes.put(nomAlgo.toLowerCase(), resultat);

        JPanel panneauResultat = creerPanneauResultatPourFenetrePrincipale(nomAlgo, resultat);
        JPanel panneauBoutons = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(20, 20, 20, 20);
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridy = 0;

        JButton boutonSauvegarder = new JButton("Sauvegarder les résultats");
        boutonSauvegarder.addActionListener(e -> controleur.sauvegarderResultats());
        panneauBoutons.add(boutonSauvegarder, gc);

        gc.gridy++;
        JButton boutonRetour = new JButton("Fermer le mode traçage");
        boutonRetour.addActionListener(e -> retourVueInitiale());
        panneauBoutons.add(boutonRetour, gc);

        panneauCommandesResultat.removeAll();
        panneauCommandesResultat.add(panneauResultat, BorderLayout.CENTER);
        panneauCommandesResultat.add(panneauBoutons, BorderLayout.SOUTH);

        basculerVersPanneauResultat();
    }

    /**
     * Affiche un message dans une boîte de dialogue
     *
     * @param message Le message à afficher
     */
    public void afficherMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    /**
     * Retourne la map des résultats stockés
     *
     * @return Map contenant les résultats par nom d'algorithme
     */
    public Map<String, FenetreAlgoVue.ResultatAlgorithme> getResultatsStockes() {
        return this.resultatsStockes;
    }

    /**
     * vide la map des résultats stockés
     */
    public void viderResultatsStockes() {
        this.resultatsStockes.clear();
    }

    /**
     * Crée un panneau d'affichage des résultats adapté à la fenêtre principale
     *
     * @param nomAlgo Le nom de l'algorithme
     * @param resultat Le résultat à afficher
     * @return Le panneau configuré
     */
    private JPanel creerPanneauResultatPourFenetrePrincipale(String nomAlgo, FenetreAlgoVue.ResultatAlgorithme resultat) {
        JPanel panneau = new JPanel(new BorderLayout());

        JPanel panneauInfo = new JPanel(new BorderLayout());
        JLabel labelNom = new JLabel(getNomAffichage(nomAlgo));
        panneauInfo.add(labelNom, BorderLayout.NORTH);
        JLabel labelDistance = new JLabel("Distance: " + String.format("%.2f", resultat.distance));
        panneauInfo.add(labelDistance, BorderLayout.CENTER);
        panneau.add(panneauInfo, BorderLayout.NORTH);

        //zone pour le chemin
        JTextArea texteChemin = new JTextArea(10, 20);
        texteChemin.setEditable(false);
        texteChemin.setLineWrap(true);
        texteChemin.setWrapStyleWord(true);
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
        panneau.add(scrollChemin, BorderLayout.CENTER);

        return panneau;
    }

    public FenetreAlgoVue.ResultatAlgorithme getResultatActuel() {
        return resultatActuel;
    }

    /**
     * Retourne le résultat actuellement affiché
     *
     * @return Le résultat actuel ou null
     */
    private void basculerVersPanneauResultat() {
        JPanel panneauPrincipal = (JPanel) this.getContentPane();
        panneauPrincipal.add(panneauCommandesResultat, BorderLayout.EAST);
        panneauCommandesResultat.setVisible(true);
        desactiverBoutons();
        panneauPrincipal.revalidate();
        panneauPrincipal.repaint();
    }

    /**
     * Change l'affichage pour le panneau de résultats.
     */
    private void retourMenuVue() {
        this.dispose();
        FenetreMenuVue fenetreMenuVue = new FenetreMenuVue();
        fenetreMenuVue.setVisible(true);
    }

    /**
     * Ferme la fenêtre actuelle et retourne au menu principal
     */
    private String getNomAffichage(String nomAlgo) {
        switch (nomAlgo) {
            case "glouton":
                return "Glouton";
            case "insertion":
                return "Insertion";
            case "aleatoire":
                return "Aléatoire";
            case "glouton2opt":
                return "Glouton + 2-opt";
            default:
                return nomAlgo;
        }
    }

    /**
     * Convertit le nom "technique" d'un algorithme en nom d'affichage
     *
     * @param nomAlgo Le nom technique de l'algorithme
     * @return Le nom d'affichage formaté
     */
    public void afficherLieuxCarte(JPanel panneauCarte) {
        JXMapViewer mapViewer = new JXMapViewer();

        // Fix tuiles OSM : User-Agent obligatoire + HTTPS
        System.setProperty("http.agent", "SAE-Java-Groupe7/1.0");

        TileFactoryInfo info = new TileFactoryInfo(
                1, 17, 17,
                256, true, true,
                "https://tile.openstreetmap.org",
                "x", "y", "z") {
            @Override
            public String getTileUrl(int x, int y, int zoom) {
                int zoomOSM = 17 - zoom;
                return "https://tile.openstreetmap.org/" + zoomOSM + "/" + x + "/" + y + ".png";
            }
        };

        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        tileFactory.setThreadPoolSize(4);
        mapViewer.setTileFactory(tileFactory);

        // Si la liste est vide, on affiche Lyon par défaut
        if (liste.getListeDesLieux().isEmpty()) {
            GeoPosition lyon = new GeoPosition(45.76, 4.85);
            mapViewer.setZoom(6);
            mapViewer.setAddressLocation(lyon);
        } else {
            // Calcul du centre géographique et du zoom adapté
            double latMin = Double.MAX_VALUE, latMax = -Double.MAX_VALUE;
            double lonMin = Double.MAX_VALUE, lonMax = -Double.MAX_VALUE;

            for (optimisez_vos_lumieres.Modele.Lieu l : liste.getListeDesLieux()) {
                double lat = l.getLatitude();
                double lon = l.getLongitude();
                latMin = Math.min(latMin, lat);
                latMax = Math.max(latMax, lat);
                lonMin = Math.min(lonMin, lon);
                lonMax = Math.max(lonMax, lon);
            }

            double centreLat = (latMin + latMax) / 2;
            double centreLon = (lonMin + lonMax) / 2;
            GeoPosition centre = new GeoPosition(centreLat, centreLon);
            mapViewer.setAddressLocation(centre);

            // Calcul du zoom automatique basé sur l'écart géographique
            double latDiff = latMax - latMin;
            double lonDiff = lonMax - lonMin;
            double tailleMax = Math.max(latDiff, lonDiff);

            int zoom = 7;  // le zoom par defaut

            if (tailleMax < 0.01) {
                zoom = 4;
            } else if (tailleMax < 0.05) {
                zoom = 5;
            } else if (tailleMax < 0.1) {
                zoom = 6;
            } else if (tailleMax < 0.5) {
                zoom = 7;
            } else if (tailleMax < 1.0) {
                zoom = 8;
            } else if (tailleMax < 2.0) {
                zoom = 9;
            } else if (tailleMax < 4.0) {
                zoom = 10;
            } else if (tailleMax < 8.0) {
                zoom = 11;
            } else if (tailleMax < 16.0) {
                zoom = 10;
            } else if (tailleMax < 32.0) {
                zoom = 13;
            } else if (tailleMax < 64.0) {
                zoom = 14;
            } else if (tailleMax < 128.0) {
                zoom = 15;
            } else {
                zoom = 18;  // le max c'est 19
            }

            mapViewer.setZoom(zoom);
        }

        // Interactions souris sur la carte
        MouseInputListener interactionsSouris = new PanMouseInputListener(mapViewer);
        mapViewer.addMouseListener(interactionsSouris);
        mapViewer.addMouseMotionListener(interactionsSouris);
        mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCenter(mapViewer));

        mapViewer.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (modeSuppression) {
                    Point point = e.getPoint();
                    GeoPosition positionCliquee = mapViewer.convertPointToGeoPosition(point);
                    optimisez_vos_lumieres.Modele.Lieu lieuClique = controleur.trouverLieuProche(
                            positionCliquee.getLatitude(),
                            positionCliquee.getLongitude(),
                            0.5 // on peut le modifier (+) si c'est encore trop compliqué de supprimer
                    );

                    if (lieuClique != null) {
                        controleur.supprimerLieu(lieuClique);
                        mettreAJourAffichage();
                        modeSuppression = false;
                    }
                } else if (modeAjout) {
                    GeoPosition pos = mapViewer.convertPointToGeoPosition(e.getPoint());
                    controleur.ajouterLieu(pos.getLatitude(), pos.getLongitude());
                    mettreAJourAffichage();
                    modeAjout = false;
                }
            }
        });

        // Affichage des lieux sur la carte
        panneauCarte.add(mapViewer, BorderLayout.CENTER);

        pointsDesLieux = new HashSet<>();
        for (optimisez_vos_lumieres.Modele.Lieu li : liste.getListeDesLieux()) {
            GeoPosition pos = new GeoPosition(li.getLatitude(), li.getLongitude());
            pointsDesLieux.add(new DefaultWaypoint(pos));
        }

        marqueurDesLieux = new WaypointPainter<>();
        marqueurDesLieux.setWaypoints(pointsDesLieux);
        mapViewer.setOverlayPainter(marqueurDesLieux);
    }

    /**
     * Affiche les lieux sur une carte géographique interactive
     *
     * @param panneauCarte Le panneau où afficher la carte
     */
    public void afficherLieuxRepere(JPanel panneauCarte) {
        if (liste.getTypeDesLieux().equals("EUC_2D")) {

            // Calcul des bornes pour ajuster zoom et centrage
            double xmin = Double.MAX_VALUE, xmax = Double.MIN_VALUE;
            double ymin = Double.MAX_VALUE, ymax = Double.MIN_VALUE;
            for (optimisez_vos_lumieres.Modele.Lieu l : liste.getListeDesLieux()) {
                xmin = Math.min(xmin, l.getX());
                xmax = Math.max(xmax, l.getX());
                ymin = Math.min(ymin, l.getY());
                ymax = Math.max(ymax, l.getY());
            }
            double largeurReelle = xmax - xmin;
            double hauteurReelle = ymax - ymin;
            double marge = 40;
            double zoomInitial = Math.min(
                    (800 - 2 * marge) / largeurReelle,
                    (600 - 2 * marge) / hauteurReelle
            );
            int deplacementXInitial = (int) (-(xmin + largeurReelle / 2) * zoomInitial);
            int deplacementYInitial = (int) ((ymin + hauteurReelle / 2) * zoomInitial);

            JPanel panneauDessinateur = new JPanel() {
                private int deplacementX = 0;
                private int deplacementY = 0;
                private Point dernierPoint = null;
                private double zoom = 1.0;

                {
                    zoom = zoomInitial;
                    deplacementX = (int) (getPreferredSize().width / 2 + deplacementXInitial);
                    deplacementY = (int) (getPreferredSize().height / 2 + deplacementYInitial);

                    this.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            if (modeSuppression) {
                                Point clic = e.getPoint();
                                double x = (double) ((clic.x - getWidth() / 2 - deplacementX) / zoom);
                                double y = (double) (-(clic.y - getHeight() / 2 - deplacementY) / zoom);
                                optimisez_vos_lumieres.Modele.Lieu lieuClique = controleur.trouverLieuProche(x, y, 10);
                                if (lieuClique != null) {
                                    controleur.supprimerLieu(lieuClique);
                                    repaint();
                                    modeSuppression = false;
                                }
                            } else if (modeAjout) {
                                double x = (double) ((e.getX() - getWidth() / 2 - deplacementX) / zoom);
                                double y = (double) (-(e.getY() - getHeight() / 2 - deplacementY) / zoom);
                                controleur.ajouterLieu(x, y);
                                repaint();
                                modeAjout = false;
                            }
                        }
                    });

                    addMouseListener(new MouseAdapter() {
                        @Override
                        public void mousePressed(MouseEvent e) {
                            dernierPoint = e.getPoint();
                        }
                    });
                    addMouseMotionListener(new MouseMotionAdapter() {
                        @Override
                        public void mouseDragged(MouseEvent e) {
                            int dx = e.getX() - dernierPoint.x;
                            int dy = e.getY() - dernierPoint.y;
                            deplacementX += dx;
                            deplacementY += dy;
                            dernierPoint = e.getPoint();
                            repaint();
                        }
                    });
                    addMouseWheelListener(e -> {
                        if (e.getWheelRotation() < 0) {
                            zoom *= 1.1;
                        } else {
                            zoom /= 1.1;
                        }
                        repaint();
                    });
                }

                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    int largeur = getWidth();
                    int hauteur = getHeight();
                    int centreX = largeur / 2 + deplacementX;
                    int centreY = hauteur / 2 + deplacementY;
                    double pasGraduation = 10.0; // espacement entre deux graduations logiques

                    g2.setColor(new Color(220, 220, 220)); //la grille en gris claire

                    double valeurXDebut = Math.ceil((0 - centreX) / zoom / pasGraduation) * pasGraduation;
                    for (double val = valeurXDebut;; val += pasGraduation) {
                        int xPixel = (int) (centreX + val * zoom);
                        if (xPixel >= largeur) {
                            break;
                        }
                        g2.drawLine(xPixel, 0, xPixel, hauteur);
                    }

                    double valeurYDebut = Math.ceil((centreY - hauteur) / zoom / pasGraduation) * pasGraduation;
                    for (double val = valeurYDebut;; val += pasGraduation) {
                        int yPixel = (int) (centreY - val * zoom);
                        if (yPixel < 0) {
                            break;
                        }
                        g2.drawLine(0, yPixel, largeur, yPixel);
                    }

                    // Texte des graduations
                    g2.setColor(new Color(80, 80, 80));

                    for (double val = valeurXDebut;; val += pasGraduation) {
                        int xPixel = (int) (centreX + val * zoom);
                        if (xPixel >= largeur) {
                            break;
                        }
                        g2.drawString(Integer.toString((int) val), xPixel + 2, centreY + 12);
                    }

                    for (double val = valeurYDebut;; val += pasGraduation) {
                        int yPixel = (int) (centreY - val * zoom);
                        if (yPixel < 0) {
                            break;
                        }
                        g2.drawString(Integer.toString((int) val), centreX + 4, yPixel - 2);
                    }

                    // Axes
                    g2.setColor(Color.DARK_GRAY);
                    g2.drawLine(centreX, 0, centreX, hauteur); // axe Y
                    g2.drawLine(0, centreY, largeur, centreY); // axe X

                    // Points des lieux
                    g2.setColor(Color.BLUE);
                    for (optimisez_vos_lumieres.Modele.Lieu lieu : liste.getListeDesLieux()) {
                        int x = (int) (centreX + lieu.getX() * zoom);
                        int y = (int) (centreY - lieu.getY() * zoom);
                        g2.fillOval(x - 4, y - 4, 8, 8);
                        g2.setColor(Color.BLACK);
                        g2.drawString(String.valueOf(lieu.getId()), x + 6, y - 6); // texte à côté du point
                        g2.setColor(Color.BLUE);
                    }

                    // Circuit à tracer si présent
                    if (circuitATracer != null && !circuitATracer.isEmpty()) {
                        g2.setColor(Color.RED);
                        g2.setStroke(new java.awt.BasicStroke(2));

                        for (int i = 0; i < circuitATracer.size() - 1; i++) {
                            optimisez_vos_lumieres.Modele.Lieu lieu1 = circuitATracer.get(i);
                            optimisez_vos_lumieres.Modele.Lieu lieu2 = circuitATracer.get(i + 1);
                            int x1 = (int) (centreX + lieu1.getX() * zoom);
                            int y1 = (int) (centreY - lieu1.getY() * zoom);
                            int x2 = (int) (centreX + lieu2.getX() * zoom);
                            int y2 = (int) (centreY - lieu2.getY() * zoom);
                            g2.drawLine(x1, y1, x2, y2);
                        }

                        // Retour au point de départ
                        optimisez_vos_lumieres.Modele.Lieu premier = circuitATracer.get(0);
                        optimisez_vos_lumieres.Modele.Lieu dernier = circuitATracer.get(circuitATracer.size() - 1);
                        int x1 = (int) (centreX + dernier.getX() * zoom);
                        int y1 = (int) (centreY - dernier.getY() * zoom);
                        int x2 = (int) (centreX + premier.getX() * zoom);
                        int y2 = (int) (centreY - premier.getY() * zoom);
                        g2.drawLine(x1, y1, x2, y2);
                    }
                }

            };

            panneauDessinateur.setPreferredSize(new Dimension(800, 600));
            panneauCarte.add(panneauDessinateur, BorderLayout.CENTER);
        }
    }

    /**
     * Affiche les lieux sur un repère cartésien 2D
     *
     * @param panneauCarte Le panneau où afficher le repère
     */
    private void ouvrirFenetreTrouverChemin(ListeDeLieux liste) {
        new FenetreAlgoVue(liste);
    }

    /**
     * Ouvre la fenêtre de sélection et calcul d'algorithmes
     *
     * @param liste La liste des lieux
     */
    private void ouvrirFenetreListeLieux(optimisez_vos_lumieres.Modele.ListeDeLieux liste) {
        JFrame fenetreListeDeLieux = new JFrame("Liste des lieux");
        fenetreListeDeLieux.setSize(500, 300);
        fenetreListeDeLieux.setLocationRelativeTo(null);
        fenetreListeDeLieux.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        List<optimisez_vos_lumieres.Modele.Lieu> lieux = liste.getListeDesLieux();
        String[] colonnes = {"ID", "Latitude/X", "Longitude/Y"};
        String[][] donnees = new String[lieux.size()][3];
        for (int i = 0; i < lieux.size(); i++) {
            optimisez_vos_lumieres.Modele.Lieu lieu = lieux.get(i);
            donnees[i][0] = String.valueOf(lieu.getId());
            donnees[i][1] = String.format("%.2f", lieu.getX());
            donnees[i][2] = String.format("%.2f", lieu.getY());
        }

        JTable table = new JTable(donnees, colonnes) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // aucune cellule est éditable
            }
        };
        JScrollPane scrollPane = new JScrollPane(table);
        fenetreListeDeLieux.add(scrollPane);
        fenetreListeDeLieux.setVisible(true);
    }

    /**
     * Ouvre une fenêtre affichant la liste complète des lieux
     *
     * @param liste La liste des lieux à afficher
     */
    private void ouvrirFenetreDistances(optimisez_vos_lumieres.Modele.ListeDeLieux liste) {
        JFrame fenetre = new JFrame("Tableau des distances");
        fenetre.setSize(600, 400);
        fenetre.setLocationRelativeTo(null);
        fenetre.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        List<optimisez_vos_lumieres.Modele.Lieu> lieux = liste.getListeDesLieux();
        int n = lieux.size();
        String type = liste.getTypeDesLieux();
        String[][] donnees = new String[n + 1][n + 1];

        donnees[0][0] = "Id Lieu";
        for (int i = 0; i < n; i++) {
            String id = String.valueOf(lieux.get(i).getId());
            donnees[0][i + 1] = id;       // ligne en-tête
            donnees[i + 1][0] = id;       // colonne 
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double d = liste.getDistance(i, j);
                //donnees[i + 1][j + 1] = String.valueOf((int) d); // ici c'est comme dans l'exemple
                donnees[i + 1][j + 1] = String.format("%.1f", d);
            }
        }

        // entete de la jtable vide
        String[] vide = new String[n + 1];
        for (int i = 0; i <= n; i++) {
            vide[i] = "";
        }

        JTable table = new JTable(donnees, vide) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public TableCellRenderer getCellRenderer(int row, int column) {
                return new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(JTable table, Object value,
                            boolean isSelected, boolean hasFocus, int row, int column) {
                        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                        c.setFont(c.getFont().deriveFont(16f));
                        // gras
                        if (row == 0 || column == 0) {
                            c.setFont(c.getFont().deriveFont(Font.BOLD, 16f));
                        }
                        // les couleurs en symétrie violet et bleu pr la fete des lumieres
                        if (row > 0 && column > 0 && row != column) {
                            int min = Math.min(row, column);
                            int max = Math.max(row, column);
                            if ((min + max) % 2 == 0) {
                                c.setBackground(new Color(214, 237, 255));
                            } else {
                                c.setBackground(new Color(243, 224, 255));
                            }
                        } else {
                            c.setBackground(Color.WHITE);
                        }
                        return c;
                    }
                };
            }
        };

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(30);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(60);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        fenetre.add(scrollPane);
        fenetre.setVisible(true);
    }

    /**
     * Trace un circuit sur la carte ou le repère.
     *
     * @param circuit La liste ordonnée des lieux formant le circuit
     */
    public void tracerCircuit(List<optimisez_vos_lumieres.Modele.Lieu> circuit) {
        this.circuitATracer = new ArrayList<>(circuit);

        // Si c'est une carte géographique on met à jour le painter
        if (liste.getTypeDesLieux().equals("GEO")) {
            JXMapViewer mapViewer = trouverMapViewer(this);

            if (mapViewer != null) {
                // Créer un painter personnalisé pour dessiner les lignes ET les points
                WaypointPainter<Waypoint> painterPersonnalise = new WaypointPainter<Waypoint>() {
                    @Override
                    protected void doPaint(Graphics2D g, JXMapViewer mapViewer, int width, int height) {
                        // D'abord dessiner les lignes du circuit
                        if (circuitATracer != null && circuitATracer.size() > 1) {
                            g.setColor(Color.RED);
                            g.setStroke(new java.awt.BasicStroke(3));
                            for (int i = 0; i < circuitATracer.size() - 1; i++) {
                                optimisez_vos_lumieres.Modele.Lieu lieu1 = circuitATracer.get(i);
                                optimisez_vos_lumieres.Modele.Lieu lieu2 = circuitATracer.get(i + 1);
                                GeoPosition pos1 = new GeoPosition(lieu1.getLatitude(), lieu1.getLongitude());
                                GeoPosition pos2 = new GeoPosition(lieu2.getLatitude(), lieu2.getLongitude());
                                Point2D point1 = mapViewer.convertGeoPositionToPoint(pos1);
                                Point2D point2 = mapViewer.convertGeoPositionToPoint(pos2);
                                g.drawLine((int) point1.getX(), (int) point1.getY(),
                                        (int) point2.getX(), (int) point2.getY());
                            }
                            // Ligne de retour au point de départ
                            if (circuitATracer.size() > 0) {
                                optimisez_vos_lumieres.Modele.Lieu premier = circuitATracer.get(0);
                                optimisez_vos_lumieres.Modele.Lieu dernier = circuitATracer.get(circuitATracer.size() - 1);
                                GeoPosition pos1 = new GeoPosition(dernier.getLatitude(), dernier.getLongitude());
                                GeoPosition pos2 = new GeoPosition(premier.getLatitude(), premier.getLongitude());
                                Point2D point1 = mapViewer.convertGeoPositionToPoint(pos1);
                                Point2D point2 = mapViewer.convertGeoPositionToPoint(pos2);
                                g.drawLine((int) point1.getX(), (int) point1.getY(),
                                        (int) point2.getX(), (int) point2.getY());
                            }
                        }
                        // Ensuite dessiner les points par-dessus
                        super.doPaint(g, mapViewer, width, height);
                    }
                };
                // créer de nouveaux points
                HashSet<Waypoint> points = new HashSet<>();
                for (optimisez_vos_lumieres.Modele.Lieu li : liste.getListeDesLieux()) {
                    points.add(new DefaultWaypoint(new GeoPosition(li.getLatitude(), li.getLongitude())));
                }
                painterPersonnalise.setWaypoints(points);

                mapViewer.setOverlayPainter(painterPersonnalise);
                mapViewer.repaint();
            }
        }
        this.repaint();
    }

    /**
     * Recherche récursivement un composant JXMapViewer dans un conteneur
     *
     * @param container Le conteneur à explorer
     * @return Le JXMapViewer trouvé ou null
     */
    private JXMapViewer trouverMapViewer(java.awt.Container container) {
        for (java.awt.Component comp : container.getComponents()) {
            if (comp instanceof JXMapViewer) {
                return (JXMapViewer) comp;
            } else if (comp instanceof java.awt.Container) {
                JXMapViewer result = trouverMapViewer((java.awt.Container) comp);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    /**
     * Active / désactive le mode ajout de lieu
     *
     * @param mode true pour activer, false pour désactiver
     */
    public void setModeAjout(boolean mode) {
        this.modeAjout = mode;
    }

    /**
     * Active / désactive le mode suppression de lieu
     *
     * @param mode true pour activer, false pour désactiver
     */
    public void setModeSuppression(boolean mode) {
        this.modeSuppression = mode;
    }

    /**
     * Met à jour l'affichage après modification de la liste des lieux
     */
    public void mettreAJourAffichage() {
        if (liste.getTypeDesLieux().equals("GEO")) {
            // Mettre à jour les points sur la carte
            JXMapViewer mapViewer = trouverMapViewer(this);
            if (mapViewer != null) {
                HashSet<Waypoint> nouveauxPoints = new HashSet<>();
                for (optimisez_vos_lumieres.Modele.Lieu li : liste.getListeDesLieux()) {
                    nouveauxPoints.add(new DefaultWaypoint(
                            new GeoPosition(li.getLatitude(), li.getLongitude())));
                }
                WaypointPainter<Waypoint> nouveauPainter = new WaypointPainter<>();
                nouveauPainter.setWaypoints(nouveauxPoints);
                mapViewer.setOverlayPainter(nouveauPainter);
                mapViewer.repaint();
            }
        } else {
            // Pour les repères 2D
            this.repaint();
        }
    }

    /**
     * Retourne à la vue initiale sans circuit tracé.
     */
    public void retourVueInitiale() {
        this.modeResultat = false;
        this.circuitATracer = null;
        this.resultatActuel = null;

        // change d'affichage
        JPanel panneauPrincipal = (JPanel) this.getContentPane();
        panneauPrincipal.remove(panneauCommandesResultat);
        panneauPrincipal.revalidate();
        panneauPrincipal.repaint();
        reactiverBoutons();

        // Remettre l'ancien affichage (point seulement)
        mettreAJourAffichage();
    }
}
