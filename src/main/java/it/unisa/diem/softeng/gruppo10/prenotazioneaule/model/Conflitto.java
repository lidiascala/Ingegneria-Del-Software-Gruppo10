/**
 * @file Conflitto.java
 * @brief Descrive un conflitto rilevato durante l'inserimento o la modifica di una prenotazione.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.LocalDate;
import java.util.List;

/**
 * @class Conflitto
 * @brief Raccoglie causa, data e prenotazioni esistenti coinvolte in una sovrapposizione (`FI25`).
 *
 * @invariant `causa != null && data != null`
 * @invariant `prenotazioniInConflitto != null && !prenotazioniInConflitto.isEmpty()`
 */
public class Conflitto {

    private CausaConflitto causa;
    private LocalDate data;
    private List<Prenotazione> prenotazioniInConflitto;

    /**
     * @brief Costruisce un oggetto `Conflitto` per descrivere una data in sovrapposizione.
     *
     * @param[in] causa Causa del conflitto (`AULA_OCCUPATA`, `DOCENTE_IMPEGNATO` o `ENTRAMBI`).
     * @param[in] data Data dell'occorrenza su cui si verifica il conflitto.
     * @param[in] prenotazioniInConflitto Elenco delle prenotazioni gia esistenti che generano il conflitto.
     *
     * @pre `causa != null && data != null && prenotazioniInConflitto != null && !prenotazioniInConflitto.isEmpty()`
     * @post L'oggetto espone i dettagli immutabili del conflitto rilevato.
     */
    public Conflitto(CausaConflitto causa, LocalDate data, List<Prenotazione> prenotazioniInConflitto) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la causa del conflitto.
     *
     * @return Valore di `CausaConflitto`.
     */
    public CausaConflitto getCausa() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data interessata dal conflitto.
     *
     * @return Data (`LocalDate`) del conflitto.
     */
    public LocalDate getData() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la lista delle prenotazioni gia registrate in conflitto.
     *
     * @return Una `List<Prenotazione>` contenente le prenotazioni sovrapposte.
     */
    public List<Prenotazione> getPrenotazioniInConflitto() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
