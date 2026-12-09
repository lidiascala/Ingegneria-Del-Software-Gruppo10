/**
 * @file SovrapposizioneExceptionTest.java
 * @brief Test di unita per la classe SovrapposizioneException.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SovrapposizioneExceptionTest {

    private Conflitto conflittoDel15;
    private Conflitto conflittoDel22;
    private Conflitto conflittoDel29;

    @BeforeEach
    public void setUp() {
        conflittoDel15 = conflitto(LocalDate.of(2026, 12, 15));
        conflittoDel22 = conflitto(LocalDate.of(2026, 12, 22));
        conflittoDel29 = conflitto(LocalDate.of(2026, 12, 29));
    }

    /**
     * @brief Crea un conflitto di aula occupata nella data indicata.
     */
    private Conflitto conflitto(LocalDate data) {
        Aula aula = new Aula("P1", "Aula P1", "Edificio F", 0, 50);
        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Prenotazione esistente = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi", 30,
                data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        return new Conflitto(CausaConflitto.AULA_OCCUPATA, data,
                Collections.singletonList(esistente));
    }

    @Test
    public void getConflittiRestituisceTuttiIConflitti() {
        List<Conflitto> conflitti = new ArrayList<>();
        conflitti.add(conflittoDel15);
        conflitti.add(conflittoDel22);
        SovrapposizioneException e = new SovrapposizioneException(conflitti);
        assertEquals(2, e.getConflitti().size());
        assertTrue(e.getConflitti().contains(conflittoDel15));
        assertTrue(e.getConflitti().contains(conflittoDel22));
    }

    /**
     * @brief Verifica che i conflitti siano restituiti ordinati per data (`FI25`, `FI13.2`).
     */
    @Test
    public void getConflittiRestituisceIConflittiOrdinatiPerData() {
        List<Conflitto> disordinati = new ArrayList<>();
        disordinati.add(conflittoDel29);
        disordinati.add(conflittoDel15);
        disordinati.add(conflittoDel22);

        SovrapposizioneException e = new SovrapposizioneException(disordinati);

        assertSame(conflittoDel15, e.getConflitti().get(0));
        assertSame(conflittoDel22, e.getConflitti().get(1));
        assertSame(conflittoDel29, e.getConflitti().get(2));
    }

    @Test
    public void modificareLaListaOriginaleNonCambiaLEccezione() {
        List<Conflitto> conflitti = new ArrayList<>();
        conflitti.add(conflittoDel15);
        SovrapposizioneException e = new SovrapposizioneException(conflitti);

        conflitti.clear();

        assertEquals(1, e.getConflitti().size());
    }

    @Test
    public void getConflittiRestituisceUnaListaNonModificabile() {
        List<Conflitto> conflitti = new ArrayList<>();
        conflitti.add(conflittoDel15);
        SovrapposizioneException e = new SovrapposizioneException(conflitti);
        List<Conflitto> restituita = e.getConflitti();
        assertThrows(UnsupportedOperationException.class, () -> restituita.add(conflittoDel22));
    }

    @Test
    public void getMessageSegnalaLaSovrapposizione() {
        SovrapposizioneException e = new SovrapposizioneException(
                Collections.singletonList(conflittoDel15));
        assertEquals("Rilevata sovrapposizione con prenotazioni esistenti", e.getMessage());
    }

    /**
     * @brief Verifica che l'eccezione sia controllata (checked), come previsto dal design.
     */
    @Test
    public void eUnEccezioneControllata() {
        assertTrue(Exception.class.isAssignableFrom(SovrapposizioneException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(SovrapposizioneException.class));
    }
}