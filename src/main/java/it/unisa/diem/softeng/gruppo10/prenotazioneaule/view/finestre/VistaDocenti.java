/**
 * @file VistaDocenti.java
 * @brief Vista dell'area funzionale dedicata alla gestione dei docenti (`IU8`-`IU12`).
 * @author Andrea Sabatino Ripa
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Docente;
import java.util.List;
import java.util.UUID;

/**
 * @class VistaDocenti
 * @brief Espone la tabella dei docenti, i controlli di ricerca e le callback verso `ControllerDocenti`.
 */
public class VistaDocenti {

    /**
     * @brief Costruisce e inizializza la vista grafica per l'area Docenti.
     */
    public VistaDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna la tabella visualizzando l'elenco dei docenti fornito (`FI9`, `IU11`).
     *
     * @param[in] docenti Lista ordinata di `Docente` da mostrare in tabella.
     * @pre `docenti != null`
     */
    public void mostraDocenti(List<Docente> docenti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il criterio di ricerca selezionato per i docenti (`FI10`, `IU12`).
     *
     * @return Nome del criterio scelto (cognome o e-mail istituzionale).
     */
    public String getCriterioRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il testo inserito nella barra di ricerca docenti (`IU12`).
     *
     * @return Valore testuale da ricercare.
     */
    public String getTestoRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il docente selezionato nella tabella, oppure `null` (`IU9`, `IU10`).
     *
     * @return Istanza di `Docente` selezionata oppure `null`.
     */
    public Docente getDocenteSelezionato() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio informativo di conferma operazione (`IU21.3`).
     *
     * @param[in] messaggio Testo del messaggio informativo.
     */
    public void mostraMessaggio(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio di errore relativo alle operazioni sui docenti (`NF9.2`).
     *
     * @param[in] messaggio Descrizione dell'errore.
     */
    public void mostraErrore(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede conferma esplicita prima dell'eliminazione di un docente (`IU10`).
     *
     * @param[in] messaggio Messaggio con cognome, nome ed e-mail del docente da eliminare.
     * @return `true` se confermato, `false` se annullato.
     */
    public boolean chiediConferma(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per la ricerca docenti (`IU12`).
     *
     * @param[in] azione Callback `Runnable` eseguita alla ricerca.
     */
    public void setOnCerca(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per azzerare il criterio di ricerca docenti (`IU12`).
     *
     * @param[in] azione Callback `Runnable` eseguita al ripristino dell'elenco completo.
     */
    public void setOnRimuoviCriterio(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per avviare l'inserimento di un nuovo docente (`IU8`).
     *
     * @param[in] azione Callback `Runnable` eseguita alla richiesta di inserimento.
     */
    public void setOnInserisci(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per avviare la modifica del docente selezionato (`IU9`).
     *
     * @param[in] azione Callback `Runnable` eseguita alla richiesta di modifica.
     */
    public void setOnModifica(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per avviare l'eliminazione del docente selezionato (`IU10`).
     *
     * @param[in] azione Callback `Runnable` eseguita alla richiesta di eliminazione.
     */
    public void setOnElimina(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ripristina la selezione della riga corrispondente all'`UUID` indicato (`IU2`).
     *
     * @param[in] id Identificativo `UUID` del docente da riselezionare oppure `null`.
     */
    public void ripristinaSelezione(UUID id) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
