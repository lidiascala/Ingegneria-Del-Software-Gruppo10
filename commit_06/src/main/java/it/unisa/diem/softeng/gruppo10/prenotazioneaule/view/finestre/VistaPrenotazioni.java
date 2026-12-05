/**
 * @file VistaPrenotazioni.java
 * @brief Vista dell'area funzionale dedicata a prenotazioni e verifica disponibilita (`IU13`, `IU17`-`IU20`).
 * @author Andrea Sabatino Ripa
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Docente;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * @class VistaPrenotazioni
 * @brief Espone la tabella delle prenotazioni con filtri, la ricerca di aule disponibili (`FI11`)
 *        e le azioni di inserimento, modifica e cancellazione verso `ControllerPrenotazioni`.
 */
public class VistaPrenotazioni {

    /**
     * @brief Costruisce e inizializza la vista grafica per l'area Prenotazioni.
     */
    public VistaPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna la tabella principale mostrando le prenotazioni ordinate (`FI14`, `IU17`).
     *
     * @param[in] prenotazioni Lista di `Prenotazione` da visualizzare.
     * @pre `prenotazioni != null`
     */
    public void mostraPrenotazioni(List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna il pannello della ricerca disponibilita con le aule libere trovate (`FI11`, `IU13`).
     *
     * @param[in] aule Lista delle aule disponibili ordinate per codice.
     * @pre `aule != null`
     */
    public void mostraAuleDisponibili(List<Aula> aule) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Popola le liste di selezione dei filtri per aula e docente (`IU18`).
     *
     * @param[in] aule Elenco aggiornato delle aule disponibili per il filtro.
     * @param[in] docenti Elenco aggiornato dei docenti disponibili per il filtro.
     */
    public void setElenchiFiltri(List<Aula> aule, List<Docente> docenti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'aula attualmente selezionata nel filtro prenotazioni, se presente (`IU18`).
     *
     * @return L'`Aula` selezionata nel filtro oppure `null`.
     */
    public Aula getFiltroAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il docente attualmente selezionato nel filtro prenotazioni, se presente (`IU18`).
     *
     * @return Il `Docente` selezionato nel filtro oppure `null`.
     */
    public Docente getFiltroDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data inserita per la ricerca delle aule disponibili (`IU13`).
     *
     * @return La `LocalDate` inserita dall'Addetto.
     */
    public LocalDate getDataRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario di inizio inserito per la ricerca delle aule disponibili (`IU13`).
     *
     * @return L'orario di inizio (`LocalTime`).
     */
    public LocalTime getInizioRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario di fine inserito per la ricerca delle aule disponibili (`IU13`).
     *
     * @return L'orario di fine (`LocalTime`).
     */
    public LocalTime getFineRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'eventuale capienza minima inserita per la ricerca disponibilita (`IU13`).
     *
     * @return Un `Integer` con la capienza minima oppure `null` se il campo e vuoto.
     */
    public Integer getCapienzaMinimaRicerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la prenotazione selezionata nella tabella principale, se presente (`IU19`, `IU20`).
     *
     * @return La `Prenotazione` selezionata oppure `null`.
     */
    public Prenotazione getPrenotazioneSelezionata() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'aula selezionata nei risultati di disponibilita per avviare una prenotazione (`IU13.1`).
     *
     * @return L'`Aula` selezionata nell'elenco disponibilita oppure `null`.
     */
    public Aula getAulaDisponibileSelezionata() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede conferma semplice per la cancellazione di una prenotazione singola o gia iniziata (`FI16`, `IU19`).
     *
     * @param[in] messaggio Testo riepilogativo della prenotazione da cancellare.
     * @return `true` se l'Addetto conferma la cancellazione, `false` altrimenti.
     */
    public boolean chiediConferma(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede all'Addetto se cancellare solo l'occorrenza selezionata o questa e le successive (`FI17`, `IU19.1`).
     *
     * @param[in] messaggio Descrizione dell'occorrenza selezionata.
     * @param[in] totaleDaCancellare Numero totale di occorrenze che verrebbero rimosse scegliendo la serie (`>= 1`).
     * @return Valore `SceltaCancellazione` scelto dall'Addetto.
     */
    public SceltaCancellazione chiediTipoCancellazioneSerie(String messaggio, int totaleDaCancellare) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio informativo di conferma dell'operazione (`IU21.3`).
     *
     * @param[in] messaggio Testo del messaggio informativo.
     */
    public void mostraMessaggio(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio di errore relativo alle operazioni di area (`NF9.2`).
     *
     * @param[in] messaggio Descrizione dell'errore.
     */
    public void mostraErrore(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per applicare i filtri per aula/docente (`IU18`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnFiltra(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per azzerare i filtri attivi (`IU18`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnRimuoviFiltri(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per avviare la ricerca delle aule disponibili (`IU13`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnCercaDisponibili(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per aprire il form precompilato dall'elenco aule disponibili (`IU13.1`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnPrenotaDaDisponibilita(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per avviare un nuovo inserimento di prenotazione (`IU14`, `IU15`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnInserisci(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per modificare la prenotazione futura selezionata (`IU20`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnModifica(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra la callback per cancellare la prenotazione selezionata (`IU19`).
     *
     * @param[in] azione Callback `Runnable` gestita da `ControllerPrenotazioni`.
     */
    public void setOnCancella(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ripristina la selezione sulla riga corrispondente all'`UUID` indicato (`IU2`).
     *
     * @param[in] id Identificativo `UUID` della prenotazione oppure `null`.
     */
    public void ripristinaSelezione(UUID id) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ripristina i valori selezionati nei filtri aula e docente al ritorno nell'area (`IU2`).
     *
     * @param[in] aula Aula precedentemente impostata come filtro oppure `null`.
     * @param[in] docente Docente precedentemente impostato come filtro oppure `null`.
     */
    public void ripristinaFiltri(Aula aula, Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Evidenzia un errore di validazione accanto a un campo specifico della ricerca disponibilita (`IU21.2`).
     *
     * @param[in] campo Nome del campo interessato.
     * @param[in] messaggio Testo del messaggio di errore (`NF9.2`).
     */
    public void mostraErroreCampo(String campo, String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
