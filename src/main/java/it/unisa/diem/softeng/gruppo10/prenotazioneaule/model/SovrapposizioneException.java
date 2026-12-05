/**
 * @file SovrapposizioneException.java
 * @brief Eccezione lanciata quando una o piu prenotazioni violano i vincoli di sovrapposizione.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.List;

/**
 * @class SovrapposizioneException
 * @brief Trasporta l'elenco dei conflitti rilevati durante l'inserimento o la modifica (`FI20`, `FI21`, `FI25`).
 */
public class SovrapposizioneException extends Exception {

    private List<Conflitto> conflitti;

    /**
     * @brief Costruisce l'eccezione con i conflitti riscontrati per le date coinvolte.
     *
     * @param[in] conflitti Lista non vuota degli oggetti `Conflitto` rilevati.
     * @pre `conflitti != null && !conflitti.isEmpty()`
     */
    public SovrapposizioneException(List<Conflitto> conflitti) {
        super("Rilevata sovrapposizione con prenotazioni esistenti");
        this.conflitti = conflitti;
    }

    /**
     * @brief Restituisce l'elenco dettagliato dei conflitti da mostrare all'Addetto (`FI25`).
     *
     * @return Una `List<Conflitto>` ordinata per data di occorrenza.
     */
    public List<Conflitto> getConflitti() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
