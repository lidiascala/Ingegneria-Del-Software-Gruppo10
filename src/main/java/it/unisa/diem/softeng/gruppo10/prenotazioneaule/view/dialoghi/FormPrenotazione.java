/**
 * @file FormPrenotazione.java
 * @brief Finestra di dialogo modale per inserimento singolo, ricorrente e modifica prenotazione (`IU14`, `IU15`, `IU20`).
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Conflitto;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Docente;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * @class FormPrenotazione
 * @brief Gestisce i campi della prenotazione, l'eventuale ricorrenza settimanale,
 *        la segnalazione delle date in conflitto (`FI25`) e la validazione a finestra aperta (`IU21.1`).
 */
public class FormPrenotazione {

    /**
     * @brief Costruisce il form in modalita creazione (singola o ricorrente) con gli elenchi correnti (`IU14`, `IU15`).
     *
     * @param[in] aule Elenco delle aule selezionabili.
     * @param[in] docenti Elenco dei docenti selezionabili.
     * @pre `aule != null && docenti != null`
     */
    public FormPrenotazione(List<Aula> aule, List<Docente> docenti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Costruisce il form in modalita modifica precompilando tutti i dati della prenotazione (`IU20`).
     *
     * @param[in] aule Elenco delle aule selezionabili.
     * @param[in] docenti Elenco dei docenti selezionabili.
     * @param[in] daModificare Prenotazione futura da modificare.
     * @pre `aule != null && docenti != null && daModificare != null`
     */
    public FormPrenotazione(List<Aula> aule, List<Docente> docenti, Prenotazione daModificare) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Precompila aula, data e fascia oraria a partire da una ricerca di disponibilita (`IU13.1`).
     *
     * @param[in] aula Aula disponibile selezionata.
     * @param[in] data Data della ricerca.
     * @param[in] inizio Orario di inizio cercato.
     * @param[in] fine Orario di fine cercato.
     */
    public void precompilaDisponibilita(Aula aula, LocalDate data, LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra il dialogo in modo modale fino a conferma valida o annullamento.
     *
     * @return `true` se l'operazione e stata confermata con esito positivo, `false` se annullata.
     */
    public boolean mostra() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra l'azione di verifica sul controller prima della chiusura del form (`IU14`, `IU16`).
     *
     * @param[in] verifica `BooleanSupplier` che esegue i controlli e restituisce `true` solo se la chiusura deve avvenire.
     */
    public void setOnConferma(BooleanSupplier verifica) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'aula scelta nel form (`ED3.1`).
     *
     * @return L'`Aula` selezionata.
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il docente responsabile scelto nel form (`ED3.2`).
     *
     * @return Il `Docente` selezionato.
     */
    public Docente getDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il tipo di attivita selezionato (`ED3.3`).
     *
     * @return Il valore `TipoAttivita`.
     */
    public TipoAttivita getTipo() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la denominazione dell'attivita inserita (`ED3.4`).
     *
     * @return Nome del corso o dell'evento.
     */
    public String getDenominazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il numero di partecipanti previsti inserito (`ED3.5`).
     *
     * @return Numero di partecipanti.
     */
    public int getPartecipanti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data della prenotazione (o della prima occorrenza della serie, `ED3.6`).
     *
     * @return La `LocalDate` selezionata.
     */
    public LocalDate getData() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di inizio selezionata (`ED3.6`).
     *
     * @return L'orario `LocalTime` di inizio.
     */
    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di fine selezionata (`ED3.6`).
     *
     * @return L'orario `LocalTime` di fine.
     */
    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se l'Addetto ha attivato l'opzione di ricorrenza settimanale (`FI13`, `IU15`).
     *
     * @return `true` se si sta inserendo una serie ricorrente, `false` per una prenotazione singola.
     */
    public boolean isRicorrente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data di termine della ricorrenza settimanale, se attiva (`ED3.7`).
     *
     * @return La `LocalDate` di fine serie oppure `null` se non ricorrente.
     */
    public LocalDate getDataTermine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra all'interno del form il riepilogo delle date in conflitto prima di risolvere o annullare (`FI13.2`, `IU16`).
     *
     * Consente di mantenere aperti i dati del form nel caso in cui l'Addetto annulli la risoluzione di una serie.
     *
     * @param[in] conflitti Lista dei `Conflitto` rilevati sulle occorrenze.
     */
    public void mostraDateInConflitto(List<Conflitto> conflitti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Segnala un errore di validazione accanto al campo indicato (`IU21.1`, `IU21.2`).
     *
     * @param[in] campo Nome del campo interessato.
     * @param[in] messaggio Testo del messaggio di errore (`NF9.2`).
     */
    public void mostraErroreCampo(String campo, String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
