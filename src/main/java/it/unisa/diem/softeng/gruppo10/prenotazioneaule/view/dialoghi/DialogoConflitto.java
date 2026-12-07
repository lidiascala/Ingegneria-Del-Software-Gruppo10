/**
 * @file DialogoConflitto.java
 * @brief Dialogo per la segnalazione di un conflitto e l'eventuale scelta di un'alternativa (`FI19`, `IU16.1`).
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Conflitto;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Prenotazione;
import java.util.List;

/**
 * @class DialogoConflitto
 * @brief Mostra causa e prenotazioni sovrapposte per una data in conflitto (`FI25`) e permette
 *        all'Addetto di accettare una delle alternative calcolate oppure annullare (`FI19.3`).
 */
public class DialogoConflitto {

    /**
     * @brief Costruisce il dialogo di risoluzione conflitto per una specifica data.
     *
     * @param[in] conflittoData Dettaglio del conflitto rilevato su aula e/o docente.
     * @param[in] alternative Elenco delle alternative valide proposte (`0..2` elementi).
     * @pre `conflittoData != null && alternative != null`
     */
    public DialogoConflitto(Conflitto conflittoData, List<Prenotazione> alternative) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra il dialogo modale e restituisce la prenotazione alternativa scelta, se accettata.
     *
     * @return La `Prenotazione` alternativa selezionata dall'Addetto oppure `null` se l'Addetto annulla (`FI19.3`).
     */
    public Prenotazione mostra() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
