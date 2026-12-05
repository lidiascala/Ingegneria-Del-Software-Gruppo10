/**
 * @file FormDocente.java
 * @brief Finestra di dialogo modale per inserimento e modifica di un docente (`IU8`, `IU9`).
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Docente;
import java.util.function.BooleanSupplier;

/**
 * @class FormDocente
 * @brief Gestisce l'acquisizione di e-mail istituzionale, nome e cognome con validazione prima della chiusura (`IU21.1`).
 */
public class FormDocente {

    /**
     * @brief Costruisce il form in modalita inserimento di un nuovo docente (`IU8`).
     */
    public FormDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Costruisce il form precompilato per modificare un docente esistente (`IU9`).
     *
     * @param[in] docente Docente da modificare.
     * @pre `docente != null`
     */
    public FormDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Visualizza il dialogo modale fino alla conferma valida o all'annullamento.
     *
     * @return `true` se confermato con successo, `false` se annullato.
     */
    public boolean mostra() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta il callback di verifica su `Archivio` alla pressione del tasto di conferma (`IU8`, `IU9`).
     *
     * @param[in] verifica `BooleanSupplier` che ritorna `true` per consentire la chiusura del dialogo.
     */
    public void setOnConferma(BooleanSupplier verifica) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'indirizzo e-mail istituzionale inserito (`ED2.1`).
     *
     * @return Stringa e-mail inserita nel campo.
     */
    public String getEmail() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome del docente inserito (`ED2.3`).
     *
     * @return Nome inserito.
     */
    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il cognome del docente inserito (`ED2.2`).
     *
     * @return Cognome inserito.
     */
    public String getCognome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Visualizza un messaggio di errore accanto al campo indicato senza chiudere il dialogo (`IU21.1`).
     *
     * @param[in] campo Nome del campo interessato.
     * @param[in] messaggio Testo dell'errore (`NF9.2`).
     */
    public void mostraErroreCampo(String campo, String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
