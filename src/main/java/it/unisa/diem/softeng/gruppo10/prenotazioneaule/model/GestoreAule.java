/**
 * @file GestoreAule.java
 * @brief Gestore di dominio per la collezione delle aule universitarie.
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.List;

/**
 * @class GestoreAule
 * @brief Gestisce inserimento, modifica, rimozione, ordinamento e ricerca delle aule (`FI1`-`FI5`).
 */
public class GestoreAule {

    private List<Aula> aule;

    /**
     * @brief Costruisce un gestore delle aule inizialmente vuoto.
     */
    public GestoreAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una nuova aula verificando validita dei dati e univocita del codice (`FI1`, `ED1`).
     *
     * @param[in] aula Aula da inserire.
     * @throws DatiNonValidiException Se i campi violano `ED1` o il codice e gia presente (case-insensitive).
     */
    void inserisci(Aula aula) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica nome, edificio, piano e capienza di un'aula individuata tramite codice (`FI2`).
     *
     * @param[in] codice Codice identificativo immutabile dell'aula (`ED1.1`).
     * @param[in] nome Nuovo nome dell'aula.
     * @param[in] edificio Nuovo edificio.
     * @param[in] piano Nuovo piano.
     * @param[in] capienza Nuova capienza (`>= 1`).
     * @throws ElementoNonTrovatoException Se nessuna aula corrisponde a `codice`.
     * @throws DatiNonValidiException Se i nuovi valori violano `ED1`.
     */
    void modifica(String codice, String nome, String edificio, int piano, int capienza)
            throws ElementoNonTrovatoException, DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove l'aula associata al codice indicato (accesso package-private).
     *
     * @param[in] codice Codice dell'aula da eliminare.
     * @return L'oggetto `Aula` appena rimosso.
     * @throws ElementoNonTrovatoException Se il codice non esiste in archivio.
     */
    Aula rimuovi(String codice) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca e restituisce un'aula tramite il suo codice identificativo (case-insensitive).
     *
     * @param[in] codice Codice identificativo dell'aula cercata.
     * @return L'istanza di `Aula` trovata.
     * @throws ElementoNonTrovatoException Se nessuna aula ha il codice specificato.
     */
    public Aula trova(String codice) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutte le aule ordinate alfabeticamente per codice crescente (`FI4`).
     *
     * @return Una `List<Aula>` ordinata secondo `Aula.compareTo`.
     */
    public List<Aula> getElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule il cui nome contiene `testo` ignorando maiuscole/minuscole (`FI5`).
     *
     * @param[in] testo Sottostringa da ricercare nel nome.
     * @return Una `List<Aula>` ordinata come in `getElenco()`.
     */
    public List<Aula> cercaPerNome(String testo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule il cui codice coincide con `testo` ignorando maiuscole/minuscole (`FI5`).
     *
     * @param[in] testo Codice da ricercare.
     * @return Una `List<Aula>` contenente l'eventuale aula trovata (o vuota).
     */
    public List<Aula> cercaPerCodice(String testo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule con capienza maggiore o uguale al valore minimo indicato (`FI5`).
     *
     * @param[in] capienza Capienza minima richiesta.
     * @return Una `List<Aula>` ordinata per codice crescente.
     * @throws DatiNonValidiException Se `capienza < 1`.
     */
    public List<Aula> cercaPerCapienzaMinima(int capienza) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void validaDati(String codice, String nome, String edificio, int capienza)
            throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Sostituisce l'elenco interno delle aule durante caricamento o rollback (package-private).
     *
     * @param[in] aule Lista delle aule da ripristinare.
     */
    void ripristina(List<Aula> aule) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
