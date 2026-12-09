/**
 * @file DatiNonValidiExceptionTest.java
 * @brief Test di unita per la classe DatiNonValidiException.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class DatiNonValidiExceptionTest {

    @Test
    public void getCampoRestituisceIlCampoIndicato() {
        DatiNonValidiException e = new DatiNonValidiException("capienza", "La capienza deve essere almeno 1");
        assertEquals("capienza", e.getCampo());
    }

    @Test
    public void getMessageRestituisceIlMotivo() {
        DatiNonValidiException e = new DatiNonValidiException("capienza", "La capienza deve essere almeno 1");
        assertEquals("La capienza deve essere almeno 1", e.getMessage());
    }

        /**
     * @brief Verifica che l'eccezione sia controllata (checked), come previsto dal design.
     */
    @Test
    public void eUnEccezioneControllata() {
        assertTrue(Exception.class.isAssignableFrom(DatiNonValidiException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(DatiNonValidiException.class));
    }
}