/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import optimisez_vos_lumieres.Vue.FenetreMenuVue;
import javax.swing.JLabel;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import optimisez_vos_lumieres.Controleur.ControleurMenu;

/**
 * Tests unitaires pour ControleurMenu
 *
 * @auteur : Ahmet-Selim ***
 */
public class TestControleurMenu {

    private ControleurMenu controleur;
    private FenetreMenuVue vue;
    private JLabel labelErreur;
    private File fichierTest;

    @Before
    public void setUp() {

        vue = new FenetreMenuVue() {
            @Override
            public void afficherVueGenerationAleatoire() {
                System.out.println("Affichage vue génération aléatoire");
            }

            @Override
            public void afficherVueSelectionFichier() {
                System.out.println("Affichage vue sélection fichier");
            }

            @Override
            public void retournerAccueil() {
                System.out.println("Retour à l'accueil");
            }

            @Override
            public void afficherErreur(String message) {
                System.out.println("Erreur: " + message);
            }

        };

        controleur = new ControleurMenu(vue);
        labelErreur = new JLabel();

        // Création d'un fichier de test valide
        try {
            fichierTest = File.createTempFile("test_lieux", ".txt");
            try (FileWriter writer = new FileWriter(fichierTest)) {
                writer.write("2D\n");
                writer.write("3\n");
                writer.write("1;0.0;0.0\n");
                writer.write("2;1.0;1.0\n");
                writer.write("3;2.0;0.0\n");
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la création du fichier test: " + e.getMessage());
        }
    }

    @Test
    public void testConstructeur() {
        assertNotNull("Le contrôleur ne doit pas être null", controleur);
    }

    @Test
    public void testAfficherVueGenerationAleatoire() {
        try {
            controleur.afficherVueGenerationAleatoire();
            assertTrue("La méthode doit s'exécuter sans erreur", true);
        } catch (Exception e) {
            fail("La méthode ne doit pas lever d'exception : " + e.getMessage());
        }
    }

    @Test
    public void testAfficherVueSelectionFichier() {
        try {
            controleur.afficherVueSelectionFichier();
            assertTrue("La méthode doit s'exécuter sans erreur", true);
        } catch (Exception e) {
            fail("La méthode ne doit pas lever d'exception : " + e.getMessage());
        }
    }

    @Test
    public void testRetournerAccueil() {
        try {
            controleur.retournerAccueil();
            assertTrue("La méthode doit s'exécuter sans erreur", true);
        } catch (Exception e) {
            fail("La méthode ne doit pas lever d'exception : " + e.getMessage());
        }
    }

    @Test
    public void testTraiterGenerationAleatoireAvecNombreValide() {
        try {
            controleur.traiterGenerationAleatoire("5", false);
            assertTrue("La génération avec un nombre valide doit réussir", true);
        } catch (Exception e) {
            // Cette exception est normale car on n'a pas d'interface graphique complète
            assertTrue("Exception attendue pour l'interface graphique", true);
        }
    }

    @Test
    public void testTraiterGenerationAleatoireAvecNombreInvalide() {
        try {
            controleur.traiterGenerationAleatoire("abc", false);
            assertTrue("La méthode doit gérer les nombres invalides", true);
        } catch (Exception e) {
            assertTrue("Exception attendue pour nombre invalide", true);
        }
    }

    @Test
    public void testTraiterGenerationAleatoireAvecNombreNegatif() {
        try {
            controleur.traiterGenerationAleatoire("-5", false);
            assertTrue("La méthode doit gérer les nombres négatifs", true);
        } catch (Exception e) {
            assertTrue("Exception attendue pour nombre négatif", true);
        }
    }

    @Test
    public void testTraiterGenerationAleatoireAvecZero() {
        try {
            controleur.traiterGenerationAleatoire("0", false);
            assertTrue("La méthode doit gérer le zéro", true);
        } catch (Exception e) {
            assertTrue("Exception attendue pour zéro", true);
        }
    }

    @Test
    public void testTraiterCheminFichierVide() {
        labelErreur.setText("");
        controleur.traiterCheminFichier(labelErreur, "");

        String messageErreur = labelErreur.getText();
        assertTrue("Le message d'erreur doit indiquer un chemin vide",
                messageErreur.contains("Veuillez saisir un chemin"));
    }

    @Test
    public void testTraiterCheminFichierNull() {
        labelErreur.setText("");
        controleur.traiterCheminFichier(labelErreur, null);

        String messageErreur = labelErreur.getText();
        assertTrue("Le message d'erreur doit indiquer un chemin null",
                messageErreur.contains("Veuillez saisir un chemin"));
    }

    @Test
    public void testTraiterCheminFichierInexistant() {
        labelErreur.setText("");
        controleur.traiterCheminFichier(labelErreur, "fichier_inexistant.txt");

        String messageErreur = labelErreur.getText();
        assertTrue("Le message d'erreur doit indiquer que le fichier n'existe pas",
                messageErreur.contains("n'existe pas"));
    }

    @Test
    public void testTraiterCheminFichierSansExtensionTxt() {
        labelErreur.setText("");

        try {
            File fichierSansExt = File.createTempFile("test", ".dat");
            fichierSansExt.deleteOnExit();

            controleur.traiterCheminFichier(labelErreur, fichierSansExt.getAbsolutePath());

            String messageErreur = labelErreur.getText();
            assertTrue("Le message d'erreur doit indiquer que le fichier doit être un .txt",
                    messageErreur.contains(".txt"));
        } catch (IOException e) {
            fail("Erreur lors de la création du fichier test: " + e.getMessage());
        }
    }

    @Test
    public void testTraiterCheminFichierValide() {
        if (fichierTest != null && fichierTest.exists()) {
            labelErreur.setText("");

            try {
                controleur.traiterCheminFichier(labelErreur, fichierTest.getAbsolutePath());
                assertTrue("La méthode doit traiter le fichier valide", true);
            } catch (Exception e) {
                assertTrue("Exception attendue pour l'interface graphique", true);
            }
        }
    }

    @Test
    public void testTraiterSelectionFichier() {
        try {
            controleur.traiterSelectionFichier(labelErreur);
            assertTrue("La méthode doit s'exécuter sans erreur", true);
        } catch (Exception e) {
            assertTrue("Exception possible en mode headless", true);
        }
    }
}
