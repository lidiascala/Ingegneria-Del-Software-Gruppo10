package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @brief Test unitari per la gestione e la ricerca delle aule.
 * @author Emanuele Picariello
 */
class GestoreAuleTest {

    @Test
    void nuovoGestoreHaElencoVuoto() {
        GestoreAule gestore = new GestoreAule();

        assertTrue(gestore.getElenco().isEmpty(), "Un gestore appena creato deve restituire un elenco di aule vuoto.");
    }
}