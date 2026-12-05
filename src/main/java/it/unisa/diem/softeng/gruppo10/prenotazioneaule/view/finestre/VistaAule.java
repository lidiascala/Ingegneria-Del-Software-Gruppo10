/**
 * @file VistaAule.java
 * @brief Vista dell'area funzionale dedicata alla gestione delle aule (`IU3`-`IU7`).
 * @author Andrea Sabatino Ripa
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import java.util.List;

/**
 * @class VistaAule
 * @brief Espone la tabella delle aule, i controlli di ricerca e le callback di azione verso `ControllerAule`.
 *
 * Non accede direttamente ad `Archivio` ne ai controller, preservando la separazione MVC (`Separation of Concerns`).
 */
public class VistaAule {

    /**
     * @brief Costruisce e inizializza la vista grafica per l'area Aule.
     */
    public VistaAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna la tabella mostrando l'elenco delle aule fornito (`FI4`, `IU6`).
     *
     * Se la lista e vuota, mostra il messaggio informativo previsto in assenza di risultati.
     *
     * @param[in] aule Lista ordinata di `Aula` da visualizzare.
     * @pre `aule != null`
     */
    public void mostraAule(List<Aula> aule) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il criterio di ricerca attualmente selezionato (`FI5`, `IU7`).
     *
     * @return Nome del criterio selezionato (es. nome, codice o capienza minima).
     */
    public String getCriterioRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il testo inserito dall'Addetto nel campo di ricerca aule (`IU7`).
     *
     * @return Stringa inserita nel filtro di ricerca.
     */
    public String getTestoRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'aula attualmente selezionata nella tabella, se presente (`IU4`, `IU5`).
     *
     * @return L'oggetto `Aula` selezionato oppure `null` se nessuna riga e selezionata.
     */
    public Aula getAulaSelezionata() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio informativo di conferma o stato all'Addetto (`IU21.3`, `NF9.1`).
     *
     * @param[in] messaggio Testo del messaggio da visualizzare.
     */
    public void mostraMessaggio(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio di errore chiaro e comprensibile in italiano (`NF9.2`).
     *
     * @param[in] messaggio Testo dell'errore da visualizzare.
     */
    public void mostraErrore(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede conferma esplicita all'Addetto prima di eseguire una cancellazione (`IU5`).
     *
     * @param[in] messaggio Testo descrittivo con codice e nome dell'aula da eliminare.
     * @return `true` se l'Addetto conferma, `false` se annulla.
     */
    public boolean chiediConferma(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra l'azione da eseguire al click sul comando di ricerca aule (`IU7`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerAule`.
     */
    public void setOnCerca(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra l'azione per rimuovere il criterio di ricerca e ripristinare l'elenco completo (`IU7`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerAule`.
     */
    public void setOnRimuoviCriterio(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra l'azione da eseguire per avviare l'inserimento di una nuova aula (`IU3`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerAule`.
     */
    public void setOnInserisci(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra l'azione da eseguire per avviare la modifica dell'aula selezionata (`IU4`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerAule`.
     */
    public void setOnModifica(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra l'azione da eseguire per avviare l'eliminazione dell'aula selezionata (`IU5`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerAule`.
     */
    public void setOnElimina(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ripristina la selezione sulla riga corrispondente a `codice`, se presente in tabella (`IU2`).
     *
     * @param[in] codice Codice identificativo dell'aula da riselezionare oppure `null`.
     */
    public void ripristinaSelezione(String codice) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
