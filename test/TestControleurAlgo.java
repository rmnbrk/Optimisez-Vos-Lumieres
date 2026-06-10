/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.io.File;
import java.util.ArrayList;
import optimisez_vos_lumieres.Controleur.ControleurAlgo;
import optimisez_vos_lumieres.Modele.*;
import optimisez_vos_lumieres.Vue.FenetreAlgoVue;

/**
 * Tests unitaires pour ControleurAlgo
 *
 * @auteur : Ahmet-Selim ***
 */
public class TestControleurAlgo {

    private ControleurAlgo controleur;
    private ListeDeLieux liste;
    private FenetreAlgoVue vue;

    @Before
    public void setUp() {
        liste = new ListeDeLieux() {
            private ArrayList<Lieu> lieux = new ArrayList<>();
            private String type = "2D";

            @Override
            public ArrayList<Lieu> getListeDesLieux() {
                return lieux;
            }

            @Override
            public int getNombreDeLieux() {
                return lieux.size();
            }

            @Override
            public String getTypeDesLieux() {
                return type;
            }

            @Override
            public void ajouterLieu(Lieu lieu) {
                lieux.add(lieu);
            }

            @Override
            public void supprimerLieu(Lieu lieu) {
                lieux.remove(lieu);
            }

            @Override
            public void recalculerMatriceDistances() {
            }

            @Override
            public double getDistance(int i, int j) {
                if (i >= 0 && i < lieux.size() && j >= 0 && j < lieux.size()) {
                    Lieu lieu1 = lieux.get(i);
                    Lieu lieu2 = lieux.get(j);
                    return Math.sqrt(Math.pow(lieu1.getX() - lieu2.getX(), 2)
                            + Math.pow(lieu1.getY() - lieu2.getY(), 2));
                }
                return 0.0;
            }
        };

        liste.ajouterLieu(new Lieu(1, 0.0, 0.0));
        liste.ajouterLieu(new Lieu(2, 1.0, 1.0));
        liste.ajouterLieu(new Lieu(3, 2.0, 0.0));

        vue = new FenetreAlgoVue(liste) {
            @Override
            public void mettreAJourAffichage(java.util.Map<String, ResultatAlgorithme> resultats) {
            }

            @Override
            public void mettreAJourMeilleur(java.util.Map<String, ResultatAlgorithme> resultats) {
            }

            @Override
            public void viderResultats() {
            }

            @Override
            public void afficherMessage(String message) {
                System.out.println("Message: " + message);
            }

            @Override
            public void dispose() {
            }
        };

        controleur = new ControleurAlgo(liste, vue);
    }

    @After
    public void tearDown() {
        File dossier = new File("groupe_7_bis");
        if (dossier.exists()) {
            File[] fichiers = dossier.listFiles();
            if (fichiers != null) {
                for (File fichier : fichiers) {
                    if (fichier.getName().startsWith("voyage") && fichier.getName().endsWith(".txt")) {
                        fichier.delete();
                    }
                }
            }
        }
    }

    @Test
    public void testConstructeur() {
        assertNotNull("Le contrôleur ne doit pas être null", controleur);
    }

    @Test
    public void testEffacerResultats() {
        // Test que la méthode ne lève pas d'exception
        try {
            controleur.effacerResultats();
            assertTrue("La méthode effacerResultats doit s'exécuter sans erreur", true);
        } catch (Exception e) {
            fail("La méthode effacerResultats ne doit pas lever d'exception : " + e.getMessage());
        }
    }

    @Test
    public void testFermerResultat() {
        try {
            controleur.fermerResultat("algorithme_inexistant");
            assertTrue("La méthode fermerResultat doit gérer les algorithmes inexistants", true);
        } catch (Exception e) {
            fail("La méthode fermerResultat ne doit pas lever d'exception : " + e.getMessage());
        }
    }

    @Test
    public void testUtiliserAlgorithmeAvecResultatInexistant() {
        try {
            controleur.utiliserAlgorithme("glouton");
            assertTrue("La méthode doit gérer les résultats inexistants", true);
        } catch (Exception e) {
            fail("La méthode utiliserAlgorithme ne doit pas lever d'exception : " + e.getMessage());
        }
    }

    @Test
    public void testSauvegarderResultatsSansResultats() {
        try {
            controleur.sauvegarderResultats();
            assertTrue("La méthode doit gérer l'absence de résultats", true);
        } catch (Exception e) {
            fail("La méthode sauvegarderResultats ne doit pas lever d'exception : " + e.getMessage());
        }
    }

    @Test
    public void testListeDesLieuxNonVide() {
        assertNotNull("La liste des lieux ne doit pas être null", liste);
        assertFalse("La liste des lieux ne doit pas être vide", liste.getListeDesLieux().isEmpty());
        assertEquals("La liste doit contenir 3 lieux", 3, liste.getListeDesLieux().size());
    }

    @Test
    public void testVueNonNull() {
        assertNotNull("La vue ne doit pas être null", vue);
    }
}
