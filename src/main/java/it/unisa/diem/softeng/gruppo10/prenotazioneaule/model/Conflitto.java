/**
 * @file Conflitto.java
 * @brief Descrive un conflitto rilevato durante l'inserimento o la modifica di una prenotazione.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @class Conflitto
 * @brief Raccoglie causa, data e prenotazioni esistenti coinvolte in una sovrapposizione (`FI25`).
 *
 * @invariant `causa != null && data != null`
 * @invariant `prenotazioniInConflitto != null && !prenotazioniInConflitto.isEmpty()`
 */
public class Conflitto {

    private final CausaConflitto causa;
    private final LocalDate data;
    private final List<Prenotazione> prenotazioniInConflitto;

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
        this.causa=causa;
        this.data=data;
        this.prenotazioniInConflitto=new ArrayList<>(prenotazioniInConflitto);
    }

    /**
     * @brief Restituisce la causa del conflitto.
     *
     * @return Valore di `CausaConflitto`.
     */
    public CausaConflitto getCausa() {
        return causa;
    }

    /**
     * @brief Restituisce la data interessata dal conflitto.
     *
     * @return Data (`LocalDate`) del conflitto.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce la lista delle prenotazioni gia registrate in conflitto.
     *
     * @return Una `List<Prenotazione>` non modificabile contenente le prenotazioni sovrapposte.
     */
    public List<Prenotazione> getPrenotazioniInConflitto() {
       return Collections.unmodifiableList(prenotazioniInConflitto);
    }
}   
