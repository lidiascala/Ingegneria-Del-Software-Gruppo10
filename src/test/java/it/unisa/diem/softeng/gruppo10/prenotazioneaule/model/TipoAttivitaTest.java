/**
 * @file TipoAttivitaTest.java
 * @brief Test di unita per l'enumerazione TipoAttivita.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class TipoAttivitaTest {

    /**
     * @brief Verifica che i tipi di attivita siano esattamente quelli previsti da `ED3.3`.
     */
    @Test
    public void contieneEsattamenteITipiPrevistiDallSrs() {
        TipoAttivita[] attesi = {
            TipoAttivita.LEZIONE, TipoAttivita.ESAME, TipoAttivita.SEMINARIO, TipoAttivita.ALTRO
        };
        assertArrayEquals(attesi, TipoAttivita.values());
    }

    @Test
    public void valueOfConvertiIlNomeNelValore() {
        assertEquals(TipoAttivita.ESAME, TipoAttivita.valueOf("ESAME"));
    }
}