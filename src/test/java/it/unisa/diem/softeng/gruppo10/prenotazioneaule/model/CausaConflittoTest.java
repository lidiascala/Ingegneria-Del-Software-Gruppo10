/**
 * @file CausaConflittoTest.java
 * @brief Test di unita per l'enumerazione CausaConflitto.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class CausaConflittoTest {

    /**
     * @brief Verifica che le cause di conflitto siano esattamente quelle previste da `FI25`.
     */
    @Test
    public void contieneEsattamenteLeCausePrevisteDallSrs() {
        CausaConflitto[] attese = {
            CausaConflitto.AULA_OCCUPATA, CausaConflitto.DOCENTE_IMPEGNATO, CausaConflitto.ENTRAMBI
        };
        assertArrayEquals(attese, CausaConflitto.values());
    }

    @Test
    public void valueOfConvertiIlNomeNelValore() {
        assertEquals(CausaConflitto.ENTRAMBI, CausaConflitto.valueOf("ENTRAMBI"));
    }
}