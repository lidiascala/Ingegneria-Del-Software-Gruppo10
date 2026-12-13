/**
 * @file GestoreDocenti.java
 * @brief Gestore di dominio per l'anagrafica dei docenti.
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

/**
 * @class GestoreDocenti
 * @brief Gestisce inserimento, modifica, rimozione, ordinamento e ricerca dei docenti (`FI6`-`FI10`).
 */
public class GestoreDocenti {

    private List<Docente> docenti;
    private final Configurazione configurazione;

    /**
     * @brief Costruisce il gestore dei docenti associato alla configurazione corrente dei domini (`ED5.2`).
     *
     * @param[in] configurazione Configurazione contenente i domini e-mail istituzionali ammessi.
     * @pre `configurazione != null`
     */
    public GestoreDocenti(Configurazione configurazione) {
        this.configurazione = Objects.requireNonNull(configurazione, "Configurazione obbligatoria.");
        this.docenti = new ArrayList<>();
    }

    /**
     * @brief Inserisce un nuovo docente verificando dati, formato/dominio e-mail e univocita (`FI6`, `ED2`).
     *
     * @param[in] docente Docente da registrare.
     * @throws DatiNonValidiException Se mancano dati obbligatori, l'e-mail non e valida/ammessa o e gia usata.
     */
    void inserisci(Docente docente) throws DatiNonValidiException {
        if (docente == null) {
            // Oggetto assente: il messaggio riguarda l’intero modulo.
            throw new DatiNonValidiException("", "Il docente è obbligatorio.");
        }

        validaDati(docente.getNome(), docente.getCognome());
        validaEmail(docente.getEmail());
        docenti.add(docente);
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
        Docente docente = trova(emailAttuale);
        validaDati(nome, cognome);

        if (!docente.getEmail().equalsIgnoreCase(nuovaEmail)) {
            validaEmail(nuovaEmail);
        }

        docente.setNome(nome);
        docente.setCognome(cognome);
        docente.setEmail(nuovaEmail);
    }

    /**
     * @brief Rimuove il docente identificato dall'e-mail indicata (accesso package-private).
     *
     * @param[in] email E-mail del docente da eliminare.
     * @return L'istanza `Docente` rimossa.
     * @throws ElementoNonTrovatoException Se l'e-mail non corrisponde ad alcun docente.
     */
    Docente rimuovi(String email) throws ElementoNonTrovatoException {
        Docente docente = trova(email);
        docenti.remove(docente);
        return docente;
    }

    /**
     * @brief Trova un docente tramite la sua e-mail istituzionale (case-insensitive).
     *
     * @param[in] email Indirizzo e-mail da cercare.
     * @return L'oggetto `Docente` trovato.
     * @throws ElementoNonTrovatoException Se nessun docente e associato a `email`.
     */
    public Docente trova(String email) throws ElementoNonTrovatoException {
        for (Docente docente : docenti) {
            if (docente.getEmail().equalsIgnoreCase(email)) {
                return docente;
            }
        }

        throw new ElementoNonTrovatoException("Docente non trovato: " + email);
    }

    /**
     * @brief Restituisce tutti i docenti ordinati per cognome e poi per nome (`FI9`).
     *
     * @return Una `List<Docente>` ordinata secondo `Docente.compareTo`.
     */
    public List<Docente> getElenco() {
        List<Docente> elenco = new ArrayList<>(docenti);
        Collections.sort(elenco);
        return elenco;
    }

     /**
     * @brief Cerca i docenti il cui cognome contiene il testo
     *        indicato, ignorando maiuscole e minuscole (`FI10`).
     *
     * @param[in] testo Sottostringa da cercare nel cognome.
     * @return Elenco dei docenti corrispondenti ordinato secondo
     *         `FI9`, oppure l'elenco completo se il testo è vuoto.
     */
    public List<Docente> cercaPerCognome(String testo) {
        return cerca(testo, Docente::getCognome);
    }

    /**
     * @brief Cerca i docenti il cui nome contiene il testo
     *        indicato, ignorando maiuscole e minuscole (`FI10`).
     *
     * @param[in] testo Sottostringa da cercare nel nome.
     * @return Elenco dei docenti corrispondenti ordinato secondo
     *         `FI9`, oppure l'elenco completo se il testo è vuoto.
     */
    public List<Docente> cercaPerNome(String testo) {
        return cerca(testo, Docente::getNome);
    }

    /**
     * @brief Cerca i docenti la cui e-mail istituzionale contiene
     *        il testo indicato, ignorando maiuscole e minuscole (`FI10`).
     *
     * @param[in] testo Sottostringa da cercare nell'indirizzo e-mail.
     * @return Elenco dei docenti corrispondenti ordinato secondo
     *         `FI9`, oppure l'elenco completo se il testo è vuoto.
     */
    public List<Docente> cercaPerEmail(String testo) {
        return cerca(testo, Docente::getEmail);
    }

    /**
     * @brief Esegue una ricerca parziale sul campo specificato.
     *
     * @param[in] testo Testo da ricercare.
     * @param[in] campo Funzione che restituisce l'attributo
     *                  del docente su cui effettuare la ricerca.
     * @return Elenco ordinato dei docenti corrispondenti.
     */
    private List<Docente> cerca(String testo,
            Function<Docente, String> campo) {

        if (testo == null || testo.trim().isEmpty()) {
            return getElenco();
        }

        String criterio = testo.trim().toLowerCase(Locale.ROOT);
        List<Docente> risultati = new ArrayList<>();

        for (Docente docente : docenti) {
            String valore = campo.apply(docente);

            if (valore.toLowerCase(Locale.ROOT).contains(criterio)) {
                risultati.add(docente);
            }
        }

        Collections.sort(risultati);
        return risultati;
    }
    private void validaEmail(String email) throws DatiNonValidiException {
        if (email == null || !email.matches("[^@\\s\\p{Z}]+@[^@\\s\\p{Z}]+")) {
            throw new DatiNonValidiException("email", "Il formato dell'e-mail non è valido.");
        }

        if (!configurazione.isDominioAmmesso(email)) {
            String esDominio="";
            if(configurazione.getDominiAmmessi().size()>0)
                esDominio= "( es. "+configurazione.getDominiAmmessi().iterator().next() +" )";
            throw new DatiNonValidiException("email", "Il dominio dell'e-mail inserito non è tra quelli ammessi. "+esDominio);
        }

        // L'unicità riguarda l'indirizzo e-mail completo (ED2.1).
        if (docenti.stream().anyMatch(
                docente -> docente.getEmail().equalsIgnoreCase(email))) {

            throw new DatiNonValidiException("email", "L'e-mail è già associata a un docente.");
        }
    }

    private void validaDati(String nome, String cognome) throws DatiNonValidiException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new DatiNonValidiException("nome", "Il nome del docente è obbligatorio.");
        }

        if (cognome == null || cognome.trim().isEmpty()) {
            throw new DatiNonValidiException("cognome", "Il cognome del docente è obbligatorio.");
        }
    }

    /**
     * @brief Ripristina la lista interna dei docenti durante caricamento o rollback (package-private).
     *
     * @param[in] docenti Lista dei docenti da impostare.
     */
    void ripristina(List<Docente> docenti) {
        this.docenti = new ArrayList<>(docenti);
    }
}