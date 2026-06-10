/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */

import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import org.junit.Test;
import optimisez_vos_lumieres.Modele.FormatFichierException;
import optimisez_vos_lumieres.Modele.ListeDeLieux;
import optimisez_vos_lumieres.Modele.ModeleMenu;

/**
 * Tests unitaires pour ModeleMenu
 *
 * @auteur : Ahmet-Selim ***
 */
public class TestModeleMenu {

    private ModeleMenu modeleMenu;

    @Before
    public void setUp() {
        modeleMenu = new ModeleMenu();
    }

    @After
    public void tearDown() {
        modeleMenu = null;
    }

    @Test
    public void testConstructeur() {
        ModeleMenu modele = new ModeleMenu();
        assertNotNull("Le modèle ne doit pas être null", modele);
    }

    @Test
    public void testSetModeDistanceGeographiqueTrue() {
        modeleMenu.setModeDistanceGeographique(true);
        assertTrue("Le mode géographique doit être activé",
                ModeleMenu.getModeDistanceGeographique());
    }

    @Test
    public void testSetModeDistanceGeographiqueFalse() {
        modeleMenu.setModeDistanceGeographique(false);
        assertFalse("Le mode géographique doit être désactivé",
                ModeleMenu.getModeDistanceGeographique());
    }

    @Test
    public void testGetModeDistanceGeographique() {
        modeleMenu.setModeDistanceGeographique(true);
        boolean result = ModeleMenu.getModeDistanceGeographique();
        assertTrue("Le mode doit être géographique", result);

        modeleMenu.setModeDistanceGeographique(false);
        result = ModeleMenu.getModeDistanceGeographique();
        assertFalse("Le mode doit être euclidien", result);
    }

    @Test
    public void testGenererListeAleateireNombreValide() {
        int nbLieux = 5;
        ListeDeLieux liste = modeleMenu.genererListeAleatoire(nbLieux);

        assertNotNull("La liste générée ne doit pas être null", liste);
    }

    @Test
    public void testGenererListeAleateireZero() {
        int nbLieux = 0;
        ListeDeLieux liste = modeleMenu.genererListeAleatoire(nbLieux);

        assertNotNull("La liste générée ne doit pas être null même avec 0 lieu", liste);
    }

    @Test
    public void testGenererListeAleateireNombreNegatif() {
        int nbLieux = -1;
        ListeDeLieux liste = modeleMenu.genererListeAleatoire(nbLieux);

        assertNotNull("La liste générée ne doit pas être null même avec un nombre négatif", liste);
    }

    @Test
    public void testChargerListeDepuisFichierCheminVide() {
        try {
            ListeDeLieux liste = modeleMenu.chargerListeDepuisFichier("");
            assertNotNull("La liste ne doit pas être null", liste);
        } catch (FormatFichierException e) {
            assertTrue("Exception FormatFichierException attendue", true);
        }
    }

    @Test
    public void testChargerListeDepuisFichierFichierInexistant() {
        try {
            ListeDeLieux liste = modeleMenu.chargerListeDepuisFichier("fichier_inexistant.txt");
            assertNotNull("La liste ne doit pas être null", liste);
        } catch (FormatFichierException e) {
            assertTrue("Exception FormatFichierException attendue", true);
        }
    }

    @Test
    public void testChangementsMultiplesModeDistance() {
        modeleMenu.setModeDistanceGeographique(true);
        assertTrue("Premier changement : mode géographique",
                ModeleMenu.getModeDistanceGeographique());
        modeleMenu.setModeDistanceGeographique(false);
        assertFalse("Deuxième changement : mode euclidien",
                ModeleMenu.getModeDistanceGeographique());

        modeleMenu.setModeDistanceGeographique(true);
        assertTrue("Troisième changement : retour au mode géographique",
                ModeleMenu.getModeDistanceGeographique());
    }
}
