/**
 * @file FormAula.java
 * @brief Finestra di dialogo modale per inserimento e modifica di un'aula (`IU3`, `IU4`).
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Aula;
import java.util.function.BooleanSupplier;

/**
 * @class FormAula
 * @brief Raccoglie i dati di un'aula mantenendo aperta la finestra finche la validazione del controller non ha successo (`IU21.1`).
 */
public class FormAula {

    /**
     * @brief Costruisce il form in modalita inserimento di una nuova aula (`IU3`).
     */
    public FormAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Costruisce il form in modalita modifica precompilando i campi con i dati dell'aula esistente (`IU4`).
     *
     * Il campo del codice identificativo viene mostrato ma reso non modificabile (`ED1.1`).
     *
     * @param[in] aula Aula da modificare.
     * @pre `aula != null`
     */
    public FormAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra il dialogo in modo modale e attende conferma o annullamento da parte dell'Addetto.
     *
     * @return `true` se l'Addetto ha confermato e la verifica di `setOnConferma` ha dato esito positivo, `false` se annullato.
     */
    public boolean mostra() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta il controllo di conferma eseguito dal controller prima di chiudere il dialogo (`IU3`, `IU4`).
     *
     * Consente di lasciare aperta la finestra preservando i dati inseriti in caso di errore su `Archivio`.
     *
     * @param[in] verifica `BooleanSupplier` che restituisce `true` se il salvataggio riesce e il form puo chiudersi.
     */
    public void setOnConferma(BooleanSupplier verifica) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il codice identificativo inserito nel form (`ED1.1`).
     *
     * @return Il codice aula inserito.
     */
    public String getCodice() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome dell'aula inserito nel form (`ED1.2`).
     *
     * @return Il nome dell'aula.
     */
    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'edificio inserito nel form (`ED1.3`).
     *
     * @return La denominazione dell'edificio.
     */
    public String getEdificio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il piano inserito nel form (`ED1.4`).
     *
     * @return Il numero del piano.
     */
    public int getPiano() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la capienza inserita nel form (`ED1.5`).
     *
     * @return Il numero di posti disponibili.
     */
    public int getCapienza() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio di errore accanto al campo specificato mantenendo i dati nel form (`IU21.1`, `NF9.2`).
     *
     * @param[in] campo Nome del campo non valido.
     * @param[in] messaggio Testo descrittivo dell'errore.
     */
    public void mostraErroreCampo(String campo, String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
