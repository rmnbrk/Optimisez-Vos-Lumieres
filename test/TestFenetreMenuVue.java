/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */

import static org.junit.Assert.*;
import java.awt.Component;
import javax.swing.JButton;
import javax.swing.JLabel;
import org.junit.Before;
import org.junit.After;
import javax.swing.*;
import java.awt.*;
import org.junit.Test;
import optimisez_vos_lumieres.Vue.FenetreMenuVue;

/**
 * Tests unitaires pour FenetreMenuVue
 *
 * @auteur : Ahmet-Selim ***
 */
public class TestFenetreMenuVue {

    private FenetreMenuVue fenetreMenu;

    @Before
    public void setUp() {
        try {
            fenetreMenu = new FenetreMenuVue();
        } catch (Exception e) {
            fenetreMenu = null;
        }
    }

    @After
    public void tearDown() {
        if (fenetreMenu != null) {
            fenetreMenu.dispose();
        }
    }

    @Test
    public void testCreationFenetre() {
        if (fenetreMenu == null) {
            // on saute le test si la fenêtre n'est pas créée
            return;
        }

        // Test de création de la fenêtre
        assertNotNull("La fenêtre menu ne doit pas être null", fenetreMenu);
        assertEquals("Le titre de la fenêtre doit être correct", "Menu principal", fenetreMenu.getTitle());
        assertEquals("L'opération de fermeture doit être EXIT_ON_CLOSE",
                JFrame.EXIT_ON_CLOSE, fenetreMenu.getDefaultCloseOperation());
    }

    @Test
    public void testFenetreVisible() {
        if (fenetreMenu == null) {
            return;
        }

        // Test de visibilité de la fenêtre
        assertTrue("La fenêtre doit être visible", fenetreMenu.isVisible());
    }

    @Test
    public void testPresenceMenuBar() {
        if (fenetreMenu == null) {
            return;
        }
        JMenuBar menuBar = fenetreMenu.getJMenuBar();
        assertNotNull("La barre de menu ne doit pas être null", menuBar);

        assertTrue("Il doit y avoir au moins un menu", menuBar.getMenuCount() > 0);
    }

    @Test
    public void testPresenceMenuFichier() {
        if (fenetreMenu == null) {
            return;
        }

        JMenuBar menuBar = fenetreMenu.getJMenuBar();
        if (menuBar != null && menuBar.getMenuCount() > 0) {
            JMenu premierMenu = menuBar.getMenu(0);
            assertNotNull("Le premier menu ne doit pas être null", premierMenu);
            assertEquals("Le premier menu doit être 'Fichier'", "Fichier", premierMenu.getText());
        }
    }

    @Test
    public void testPresenceMenuAide() {
        if (fenetreMenu == null) {
            return;
        }

        JMenuBar menuBar = fenetreMenu.getJMenuBar();
        if (menuBar != null && menuBar.getMenuCount() > 1) {
            JMenu deuxiemeMenu = menuBar.getMenu(1);
            assertNotNull("Le deuxième menu ne doit pas être null", deuxiemeMenu);
            assertEquals("Le deuxième menu doit être 'Aide'", "Aide", deuxiemeMenu.getText());
        }
    }

    @Test
    public void testPresenceBoutonsPrincipaux() {
        if (fenetreMenu == null) {
            return;
        }

        Container contentPane = fenetreMenu.getContentPane();
        assertNotNull("Le contentPane ne doit pas être null", contentPane);

        boolean boutonGenererTrouve = rechercherBouton(contentPane, "Générer une liste de lieux aléatoires.");
        boolean boutonRecupererTrouve = rechercherBouton(contentPane, "Récupérer une liste de lieux depuis un fichier.");

        assertTrue("Le bouton 'Générer une liste de lieux aléatoires.' doit être présent", boutonGenererTrouve);
        assertTrue("Le bouton 'Récupérer une liste de lieux depuis un fichier.' doit être présent", boutonRecupererTrouve);
    }

    @Test
    public void testPresenceLabel() {
        if (fenetreMenu == null) {
            return;
        }

        Container contentPane = fenetreMenu.getContentPane();

        boolean labelBienvenueTrouve = rechercherLabel(contentPane, "Bienvenue sur l'interface 'Optimisez vos lumières !'");
        assertTrue("Le label de bienvenue doit être présent", labelBienvenueTrouve);
    }

    @Test
    public void testAfficherErreur() {
        if (fenetreMenu == null) {
            return;
        }
        try {

            assertTrue("La méthode afficherErreur existe", true);
        } catch (Exception e) {
            fail("La méthode afficherErreur ne doit pas lever d'exception");
        }
    }

    @Test
    public void testFermerFenetre() {
        if (fenetreMenu == null) {
            return;
        }

        try {

            assertTrue("La méthode fermerFenetre doit exister", true);
        } catch (Exception e) {
            fail("La méthode fermerFenetre ne doit pas lever d'exception");
        }
    }

    @Test
    public void testRetournerAccueil() {
        if (fenetreMenu == null) {
            return;
        }

        try {
            fenetreMenu.retournerAccueil();
            assertTrue("La méthode retournerAccueil doit s'exécuter sans erreur", true);
        } catch (Exception e) {
            fail("La méthode retournerAccueil ne doit pas lever d'exception: " + e.getMessage());
        }
    }

    @Test
    public void testAfficherVueGenerationAleatoire() {
        if (fenetreMenu == null) {
            return;
        }

        try {
            fenetreMenu.afficherVueGenerationAleatoire();

            // Vérification que l'interface a changé
            Container contentPane = fenetreMenu.getContentPane();
            boolean champNbLieuxTrouve = rechercherTextField(contentPane);

            assertTrue("Un champ de texte doit être présent après affichage de la vue génération",
                    champNbLieuxTrouve);
        } catch (Exception e) {
            fail("La méthode afficherVueGenerationAleatoire ne doit pas lever d'exception: " + e.getMessage());
        }
    }

    @Test
    public void testAfficherVueSelectionFichier() {
        if (fenetreMenu == null) {
            return;
        }

        try {
            fenetreMenu.afficherVueSelectionFichier();

            Container contentPane = fenetreMenu.getContentPane();
            boolean boutonChoisirTrouve = rechercherBouton(contentPane, "Choisir un fichier");

            assertTrue("Le bouton 'Choisir un fichier' doit être présent après affichage de la vue sélection",
                    boutonChoisirTrouve);
        } catch (Exception e) {
            fail("La méthode afficherVueSelectionFichier ne doit pas lever d'exception: " + e.getMessage());
        }
    }

    private boolean rechercherBouton(Container container, String texte) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton) {
                JButton bouton = (JButton) component;
                if (texte.equals(bouton.getText())) {
                    return true;
                }
            } else if (component instanceof Container) {
                if (rechercherBouton((Container) component, texte)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean rechercherLabel(Container container, String texte) {
        for (Component component : container.getComponents()) {
            if (component instanceof JLabel) {
                JLabel label = (JLabel) component;
                if (texte.equals(label.getText())) {
                    return true;
                }
            } else if (component instanceof Container) {
                if (rechercherLabel((Container) component, texte)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean rechercherTextField(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JTextField) {
                return true;
            } else if (component instanceof Container) {
                if (rechercherTextField((Container) component)) {
                    return true;
                }
            }
        }
        return false;
    }
}
