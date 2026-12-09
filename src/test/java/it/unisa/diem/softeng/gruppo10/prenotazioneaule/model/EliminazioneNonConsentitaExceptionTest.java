/**
 * @file EliminazioneNonConsentitaExceptionTest.java
 * @brief Test di unita per la classe EliminazioneNonConsentitaException.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class EliminazioneNonConsentitaExceptionTest {

    @Test
    public void getNumeroPrenotazioniRestituisceIlConteggio() {
        EliminazioneNonConsentitaException e = new EliminazioneNonConsentitaException(3);
        assertEquals(3, e.getNumeroPrenotazioni());
    }

    /**
     * @brief Verifica che il messaggio sia in italiano e spieghi il motivo del rifiuto (`NF9.2`).
     */
    @Test
    public void getMessageSpiegaIlMotivoInItaliano() {
        EliminazioneNonConsentitaException e = new EliminazioneNonConsentitaException(1);
        assertEquals("Eliminazione non consentita: presenti prenotazioni in corso o future",
                e.getMessage());
    }

        /**
     * @brief Verifica che l'eccezione sia controllata (checked), come previsto dal design.
     */
    @Test
    public void eUnEccezioneControllata() {
        assertTrue(Exception.class.isAssignableFrom(EliminazioneNonConsentitaException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(EliminazioneNonConsentitaException.class));
    }
}