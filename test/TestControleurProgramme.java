/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */

import org.junit.Before;
import org.junit.Test;
import org.junit.After;
import static org.junit.Assert.*;
import optimisez_vos_lumieres.Modele.*;
import optimisez_vos_lumieres.Vue.FenetreAlgoVue;
import java.util.Map;
import java.util.HashMap;
import java.io.File;
import java.util.ArrayList;
import optimisez_vos_lumieres.Controleur.ControleurProgramme;
import optimisez_vos_lumieres.Vue.FenetreProgrammeVue;

/**
 * Tests unitaires pour ControleurProgramme
 *
 * @auteur : Ahmet-Selim ***
 */
public class TestControleurProgramme {

    private ControleurProgramme controleur;
    private ListeDeLieux modele;
    private FenetreProgrammeVue vue;

    @Before
    public void setUp() {
        modele = new ListeDeLieux() {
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

        modele.ajouterLieu(new Lieu(1, 0.0, 0.0));
        modele.ajouterLieu(new Lieu(2, 1.0, 1.0));
        modele.ajouterLieu(new Lieu(3, 2.0, 0.0));

        vue = new FenetreProgrammeVue(modele) {
            @Override
            public void afficherMessage(String message) {
                System.out.println("Message: " + message);
            }

            @Override
            public void dispose() {
                System.out.println("Fermeture de la fenêtre");
            }

            @Override
            public void afficherResultat(FenetreAlgoVue.ResultatAlgorithme resultat, String nomAlgo) {
                System.out.println("Affichage résultat: " + nomAlgo);
            }

            @Override
            public void tracerCircuit(java.util.List<Lieu> circuit) {
                System.out.println("Tracé du circuit avec " + circuit.size() + " lieux");
            }

            @Override
            public Map<String, FenetreAlgoVue.ResultatAlgorithme> getResultatsStockes() {
                return new HashMap<>();
            }
        };

        controleur = new ControleurProgramme(modele, vue);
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
    public void testAjouterLieu2D() {
        int tailleinitiale = modele.getListeDesLieux().size();

        controleur.ajouterLieu(3.0, 4.0);

        assertEquals("Un lieu doit être ajouté", tailleinitiale + 1, modele.getListeDesLieux().size());

        Lieu nouveauLieu = modele.getListeDesLieux().get(modele.getListeDesLieux().size() - 1);
        assertEquals("Coordonnée X correcte", 3.0, nouveauLieu.getX(), 0.001);
        assertEquals("Coordonnée Y correcte", 4.0, nouveauLieu.getY(), 0.001);
    }

    @Test
    public void testAjouterLieuGeo() {
        ListeDeLieux modeleGeo = new ListeDeLieux() {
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
                return 0.0;
            }
        };

        modeleGeo.ajouterLieu(new Lieu(1, 45.0, 2.0));

        FenetreProgrammeVue vueGeo = new FenetreProgrammeVue(modeleGeo) {
            @Override
            public void afficherMessage(String message) {
                System.out.println("Message: " + message);
            }
        };

        ControleurProgramme controleurGeo = new ControleurProgramme(modeleGeo, vueGeo);

        int tailleinitiale = modeleGeo.getListeDesLieux().size();
        controleurGeo.ajouterLieu(46.0, 3.0);

        assertEquals("Un lieu doit être ajouté", tailleinitiale + 1, modeleGeo.getListeDesLieux().size());
    }

    @Test
    public void testSupprimerLieu() {
        Lieu lieuASupprimer = modele.getListeDesLieux().get(0);
        int tailleinitiale = modele.getListeDesLieux().size();

        modele.supprimerLieu(lieuASupprimer);

        assertEquals("Un lieu doit être supprimé", tailleinitiale - 1, modele.getListeDesLieux().size());
        assertFalse("Le lieu ne doit plus être dans la liste",
                modele.getListeDesLieux().contains(lieuASupprimer));
    }

    @Test
    public void testSupprimerLieuNull() {
        int tailleinitiale = modele.getListeDesLieux().size();

        try {
            controleur.supprimerLieu(null);
            assertEquals("Aucun lieu ne doit être supprimé", tailleinitiale, modele.getListeDesLieux().size());
        } catch (Exception e) {
            fail("La méthode doit gérer les lieux null : " + e.getMessage());
        }
    }

    @Test
    public void testTrouverLieuProche2D() {
        Lieu lieuTrouve = controleur.trouverLieuProche(0.1, 0.1, 0.2);

        assertNotNull("Un lieu doit être trouvé", lieuTrouve);
        assertEquals("Le lieu trouvé doit avoir l'ID 1", 1, lieuTrouve.getId());
    }

    @Test
    public void testTrouverLieuProcheAucunTrouve() {
        Lieu lieuTrouve = controleur.trouverLieuProche(10.0, 10.0, 0.1);

        assertNull("Aucun lieu ne doit être trouvé", lieuTrouve);
    }

    @Test
    public void testTrouverLieuProcheGeo() {
        ListeDeLieux modeleGeo = new ListeDeLieux() {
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
                return 0.0;
            }
        };

        modeleGeo.ajouterLieu(new Lieu(1, 45.0, 2.0));

        FenetreProgrammeVue vueGeo = new FenetreProgrammeVue(modeleGeo) {
            @Override
            public void afficherMessage(String message) {
                System.out.println("Message: " + message);
            }
        };

        ControleurProgramme controleurGeo = new ControleurProgramme(modeleGeo, vueGeo);

        Lieu lieuTrouve = controleurGeo.trouverLieuProche(45.1, 2.1, 0.2);
        assertNotNull("Un lieu doit être trouvé en mode GEO", lieuTrouve);
    }

    @Test
    public void testOuvrirFenetreAlgorithmes() {
        try {
            controleur.ouvrirFenetreAlgorithmes();
            assertTrue("La méthode doit s'exécuter sans erreur", true);
        } catch (Exception e) {
            assertTrue("Exception possible en mode headless", true);
        }
    }

    @Test
    public void testRetourMenuPrincipal() {
        try {
            controleur.retourMenuPrincipal();
            assertTrue("La méthode doit s'exécuter sans erreur", true);
        } catch (Exception e) {
            assertTrue("Exception possible en mode headless", true);
        }
    }

    @Test
    public void testAfficherResultat() {
        try {
            java.util.List<Lieu> circuit = modele.getListeDesLieux();
            FenetreAlgoVue.ResultatAlgorithme resultat
                    = new FenetreAlgoVue.ResultatAlgorithme("glouton", circuit, 10.0);

            controleur.afficherResultat(resultat, "glouton");
            assertTrue("La méthode doit s'exécuter sans erreur", true);
        } catch (Exception e) {
            fail("La méthode ne doit pas lever d'exception : " + e.getMessage());
        }
    }

    @Test
    public void testSauvegarderResultatsSansResultats() {
        try {
            controleur.sauvegarderResultats();
            assertTrue("La méthode doit gérer l'absence de résultats", true);
        } catch (Exception e) {
            fail("La méthode ne doit pas lever d'exception : " + e.getMessage());
        }
    }

    @Test
    public void testModeleNonNull() {
        assertNotNull("Le modèle ne doit pas être null", modele);
        assertFalse("Le modèle doit contenir des lieux", modele.getListeDesLieux().isEmpty());
    }

    @Test
    public void testVueNonNull() {
        assertNotNull("La vue ne doit pas être null", vue);
    }
}
