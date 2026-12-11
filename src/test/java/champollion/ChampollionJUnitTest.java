package champollion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class ChampollionJUnitTest {
    private Enseignant e;
    private UE uml, java;
    private Salle salle;

    @BeforeEach
    void setUp() {
        e = new Enseignant("Untel", "untel@example.com");
        uml = new UE("UML");
        java = new UE("Java");
        salle = new Salle("A101", 30);
    }

    private Intervention intervention(UE ue, TypeIntervention type, int duree) {
        return new Intervention(LocalDate.of(2027, 1, 20), 8, duree, ue, salle, type);
    }

    @Test void nouvelEnseignantAZeroHeureEtEstEnSousService() {
        assertEquals(0, e.heuresPrevues());
        assertEquals(0, e.heuresPrevuesPourUE(uml));
        assertTrue(e.enSousService());
    }

    @Test void ajouteEtCumuleEnseignementsMemeUe() {
        e.ajouteEnseignement(uml, 0, 10, 0);
        e.ajouteEnseignement(uml, 0, 20, 0);
        assertEquals(30, e.heuresPrevuesPourUE(uml));
        assertEquals(30, e.heuresPrevues());
    }

    @Test void calculeEquivalentsTDEtArrondit() {
        e.ajouteEnseignement(uml, 2, 1, 1); // 3 + 1 + 0,75 = 4,75 -> 5
        assertEquals(5, e.heuresPrevuesPourUE(uml));
        assertEquals(5, e.heuresPrevues());
    }

    @Test void arronditAEntierLePlusProcheVersLeHaut() {
        e.ajouteEnseignement(uml, 1, 0, 0); // 1,5
        assertEquals(2, e.heuresPrevues());
    }

    @Test void totalAdditionneLesUeMaisChaqueUeEstCalculee() {
        e.ajouteEnseignement(uml, 1, 0, 0); // 1,5
        e.ajouteEnseignement(java, 0, 0, 1); // 0,75
        assertEquals(2, e.heuresPrevues());
        assertEquals(1, e.heuresPrevuesPourUE(java));
    }

    @Test void seuilSousServiceEstStrictementInferieurA192() {
        e.ajouteEnseignement(uml, 0, 191, 0);
        assertTrue(e.enSousService());
        e = new Enseignant("Untel", "untel@example.com");
        e.ajouteEnseignement(uml, 0, 192, 0);
        assertFalse(e.enSousService());
    }

    @Test void interventionAccepteeEtResteEstMisAJour() {
        e.ajouteEnseignement(uml, 2, 3, 4);
        e.ajouteIntervention(intervention(uml, TypeIntervention.CM, 2));
        e.ajouteIntervention(intervention(uml, TypeIntervention.TD, 1));
        e.ajouteIntervention(intervention(uml, TypeIntervention.TP, 4));
        assertEquals(0, e.resteAPlanifier(uml, TypeIntervention.CM));
        assertEquals(2, e.resteAPlanifier(uml, TypeIntervention.TD));
        assertEquals(0, e.resteAPlanifier(uml, TypeIntervention.TP));
    }

    @Test void interventionsSeCumulentEtLeDernierDepassementEstRefuse() {
        e.ajouteEnseignement(uml, 0, 3, 0);
        e.ajouteIntervention(intervention(uml, TypeIntervention.TD, 2));
        assertThrows(IllegalArgumentException.class,
                () -> e.ajouteIntervention(intervention(uml, TypeIntervention.TD, 2)));
        assertEquals(1, e.resteAPlanifier(uml, TypeIntervention.TD));
    }

    @Test void depassementSansServicePrevuEstRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> e.ajouteIntervention(intervention(uml, TypeIntervention.CM, 1)));
    }

    @Test void dureeNulleOuNegativeEstRefusee() {
        e.ajouteEnseignement(uml, 2, 0, 0);
        assertThrows(IllegalArgumentException.class,
                () -> e.ajouteIntervention(intervention(uml, TypeIntervention.CM, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> e.ajouteIntervention(intervention(uml, TypeIntervention.CM, -1)));
    }

    @Test void interventionsAutresUeEtAutresTypesNeSontPasConfondus() {
        e.ajouteEnseignement(uml, 0, 2, 0);
        e.ajouteEnseignement(java, 0, 1, 0);
        e.ajouteIntervention(intervention(uml, TypeIntervention.TD, 2));
        assertEquals(1, e.resteAPlanifier(java, TypeIntervention.TD));
        assertEquals(0, e.resteAPlanifier(uml, TypeIntervention.CM));
    }


    @Test void resteEstTotalQuandAucunServiceNExistePourCetteUe() {
        assertEquals(0, e.resteAPlanifier(java, TypeIntervention.TD));
    }

    @Test void interventionAnnuleeNeConsommePasLeService() {
        e.ajouteEnseignement(uml, 0, 2, 0);
        Intervention annulee = intervention(uml, TypeIntervention.TD, 2);
        annulee.annuler();
        e.ajouteIntervention(annulee);
        assertEquals(2, e.resteAPlanifier(uml, TypeIntervention.TD));
        // Une intervention active de 2 h doit encore pouvoir être ajoutée.
        e.ajouteIntervention(intervention(uml, TypeIntervention.TD, 2));
        assertEquals(0, e.resteAPlanifier(uml, TypeIntervention.TD));
    }

    @Test void cumulDesInterventionsIgnoreLesAutresUeEtLesAutresTypes() {
        e.ajouteEnseignement(uml, 0, 2, 2);
        e.ajouteEnseignement(java, 0, 1, 0);
        e.ajouteIntervention(intervention(uml, TypeIntervention.TD, 1));
        e.ajouteIntervention(intervention(uml, TypeIntervention.TP, 2));
        // L'intervention TD de UML ne doit pas compter pour Java.
        e.ajouteIntervention(intervention(java, TypeIntervention.TD, 1));
        assertEquals(1, e.resteAPlanifier(uml, TypeIntervention.TD));
        assertEquals(0, e.resteAPlanifier(uml, TypeIntervention.TP));
    }

    @Test void nullsSontRefuses() {
        assertThrows(NullPointerException.class, () -> e.ajouteEnseignement(null, 1, 1, 1));
        assertThrows(NullPointerException.class, () -> e.ajouteIntervention(null));
        assertThrows(NullPointerException.class, () -> e.resteAPlanifier(null, TypeIntervention.TD));
        assertThrows(NullPointerException.class, () -> e.resteAPlanifier(uml, null));
        Intervention sansUe = new Intervention(LocalDate.now(), 8, 1, null, salle, TypeIntervention.TD);
        assertThrows(NullPointerException.class, () -> e.ajouteIntervention(sansUe));
        Intervention sansType = new Intervention(LocalDate.now(), 8, 1, uml, salle, null);
        assertThrows(NullPointerException.class, () -> e.ajouteIntervention(sansType));
    }
}