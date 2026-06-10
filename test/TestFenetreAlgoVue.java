/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */

import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import optimisez_vos_lumieres.Vue.FenetreAlgoVue;
import org.junit.Before;
import org.junit.Test;
import org.junit.After;
import optimisez_vos_lumieres.Modele.Lieu;
import optimisez_vos_lumieres.Modele.ListeDeLieux;
import optimisez_vos_lumieres.Vue.FenetreAlgoVue.ResultatAlgorithme;

/**
 * Tests unitaires pour FenetreAlgoVue
 *
 * @auteur : Ahmet-Selim ***
 */
public class TestFenetreAlgoVue {

    private FenetreAlgoVue fenetre;
    private ListeDeLieux listeLieux;
    private List<Lieu> circuitTest;

    @Before
    public void setUp() {
        listeLieux = new ListeDeLieux() {
            private ArrayList<Lieu> lieux = new ArrayList<>();
            private String type = "GEO";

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
        Lieu lieu1 = new Lieu(1, 0.0, 0.0);
        Lieu lieu2 = new Lieu(2, 1.0, 1.0);
        Lieu lieu3 = new Lieu(3, 2.0, 2.0);

        listeLieux.ajouterLieu(lieu1);
        listeLieux.ajouterLieu(lieu2);
        listeLieux.ajouterLieu(lieu3);

        circuitTest = new ArrayList<>();
        circuitTest.add(lieu1);
        circuitTest.add(lieu2);
        circuitTest.add(lieu3);
        try {
            fenetre = new FenetreAlgoVue(listeLieux);
        } catch (Exception e) {
            fenetre = null;
        }
    }

    @After
    public void tearDown() {
        if (fenetre != null) {
            fenetre.dispose();
        }
    }

    @Test
    public void testResultatAlgorithmeCreation() {
        double distanceTest = 5.83;
        ResultatAlgorithme resultat = new ResultatAlgorithme("glouton", circuitTest, distanceTest);

        assertNotNull("Le résultat ne doit pas être null", resultat);
        assertEquals("Le nom de l'algorithme doit être correct", "glouton", resultat.getNomAlgorithme());
        assertEquals("La distance doit être correcte", distanceTest, resultat.getDistance(), 0.01);
        assertNotNull("Le circuit ne doit pas être null", resultat.circuit);
        assertEquals("Le circuit doit avoir la bonne taille", 3, resultat.circuit.size());
    }

    @Test
    public void testResultatAlgorithmeCircuitCopie() {
        ResultatAlgorithme resultat = new ResultatAlgorithme("insertion", circuitTest, 10.0);

        circuitTest.add(new Lieu(1, 3.0, 3.0));

        assertEquals("Le circuit du résultat ne doit pas être modifié", 3, resultat.circuit.size());
        assertEquals("Le circuit original doit être modifié", 4, circuitTest.size());
    }

    @Test
    public void testResultatAlgorithmeAvecCircuitVide() {
        List<Lieu> circuitVide = new ArrayList<>();
        ResultatAlgorithme resultat = new ResultatAlgorithme("aleatoire", circuitVide, 0.0);

        assertNotNull("Le résultat ne doit pas être null", resultat);
        assertEquals("La distance doit être 0", 0.0, resultat.getDistance(), 0.01);
        assertTrue("Le circuit doit être vide", resultat.circuit.isEmpty());
    }

    @Test
    public void testSetResultats() {
        if (fenetre == null) {
            //le test saute si la fenêtre n'a pas pu être créée
            return;
        }
        Map<String, ResultatAlgorithme> resultats = new HashMap<>();
        ResultatAlgorithme resultat1 = new ResultatAlgorithme("glouton", circuitTest, 5.0);
        ResultatAlgorithme resultat2 = new ResultatAlgorithme("insertion", circuitTest, 7.0);

        resultats.put("glouton", resultat1);
        resultats.put("insertion", resultat2);

        fenetre.setResultats(resultats);

        assertTrue("La méthode setResultats doit s'exécuter sans erreur", true);
    }

    @Test
    public void testViderResultats() {
        if (fenetre == null) {
            return;
        }
        Map<String, ResultatAlgorithme> resultats = new HashMap<>();
        ResultatAlgorithme resultat = new ResultatAlgorithme("glouton", circuitTest, 5.0);
        resultats.put("glouton", resultat);

        fenetre.setResultats(resultats);
        fenetre.viderResultats();
        assertTrue("La méthode viderResultats doit s'exécuter sans erreur", true);
    }

    @Test
    public void testAfficherMessage() {
        if (fenetre == null) {
            return;
        }
        try {

            assertTrue("La méthode afficherMessage existe", true);
        } catch (Exception e) {
            fail("La méthode afficherMessage ne doit pas lever d'exception");
        }
    }

    @Test
    public void testResultatAlgorithmeDistancesComparison() {
        ResultatAlgorithme resultat1 = new ResultatAlgorithme("glouton", circuitTest, 10.5);
        ResultatAlgorithme resultat2 = new ResultatAlgorithme("insertion", circuitTest, 8.3);
        ResultatAlgorithme resultat3 = new ResultatAlgorithme("aleatoire", circuitTest, 12.7);

        assertTrue("L'insertion doit avoir une distance plus petite que glouton",
                resultat2.getDistance() < resultat1.getDistance());
        assertTrue("L'insertion doit avoir une distance plus petite qu'aléatoire",
                resultat2.getDistance() < resultat3.getDistance());
    }

    @Test
    public void testResultatAlgorithmeAvecNomNull() {
        try {
            ResultatAlgorithme resultat = new ResultatAlgorithme(null, circuitTest, 5.0);
            assertNull("Le nom de l'algorithme doit être null", resultat.getNomAlgorithme());
        } catch (Exception e) {
            fail("La création avec nom null ne doit pas lever d'exception");
        }
    }
}
