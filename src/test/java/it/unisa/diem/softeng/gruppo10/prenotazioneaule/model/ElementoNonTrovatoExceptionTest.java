/**
 * @file ElementoNonTrovatoExceptionTest.java
 * @brief Test di unita per la classe ElementoNonTrovatoException.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ElementoNonTrovatoExceptionTest {

    @Test
    public void getMessageRestituisceLaChiaveCercata() {
        ElementoNonTrovatoException e = new ElementoNonTrovatoException("P1");
        assertEquals("P1", e.getMessage());
    }

    /**
     * @brief Verifica che l'eccezione sia controllata (checked), come previsto dal design.
     */
    @Test
    public void eUnEccezioneControllata() {
        assertTrue(Exception.class.isAssignableFrom(ElementoNonTrovatoException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(ElementoNonTrovatoException.class));
    }
}