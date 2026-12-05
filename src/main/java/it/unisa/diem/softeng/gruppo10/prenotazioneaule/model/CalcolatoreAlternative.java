/**
 * @file CalcolatoreAlternative.java
 * @brief Servizio dedicato al calcolo delle alternative valide in caso di conflitto (`FI19`).
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.List;

/**
 * @class CalcolatoreAlternative
 * @brief Calcola al massimo un'aula alternativa (`FI19.1`) e una fascia oraria alternativa (`FI19.2`)
 *        rispettando tutti i vincoli di dominio (`FI20`-`FI24`).
 */
public class CalcolatoreAlternative {

    private GestoreAule aule;
    private GestorePrenotazioni prenotazioni;
    private Configurazione configurazione;

    /**
     * @brief Costruisce il calcolatore delle alternative collegato ai gestori e alla configurazione.
     *
     * @param[in] aule Gestore delle aule registrate.
     * @param[in] prenotazioni Gestore delle prenotazioni correnti.
     * @param[in] configurazione Parametri della fascia prenotabile (`ED5.1`).
     * @pre `aule != null && prenotazioni != null && configurazione != null`
     */
    public CalcolatoreAlternative(GestoreAule aule, GestorePrenotazioni prenotazioni, Configurazione configurazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Calcola le alternative disponibili per la richiesta e il conflitto specificati (`FI19`).
     *
     * Propone un'aula alternativa solo quando il conflitto riguarda esclusivamente l'aula (`AULA_OCCUPATA`),
     * e una fascia oraria alternativa nella stessa aula e data con la stessa durata della richiesta.
     *
     * @param[in] richiesta Prenotazione richiesta che ha generato il conflitto.
     * @param[in] conflittoData Dettaglio del conflitto rilevato per quella data.
     * @param[in] esclusa Eventuale prenotazione originale da escludere in modifica (`null` in inserimento).
     * @return Lista contenente da `0` a `2` proposte di `Prenotazione` valide.
     * @pre `richiesta != null && conflittoData != null`
     */
    public List<Prenotazione> calcola(Prenotazione richiesta, Conflitto conflittoData, Prenotazione esclusa) {
        throw new UnsupportedOperationException("Da implementare");
    }

    private Prenotazione aulaAlternativa(Prenotazione richiesta, Prenotazione esclusa) {
        throw new UnsupportedOperationException("Da implementare");
    }

    private Prenotazione fasciaAlternativa(Prenotazione richiesta, Prenotazione esclusa) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
