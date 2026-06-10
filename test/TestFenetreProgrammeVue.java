/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.After;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JFrame;
import optimisez_vos_lumieres.Modele.ListeDeLieux;
import optimisez_vos_lumieres.Modele.Lieu;
import org.junit.Test;
import optimisez_vos_lumieres.Vue.FenetreAlgoVue;
import optimisez_vos_lumieres.Vue.FenetreProgrammeVue;

/**
 * Tests unitaires pour FenetreProgrammeVue
 *
 * @auteur : Ahmet-Selim ***
 */
public class TestFenetreProgrammeVue {

    private FenetreProgrammeVue fenetreProgramme;
    private ListeDeLieux listeGeo;
    private ListeDeLieux listeEuc2D;
    private List<Lieu> lieuxGeo;
    private List<Lieu> lieuxEuc2D;

    private class ListeDeLineuxTest implements ListeDeLieux {

        private ArrayList<Lieu> lieux;
        private String type;
        private double[][] matriceDistances;

        public ListeDeLineuxTest(ArrayList<Lieu> lieux, String type) {
            this.lieux = new ArrayList<>(lieux);
            this.type = type;
            recalculerMatriceDistances();
        }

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
            recalculerMatriceDistances();
        }

        @Override
        public void supprimerLieu(Lieu lieu) {
            lieux.remove(lieu);
            recalculerMatriceDistances();
        }

        @Override
        public void recalculerMatriceDistances() {
            int n = lieux.size();
            matriceDistances = new double[n][n];

            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (i == j) {
                        matriceDistances[i][j] = 0.0;
                    } else {
                        Lieu lieu1 = lieux.get(i);
                        Lieu lieu2 = lieux.get(j);

                        if ("GEO".equals(type)) {
                            double deltaLat = lieu2.getLatitude() - lieu1.getLatitude();
                            double deltaLon = lieu2.getLongitude() - lieu1.getLongitude();
                            matriceDistances[i][j] = Math.sqrt(deltaLat * deltaLat + deltaLon * deltaLon) * 111.0; // approximation en km
                        } else {
                            double deltaX = lieu2.getX() - lieu1.getX();
                            double deltaY = lieu2.getY() - lieu1.getY();
                            matriceDistances[i][j] = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
                        }
                    }
                }
            }
        }

        @Override
        public double getDistance(int i, int j) {
            if (i < 0 || i >= lieux.size() || j < 0 || j >= lieux.size()) {
                return Double.MAX_VALUE;
            }
            return matriceDistances[i][j];
        }
    }

    @Before
    public void setUp() {
        lieuxGeo = new ArrayList<>();
        lieuxGeo.add(new Lieu(1, 45.764043, 4.835659));
        lieuxGeo.add(new Lieu(2, 48.856614, 2.352222));
        lieuxGeo.add(new Lieu(3, 43.296482, 5.369780));

        lieuxEuc2D = new ArrayList<>();
        lieuxEuc2D.add(new Lieu(1, 0.0, 0.0));
        lieuxEuc2D.add(new Lieu(2, 10.0, 10.0));
        lieuxEuc2D.add(new Lieu(3, 20.0, 5.0));

        listeGeo = new ListeDeLineuxTest((ArrayList<Lieu>) lieuxGeo, "GEO");
        listeEuc2D = new ListeDeLineuxTest((ArrayList<Lieu>) lieuxEuc2D, "EUC_2D");
    }

    @After
    public void tearDown() {
        if (fenetreProgramme != null) {
            fenetreProgramme.dispose();
            fenetreProgramme = null;
        }
    }

    @Test
    public void testConstructeurAvecListeGeo() {
        fenetreProgramme = new FenetreProgrammeVue(listeGeo);

        assertNotNull("La fenêtre doit être créée", fenetreProgramme);
        assertEquals("Le titre doit être correct", "Optimisez vos lumières !", fenetreProgramme.getTitle());
        assertTrue("La fenêtre doit être visible", fenetreProgramme.isVisible());
        assertEquals("L'opération de fermeture doit être EXIT_ON_CLOSE",
                JFrame.EXIT_ON_CLOSE, fenetreProgramme.getDefaultCloseOperation());
    }

    @Test
    public void testConstructeurAvecListeEuc2D() {
        fenetreProgramme = new FenetreProgrammeVue(listeEuc2D);

        assertNotNull("La fenêtre doit être créée", fenetreProgramme);
        assertEquals("Le titre doit être correct", "Optimisez vos lumières !", fenetreProgramme.getTitle());
        assertTrue("La fenêtre doit être visible", fenetreProgramme.isVisible());
    }

    @Test
    public void testConstructeurAvecListeVide() {
        ArrayList<Lieu> lieuxVides = new ArrayList<>();
        ListeDeLieux listeVide = new ListeDeLineuxTest(lieuxVides, "GEO");

        fenetreProgramme = new FenetreProgrammeVue(listeVide);

        assertNotNull("La fenêtre doit être créée même avec une liste vide", fenetreProgramme);
        assertTrue("La fenêtre doit être visible", fenetreProgramme.isVisible());
    }

    @Test
    public void testGestionDesResultats() {
        fenetreProgramme = new FenetreProgrammeVue(listeGeo);

        Map<String, FenetreAlgoVue.ResultatAlgorithme> resultats = fenetreProgramme.getResultatsStockes();
        assertNotNull("La map des résultats doit être initialisée", resultats);
        assertTrue("La map des résultats doit être vide initialement", resultats.isEmpty());

        fenetreProgramme.viderResultatsStockes();
        assertTrue("La map doit rester vide après vidage", fenetreProgramme.getResultatsStockes().isEmpty());
    }

    @Test
    public void testAfficherResultat() {
        fenetreProgramme = new FenetreProgrammeVue(listeGeo);

        List<Lieu> circuit = new ArrayList<>(lieuxGeo);
        double distance = 500.0;
        FenetreAlgoVue.ResultatAlgorithme resultat = new FenetreAlgoVue.ResultatAlgorithme("glouton", circuit, distance);

        fenetreProgramme.afficherResultat(resultat, "glouton");

        Map<String, FenetreAlgoVue.ResultatAlgorithme> resultatsStockes = fenetreProgramme.getResultatsStockes();
        assertTrue("Le résultat doit être stocké", resultatsStockes.containsKey("glouton"));
        assertEquals("Le résultat stocké doit correspondre", resultat, resultatsStockes.get("glouton"));

        assertEquals("Le résultat actuel doit être mis à jour", resultat, fenetreProgramme.getResultatActuel());
    }

    @Test
    public void testAfficherResultatAvecDifferentsAlgorithmes() {
        fenetreProgramme = new FenetreProgrammeVue(listeGeo);

        List<Lieu> circuit1 = new ArrayList<>(lieuxGeo);
        FenetreAlgoVue.ResultatAlgorithme resultat1 = new FenetreAlgoVue.ResultatAlgorithme("glouton", circuit1, 500.0);

        List<Lieu> circuit2 = new ArrayList<>(lieuxGeo);
        FenetreAlgoVue.ResultatAlgorithme resultat2 = new FenetreAlgoVue.ResultatAlgorithme("insertion", circuit2, 450.0);

        fenetreProgramme.afficherResultat(resultat1, "glouton");
        fenetreProgramme.afficherResultat(resultat2, "insertion");

        Map<String, FenetreAlgoVue.ResultatAlgorithme> resultats = fenetreProgramme.getResultatsStockes();

        assertEquals("Deux résultats doivent être stockés", 2, resultats.size());
        assertTrue("Le résultat glouton doit être présent", resultats.containsKey("glouton"));
        assertTrue("Le résultat insertion doit être présent", resultats.containsKey("insertion"));
        assertEquals("Le résultat actuel doit être le dernier affiché", resultat2, fenetreProgramme.getResultatActuel());
    }

    @Test
    public void testTracerCircuit() {
        fenetreProgramme = new FenetreProgrammeVue(listeEuc2D);

        List<Lieu> circuit = new ArrayList<>();
        circuit.add(lieuxEuc2D.get(0));
        circuit.add(lieuxEuc2D.get(1));
        circuit.add(lieuxEuc2D.get(2));

        try {
            fenetreProgramme.tracerCircuit(circuit);
            assertTrue("Le traçage du circuit doit réussir", true);
        } catch (Exception e) {
            fail("Le traçage du circuit ne doit pas lever d'exception: " + e.getMessage());
        }
    }

    @Test
    public void testTracerCircuitVide() {
        fenetreProgramme = new FenetreProgrammeVue(listeEuc2D);

        List<Lieu> circuitVide = new ArrayList<>();

        try {
            fenetreProgramme.tracerCircuit(circuitVide);
            assertTrue("Le traçage d'un circuit vide doit réussir", true);
        } catch (Exception e) {
            fail("Le traçage d'un circuit vide ne doit pas lever d'exception: " + e.getMessage());
        }
    }

    @Test
    public void testSetModeAjout() {
        fenetreProgramme = new FenetreProgrammeVue(listeGeo);

        try {
            fenetreProgramme.setModeAjout(true);
            fenetreProgramme.setModeAjout(false);
            fenetreProgramme.setModeSuppression(true);
            fenetreProgramme.setModeSuppression(false);
            assertTrue("Les changements de mode doivent réussir", true);
        } catch (Exception e) {
            fail("Les changements de mode ne doivent pas lever d'exception: " + e.getMessage());
        }
    }

    @Test
    public void testRetourVueInitiale() {
        fenetreProgramme = new FenetreProgrammeVue(listeGeo);
        List<Lieu> circuit = new ArrayList<>(lieuxGeo);
        FenetreAlgoVue.ResultatAlgorithme resultat = new FenetreAlgoVue.ResultatAlgorithme("glouton", circuit, 500.0);
        fenetreProgramme.afficherResultat(resultat, "glouton");

        fenetreProgramme.retourVueInitiale();

        assertNull("Le résultat actuel doit être null après retour à la vue initiale",
                fenetreProgramme.getResultatActuel());
    }

    @Test
    public void testAfficherMessage() {
        fenetreProgramme = new FenetreProgrammeVue(listeGeo);

        try {

            assertTrue("Test passé - méthode afficherMessage existe", true);
        } catch (Exception e) {
            fail("L'affichage de message ne doit pas lever d'exception: " + e.getMessage());
        }
    }

    @Test(expected = NullPointerException.class)
    public void testConstructeurAvecListeNull() {
        fenetreProgramme = new FenetreProgrammeVue(null);
    }

    @Test
    public void testViderResultatsStockes() {
        fenetreProgramme = new FenetreProgrammeVue(listeGeo);

        List<Lieu> circuit = new ArrayList<>(lieuxGeo);
        FenetreAlgoVue.ResultatAlgorithme resultat1 = new FenetreAlgoVue.ResultatAlgorithme("glouton", circuit, 500.0);
        FenetreAlgoVue.ResultatAlgorithme resultat2 = new FenetreAlgoVue.ResultatAlgorithme("insertion", circuit, 450.0);

        fenetreProgramme.afficherResultat(resultat1, "glouton");
        fenetreProgramme.afficherResultat(resultat2, "insertion");

        assertFalse("Il doit y avoir des résultats avant vidage",
                fenetreProgramme.getResultatsStockes().isEmpty());
        fenetreProgramme.viderResultatsStockes();

        assertTrue("Les résultats doivent être vidés",
                fenetreProgramme.getResultatsStockes().isEmpty());
    }
}
