/**
 * @file ConfigurazioneTest.java
 * @brief Test di unita per la classe Configurazione.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ConfigurazioneTest {

    private Configurazione configurazione;

    @BeforeEach
    public void setUp() {
        configurazione = Configurazione.predefinita();
    }

    /**
     * @brief Crea un insieme di domini compatibile con Java 8.
     */
    private Set<String> domini(String... valori) {
        return new HashSet<>(Arrays.asList(valori));
    }

    // ---------- Configurazione predefinita (ED5) ----------

    @Test
    public void predefinitaHaFasciaDalleOttoAlleVenti() {
        assertEquals(LocalTime.of(8, 0), configurazione.getOrarioMinimo());
        assertEquals(LocalTime.of(20, 0), configurazione.getOrarioMassimo());
    }

    @Test
    public void predefinitaAmmetteSoloIlDominioUnisa() {
        assertEquals(Collections.singleton("unisa.it"), configurazione.getDominiAmmessi());
    }

    // ---------- Costruttore ----------

    @Test
    public void costruttoreConParametriValidiLiConserva() {
        Configurazione c = new Configurazione(LocalTime.of(9, 0), LocalTime.of(18, 0),
                domini("unisa.it", "studenti.unisa.it"));
        assertEquals(LocalTime.of(9, 0), c.getOrarioMinimo());
        assertEquals(LocalTime.of(18, 0), c.getOrarioMassimo());
        assertEquals(domini("unisa.it", "studenti.unisa.it"), c.getDominiAmmessi());
    }

    @Test
    public void costruttoreRifiutaOrarioMassimoPrecedenteAlMinimo() {
        assertThrows(IllegalArgumentException.class, () ->
                new Configurazione(LocalTime.of(20, 0), LocalTime.of(8, 0), domini("unisa.it")));
    }

    @Test
    public void costruttoreRifiutaOrariUguali() {
        assertThrows(IllegalArgumentException.class, () ->
                new Configurazione(LocalTime.of(8, 0), LocalTime.of(8, 0), domini("unisa.it")));
    }

    @Test
    public void costruttoreRifiutaOrariNulli() {
        assertThrows(IllegalArgumentException.class, () ->
                new Configurazione(null, LocalTime.of(20, 0), domini("unisa.it")));
        assertThrows(IllegalArgumentException.class, () ->
                new Configurazione(LocalTime.of(8, 0), null, domini("unisa.it")));
    }

    @Test
    public void costruttoreRifiutaInsiemeDiDominiVuotoONullo() {
        assertThrows(IllegalArgumentException.class, () ->
                new Configurazione(LocalTime.of(8, 0), LocalTime.of(20, 0), new HashSet<>()));
        assertThrows(IllegalArgumentException.class, () ->
                new Configurazione(LocalTime.of(8, 0), LocalTime.of(20, 0), null));
    }

    /**
     * @brief Verifica la copia difensiva: modificare l'insieme passato al costruttore
     *        non deve cambiare la configurazione.
     */
    @Test
    public void modificareLInsiemeOriginaleNonCambiaLaConfigurazione() {
        Set<String> originale = domini("unisa.it");
        Configurazione c = new Configurazione(LocalTime.of(8, 0), LocalTime.of(20, 0), originale);

        originale.add("gmail.com");
        originale.remove("unisa.it");

        assertEquals(domini("unisa.it"), c.getDominiAmmessi());
        assertTrue(c.isDominioAmmesso("mario.rossi@unisa.it"));
        assertFalse(c.isDominioAmmesso("mario@gmail.com"));
    }

    /**
     * @brief Verifica che l'insieme restituito non permetta di modificare la configurazione.
     */
    @Test
    public void getDominiAmmessiRestituisceUnInsiemeNonModificabile() {
        Set<String> restituito = configurazione.getDominiAmmessi();
        assertThrows(UnsupportedOperationException.class, () -> restituito.add("gmail.com"));
        assertThrows(UnsupportedOperationException.class, () -> restituito.clear());
    }

    // ---------- isFasciaAmmessa (FI23) ----------

    @Test
    public void fasciaInternaEAmmessa() {
        assertTrue(configurazione.isFasciaAmmessa(LocalTime.of(9, 0), LocalTime.of(11, 0)));
    }

    @Test
    public void fasciaCheCoincideConGliEstremiEAmmessa() {
        assertTrue(configurazione.isFasciaAmmessa(LocalTime.of(8, 0), LocalTime.of(20, 0)));
    }

    @Test
    public void inizioPrimaDellOrarioMinimoNonEAmmesso() {
        assertFalse(configurazione.isFasciaAmmessa(LocalTime.of(7, 59), LocalTime.of(10, 0)));
    }

    @Test
    public void fineDopoLOrarioMassimoNonEAmmessa() {
        assertFalse(configurazione.isFasciaAmmessa(LocalTime.of(18, 0), LocalTime.of(20, 1)));
    }

    @Test
    public void fasciaDiDurataNullaNonEAmmessa() {
        assertFalse(configurazione.isFasciaAmmessa(LocalTime.of(10, 0), LocalTime.of(10, 0)));
    }

    @Test
    public void fineAntecedenteAllInizioNonEAmmessa() {
        assertFalse(configurazione.isFasciaAmmessa(LocalTime.of(11, 0), LocalTime.of(9, 0)));
    }

    // ---------- isDominioAmmesso (ED2.1, ED5.2) ----------

    @Test
    public void emailDelDominioAmmessoEAccettata() {
        assertTrue(configurazione.isDominioAmmesso("mario.rossi@unisa.it"));
    }

    @Test
    public void controlloDelDominioIgnoraMaiuscoleEMinuscole() {
        assertTrue(configurazione.isDominioAmmesso("Mario.Rossi@UNISA.IT"));
    }

    @Test
    public void spaziAgliEstremiDellEmailVengonoIgnorati() {
        assertTrue(configurazione.isDominioAmmesso("  mario.rossi@unisa.it  "));
    }

    /**
     * @brief Un dominio configurato con la "@" iniziale viene normalizzato (`ED5.2`).
     */
    @Test
    public void dominioConfiguratoConChiocciolaEAccettato() {
        Configurazione c = new Configurazione(LocalTime.of(8, 0), LocalTime.of(20, 0),
                domini("@unisa.it"));
        assertTrue(c.isDominioAmmesso("mario.rossi@unisa.it"));
    }

    @Test
    public void emailDiAltroDominioERifiutata() {
        assertFalse(configurazione.isDominioAmmesso("mario@gmail.com"));
    }

    /**
     * @brief Un dominio che termina come quello ammesso non deve essere accettato.
     */
    @Test
    public void dominioCheTerminaConQuelloAmmessoERifiutato() {
        assertFalse(configurazione.isDominioAmmesso("mario@nonunisa.it"));
    }

    @Test
    public void sottodominioNonConfiguratoERifiutato() {
        assertFalse(configurazione.isDominioAmmesso("mario@studenti.unisa.it"));
    }

    @Test
    public void emailSenzaChiocciolaERifiutata() {
        assertFalse(configurazione.isDominioAmmesso("mario.rossi.unisa.it"));
    }

    @Test
    public void emailNullaERifiutata() {
        assertFalse(configurazione.isDominioAmmesso(null));
    }

    @Test
    public void conPiuDominiConfiguratiSonoAccettatiTutti() {
        Configurazione c = new Configurazione(LocalTime.of(8, 0), LocalTime.of(20, 0),
                domini("unisa.it", "studenti.unisa.it"));
        assertTrue(c.isDominioAmmesso("mario@unisa.it"));
        assertTrue(c.isDominioAmmesso("luca@studenti.unisa.it"));
        assertFalse(c.isDominioAmmesso("anna@gmail.com"));
    }
}