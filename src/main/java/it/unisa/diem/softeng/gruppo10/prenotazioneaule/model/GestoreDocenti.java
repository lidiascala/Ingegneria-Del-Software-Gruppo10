/**
 * @file GestoreDocenti.java
 * @brief Gestore di dominio per l'anagrafica dei docenti.
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.List;

/**
 * @class GestoreDocenti
 * @brief Gestisce inserimento, modifica, rimozione, ordinamento e ricerca dei docenti (`FI6`-`FI10`).
 */
public class GestoreDocenti {

    private List<Docente> docenti;
    private Configurazione configurazione;

    /**
     * @brief Costruisce il gestore dei docenti associato alla configurazione corrente dei domini (`ED5.2`).
     *
     * @param[in] configurazione Configurazione contenente i domini e-mail istituzionali ammessi.
     * @pre `configurazione != null`
     */
    public GestoreDocenti(Configurazione configurazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce un nuovo docente verificando dati, formato/dominio e-mail e univocita (`FI6`, `ED2`).
     *
     * @param[in] docente Docente da registrare.
     * @throws DatiNonValidiException Se mancano dati obbligatori, l'e-mail non e valida/ammessa o e gia usata.
     */
    void inserisci(Docente docente) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica i dati anagrafici e l'eventuale e-mail di un docente esistente (`FI7`).
     *
     * Se la nuova e-mail coincide con quella attuale (case-insensitive), il dominio non viene ricontrollato (`FI27`).
     *
     * @param[in] emailAttuale E-mail corrente usata per individuare il docente.
     * @param[in] nome Nuovo nome del docente.
     * @param[in] cognome Nuovo cognome del docente.
     * @param[in] nuovaEmail Nuova e-mail istituzionale.
     * @throws ElementoNonTrovatoException Se nessun docente corrisponde a `emailAttuale`.
     * @throws DatiNonValidiException Se i nuovi dati violano `ED2` o `nuovaEmail` appartiene a un altro docente.
     */
    void modifica(String emailAttuale, String nome, String cognome, String nuovaEmail)
            throws ElementoNonTrovatoException, DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove il docente identificato dall'e-mail indicata (accesso package-private).
     *
     * @param[in] email E-mail del docente da eliminare.
     * @return L'istanza `Docente` rimossa.
     * @throws ElementoNonTrovatoException Se l'e-mail non corrisponde ad alcun docente.
     */
    Docente rimuovi(String email) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Trova un docente tramite la sua e-mail istituzionale (case-insensitive).
     *
     * @param[in] email Indirizzo e-mail da cercare.
     * @return L'oggetto `Docente` trovato.
     * @throws ElementoNonTrovatoException Se nessun docente e associato a `email`.
     */
    public Docente trova(String email) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutti i docenti ordinati per cognome e poi per nome (`FI9`).
     *
     * @return Una `List<Docente>` ordinata secondo `Docente.compareTo`.
     */
    public List<Docente> getElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca i docenti il cui cognome contiene `testo` (case-insensitive, `FI10`).
     *
     * @param[in] testo Testo da cercare nel cognome.
     * @return Una `List<Docente>` ordinata per cognome e nome.
     */
    public List<Docente> cercaPerCognome(String testo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca i docenti la cui e-mail coincide con `testo` (case-insensitive, `FI10`).
     *
     * @param[in] testo E-mail da ricercare.
     * @return Una `List<Docente>` contenente l'eventuale risultato.
     */
    public List<Docente> cercaPerEmail(String testo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void validaEmail(String email) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void validaDati(String nome, String cognome) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ripristina la lista interna dei docenti durante caricamento o rollback (package-private).
     *
     * @param[in] docenti Lista dei docenti da impostare.
     */
    void ripristina(List<Docente> docenti) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
