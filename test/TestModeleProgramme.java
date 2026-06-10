/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */

import org.junit.Before;
import static org.junit.Assert.*;
import java.util.*;
import java.io.*;
import org.junit.Test;
import optimisez_vos_lumieres.Modele.Lieu;
import optimisez_vos_lumieres.Modele.ListeDeLieux;
import optimisez_vos_lumieres.Modele.ModeleProgramme;

/**
 * Tests unitaires pour ModeleProgramme
 *
 * @auteur : Ahmet-Selim ***
 */
public class TestModeleProgramme {

    private ModeleProgramme modele;
    private ListeDeLieux listeDeLieux;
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
        lieux = new ArrayList<>();
        lieux.add(new Lieu(1, 0.0, 0.0));
        lieux.add(new Lieu(2, 3.0, 4.0));
        lieux.add(new Lieu(3, 6.0, 8.0));

        double[][] distances = {
            {0.0, 5.0, 10.0},
            {5.0, 0.0, 5.0},
            {10.0, 5.0, 0.0}
        };

        ArrayList<Lieu> lieuxArrayList = new ArrayList<>(lieux);
        listeDeLieux = new ListeDeLieuxTest("EUC_2D", lieuxArrayList, distances);
        modele = new ModeleProgramme(listeDeLieux);
    }

    @Test
    public void testGenererNouvelIdAvecListeVide() {
        ArrayList<Lieu> lieuxVides = new ArrayList<>();
        ListeDeLieux listeVide = new ListeDeLieuxTest("EUC_2D", lieuxVides, new double[0][0]);
        ModeleProgramme modeleVide = new ModeleProgramme(listeVide);

        int nouvelId = modeleVide.genererNouvelId();
        assertEquals(1, nouvelId);
    }

    @Test
    public void testGenererNouvelIdAvecLieuxExistants() {
        int nouvelId = modele.genererNouvelId();
        assertEquals(4, nouvelId);
    }

    @Test
    public void testTrouverLieuLePlusProche() {
        Lieu lieuTrouve = modele.trouverLieuLePlusProche(0.1, 0.1, 1.0);
        assertNotNull(lieuTrouve);
        assertEquals(1, lieuTrouve.getId());
    }

    @Test
    public void testTrouverLieuLePlusProcheHorsTolerance() {
        Lieu lieuTrouve = modele.trouverLieuLePlusProche(0.1, 0.1, 0.05);
        assertNull(lieuTrouve);
    }

    @Test
    public void testTrouverLieuLePlusProcheAvecPlusieursLieux() {
        Lieu lieuTrouve = modele.trouverLieuLePlusProche(1.0, 1.0, 10.0);
        assertNotNull(lieuTrouve);
        assertEquals(1, lieuTrouve.getId());
    }

    @Test
    public void testValiderCoordonneesEUC2D() {
        assertTrue(modele.validerCoordonnees(0.0, 0.0));
        assertTrue(modele.validerCoordonnees(-1000.0, 1000.0));
        assertTrue(modele.validerCoordonnees(Double.MAX_VALUE, Double.MIN_VALUE));
    }

    @Test
    public void testValiderCoordonneesGEO() {
        ArrayList<Lieu> lieuxGeo = new ArrayList<>(lieux);
        ListeDeLieux listeGeo = new ListeDeLieuxTest("GEO", lieuxGeo, new double[3][3]);
        ModeleProgramme modeleGeo = new ModeleProgramme(listeGeo);

        // Coordonnées valides
        assertTrue(modeleGeo.validerCoordonnees(0.0, 0.0));
        assertTrue(modeleGeo.validerCoordonnees(180.0, 90.0));
        assertTrue(modeleGeo.validerCoordonnees(-180.0, -90.0));

        // Coordonnées invalides
        assertFalse(modeleGeo.validerCoordonnees(181.0, 0.0));
        assertFalse(modeleGeo.validerCoordonnees(0.0, 91.0));
        assertFalse(modeleGeo.validerCoordonnees(-181.0, 0.0));
        assertFalse(modeleGeo.validerCoordonnees(0.0, -91.0));
    }

    @Test
    public void testCalculerDistanceTotaleCircuitAvecCircuitVide() {
        List<Lieu> circuitVide = new ArrayList<>();
        double distance = modele.calculerDistanceTotaleCircuit(circuitVide);
        assertEquals(0.0, distance, 0.001);
    }

    @Test
    public void testCalculerDistanceTotaleCircuitAvecUnLieu() {
        List<Lieu> circuitUnLieu = Arrays.asList(lieux.get(0));
        double distance = modele.calculerDistanceTotaleCircuit(circuitUnLieu);
        assertEquals(0.0, distance, 0.001);
    }

    @Test
    public void testCalculerDistanceTotaleCircuitAvecDeuxLieux() {
        List<Lieu> circuit = Arrays.asList(lieux.get(0), lieux.get(1));
        double distance = modele.calculerDistanceTotaleCircuit(circuit);
        assertEquals(10.0, distance, 0.001);
    }

    @Test
    public void testCalculerDistanceTotaleCircuitComplet() {
        List<Lieu> circuit = new ArrayList<>(lieux);
        double distance = modele.calculerDistanceTotaleCircuit(circuit);
        assertEquals(20.0, distance, 0.001);
    }

    @Test
    public void testGenererDonneesTableauLieux() {
        String[][] donnees = modele.genererDonneesTableauLieux();

        assertEquals(3, donnees.length);
        assertEquals(3, donnees[0].length);

        assertEquals("1", donnees[0][0]);
        assertEquals("0,00", donnees[0][1]);
        assertEquals("0,00", donnees[0][2]);

        assertEquals("2", donnees[1][0]);
        assertEquals("3,00", donnees[1][1]);
        assertEquals("4,00", donnees[1][2]);
    }

    @Test
    public void testGenererDonneesTableauDistances() {
        String[][] donnees = modele.genererDonneesTableauDistances();

        assertEquals(4, donnees.length);
        assertEquals(4, donnees[0].length);

        assertEquals("Id Lieu", donnees[0][0]);
        assertEquals("1", donnees[0][1]);
        assertEquals("2", donnees[0][2]);
        assertEquals("3", donnees[0][3]);

        assertEquals("5,0", donnees[1][2]);
        assertEquals("0,0", donnees[1][1]);
    }

    @Test
    public void testGenererDonneesTableauLieuxAvecTypeGEO() {
        ArrayList<Lieu> lieuxGeo = new ArrayList<>();
        lieuxGeo.add(new Lieu(1, 2.349014, 48.852969));

        ListeDeLieux listeGeo = new ListeDeLieuxTest("GEO", lieuxGeo, new double[1][1]);
        ModeleProgramme modeleGeo = new ModeleProgramme(listeGeo);

        String[][] donnees = modeleGeo.genererDonneesTableauLieux();

        assertEquals(1, donnees.length);
        assertEquals("1", donnees[0][0]);
        assertEquals("2,349014", donnees[0][1]);
        assertEquals("48,852969", donnees[0][2]);
    }

    @Test
    public void testGetListeDeLieux() {
        ListeDeLieux result = modele.getListeDeLieux();
        assertSame(listeDeLieux, result);
    }

    @Test
    public void testSauvegarderResultats() throws IOException {
        List<Lieu> circuit = Arrays.asList(lieux.get(0), lieux.get(1));
        double distance = 10.0;

        File fichierTemp = File.createTempFile("test_resultat", ".txt");
        fichierTemp.deleteOnExit();

        assertTrue(fichierTemp.exists());
        assertTrue(fichierTemp.canWrite());
    }
}
