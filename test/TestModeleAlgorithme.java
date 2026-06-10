/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import optimisez_vos_lumieres.Modele.Lieu;
import optimisez_vos_lumieres.Modele.ListeDeLieux;
import optimisez_vos_lumieres.Modele.ModeleAlgorithme;

/**
 * Tests unitaires pour ModeleAlgorithme
 *
 * @auteur : Ahmet-Selim ***
 */
public class TestModeleAlgorithme {

    private ListeDeLieux contexte;
    private List<Lieu> lieux;

    private static class ListeDeLieuxTest implements ListeDeLieux {

        private ArrayList<Lieu> lieux;
        private String type;
        private double[][] distances;

        public ListeDeLieuxTest(String type, ArrayList<Lieu> lieux, double[][] distances) {
            this.type = type;
            this.lieux = new ArrayList<>(lieux);
            this.distances = distances;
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
        }

        @Override
        public void supprimerLieu(Lieu lieu) {
            lieux.remove(lieu);
        }

        @Override
        public void recalculerMatriceDistances() {
            // Implémentation vide pour les tests
        }

        @Override
        public double getDistance(int i, int j) {
            if (i >= 0 && i < distances.length && j >= 0 && j < distances[i].length) {
                return distances[i][j];
            }
            return 0.0;
        }
    }

    @Before
    public void setUp() {
        ArrayList<Lieu> lieuComplet = new ArrayList<>();
        lieuComplet.add(new Lieu(1, 0.0, 0.0));
        lieuComplet.add(new Lieu(2, 1.0, 0.0));
        lieuComplet.add(new Lieu(3, 1.0, 1.0));
        lieuComplet.add(new Lieu(4, 0.0, 1.0));

        double[][] distances = {
            {0.0, 1.0, Math.sqrt(2), 1.0},
            {1.0, 0.0, 1.0, Math.sqrt(2)},
            {Math.sqrt(2), 1.0, 0.0, 1.0},
            {1.0, Math.sqrt(2), 1.0, 0.0}
        };

        contexte = new ListeDeLieuxTest("EUC_2D", lieuComplet, distances);
        lieux = new ArrayList<>(lieuComplet);
    }

    @Test
    public void testCalculerDistanceTotaleAvecCircuitVide() {
        List<Lieu> circuitVide = new ArrayList<>();
        double distance = ModeleAlgorithme.calculerDistanceTotale(circuitVide, contexte);
        assertEquals(0.0, distance, 0.001);
    }

    @Test
    public void testCalculerDistanceTotaleAvecUnSeulLieu() {
        List<Lieu> circuitUnLieu = Arrays.asList(lieux.get(0));
        double distance = ModeleAlgorithme.calculerDistanceTotale(circuitUnLieu, contexte);
        assertEquals(0.0, distance, 0.001);
    }

    @Test
    public void testCalculerDistanceTotaleAvecDeuxLieux() {
        List<Lieu> circuitDeuxLieux = Arrays.asList(lieux.get(0), lieux.get(1));
        double distance = ModeleAlgorithme.calculerDistanceTotale(circuitDeuxLieux, contexte);
        assertEquals(2.0, distance, 0.001);
    }

    @Test
    public void testCalculerDistanceTotaleCircuitComplet() {
        List<Lieu> circuit = Arrays.asList(lieux.get(0), lieux.get(1), lieux.get(2), lieux.get(3));
        double distance = ModeleAlgorithme.calculerDistanceTotale(circuit, contexte);
        assertEquals(4.0, distance, 0.001);
    }

    @Test
    public void testAleatoire() {
        List<Lieu> resultat = ModeleAlgorithme.aleatoire(lieux, contexte);

        assertEquals(lieux.size(), resultat.size());

        Set<Integer> idsUniques = new HashSet<>();
        for (Lieu lieu : resultat) {
            idsUniques.add(lieu.getId());
        }
        assertEquals(lieux.size(), idsUniques.size());
        for (Lieu lieu : lieux) {
            assertTrue(resultat.contains(lieu));
        }
    }

    @Test
    public void testAleatoireAvecListeVide() {
        List<Lieu> lieuxVides = new ArrayList<>();
        List<Lieu> resultat = ModeleAlgorithme.aleatoire(lieuxVides, contexte);
        assertTrue(resultat.isEmpty());
    }

    @Test
    public void testGlouton() {
        List<Lieu> resultat = ModeleAlgorithme.glouton(lieux, contexte);

        assertEquals(lieux.size(), resultat.size());

        assertEquals(lieux.get(0), resultat.get(0));

        Set<Integer> idsUniques = new HashSet<>();
        for (Lieu lieu : resultat) {
            idsUniques.add(lieu.getId());
        }
        assertEquals(lieux.size(), idsUniques.size());
    }

    @Test
    public void testGloutonAvecListeVide() {
        List<Lieu> lieuxVides = new ArrayList<>();
        List<Lieu> resultat = ModeleAlgorithme.glouton(lieuxVides, contexte);
        assertTrue(resultat.isEmpty());
    }

    @Test
    public void testInsertion() {
        List<Lieu> resultat = ModeleAlgorithme.insertion(lieux, contexte);

        assertEquals(lieux.size(), resultat.size());

        assertEquals(lieux.get(0), resultat.get(0));

        Set<Integer> idsUniques = new HashSet<>();
        for (Lieu lieu : resultat) {
            idsUniques.add(lieu.getId());
        }
        assertEquals(lieux.size(), idsUniques.size());
    }

    @Test
    public void testInsertionAvecUnSeulLieu() {
        List<Lieu> unLieu = Arrays.asList(lieux.get(0));
        List<Lieu> resultat = ModeleAlgorithme.insertion(unLieu, contexte);
        assertEquals(1, resultat.size());
        assertEquals(lieux.get(0), resultat.get(0));
    }

    @Test
    public void testMeilleurAlgo() {
        List<Lieu> resultat = ModeleAlgorithme.meilleurAlgo(lieux, contexte);

        assertEquals(lieux.size(), resultat.size());

        Set<Integer> idsUniques = new HashSet<>();
        for (Lieu lieu : resultat) {
            idsUniques.add(lieu.getId());
        }
        assertEquals(lieux.size(), idsUniques.size());

        double distance = ModeleAlgorithme.calculerDistanceTotale(resultat, contexte);
        assertTrue(distance > 0);
        assertTrue(distance < Double.MAX_VALUE);
    }

    @Test
    public void testMeilleurAlgoAvecPeuDeLieux() {
        List<Lieu> deuxLieux = Arrays.asList(lieux.get(0), lieux.get(1));
        List<Lieu> resultat = ModeleAlgorithme.meilleurAlgo(deuxLieux, contexte);
        assertEquals(2, resultat.size());
    }

    @Test
    public void testTesterTousLesPointsDeDepartAvecGlouton() {
        List<Lieu> resultat = ModeleAlgorithme.testerTousLesPointsDeDepart(lieux, contexte, "glouton");

        assertNotNull(resultat);
        assertEquals(lieux.size(), resultat.size());

        Set<Integer> idsUniques = new HashSet<>();
        for (Lieu lieu : resultat) {
            idsUniques.add(lieu.getId());
        }
        assertEquals(lieux.size(), idsUniques.size());
    }

    @Test
    public void testTesterTousLesPointsDeDepartAvecAlgorithmeInconnu() {
        List<Lieu> resultat = ModeleAlgorithme.testerTousLesPointsDeDepart(lieux, contexte, "inexistant");
        assertNull(resultat);
    }

}
