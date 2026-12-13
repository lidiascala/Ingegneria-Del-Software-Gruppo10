/**
 * @file GestoreAule.java
 * @brief Gestore di dominio per la collezione delle aule universitarie.
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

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
        this.aule = new ArrayList<>();
    }

    /**
     * @brief Inserisce una nuova aula verificando validita dei dati e univocita del codice (`FI1`, `ED1`).
     *
     * @param[in] aula Aula da inserire.
     * @throws DatiNonValidiException Se i campi violano `ED1` o il codice e gia presente (case-insensitive).
     */
    void inserisci(Aula aula) throws DatiNonValidiException {
        if (aula == null) {
            // Oggetto assente: il messaggio riguarda l’intero modulo.
            throw new DatiNonValidiException("", "L'aula da inserire è obbligatoria.");
        }

        String codice = aula.getCodice();
        validaDati(codice, aula.getNome(), aula.getEdificio(), aula.getCapienza());

        if (!cercaPerCodice(codice).isEmpty()) {
            throw new DatiNonValidiException("codice", "Il codice aula è già presente.");
        }

        aule.add(aula);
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
        Aula aula = trova(codice);
        validaDati(aula.getCodice(), nome, edificio, capienza);

        aula.setNome(nome);
        aula.setEdificio(edificio);
        aula.setPiano(piano);
        aula.setCapienza(capienza);
    }

    /**
     * @brief Rimuove l'aula associata al codice indicato (accesso package-private).
     *
     * @param[in] codice Codice dell'aula da eliminare.
     * @return L'oggetto `Aula` appena rimosso.
     * @throws ElementoNonTrovatoException Se il codice non esiste in archivio.
     */
    Aula rimuovi(String codice) throws ElementoNonTrovatoException {
        Iterator<Aula> iteratore = aule.iterator();
        while (iteratore.hasNext()) {
            Aula aula = iteratore.next();
            if (aula.getCodice().equalsIgnoreCase(codice)) {
                iteratore.remove();
                return aula;
            }
        }

        throw new ElementoNonTrovatoException(codice);
    }

    /**
     * @brief Cerca e restituisce un'aula tramite il suo codice identificativo (case-insensitive).
     *
     * @param[in] codice Codice identificativo dell'aula cercata.
     * @return L'istanza di `Aula` trovata.
     * @throws ElementoNonTrovatoException Se nessuna aula ha il codice specificato.
     */
    public Aula trova(String codice) throws ElementoNonTrovatoException {
        List<Aula> risultati = cercaPerCodice(codice);
        if (risultati.isEmpty()) {
            throw new ElementoNonTrovatoException(codice);
        }

        return risultati.get(0);
    }

    /**
     * @brief Restituisce tutte le aule ordinate alfabeticamente per codice crescente (`FI4`).
     *
     * @return Una `List<Aula>` ordinata secondo `Aula.compareTo`.
     */
    public List<Aula> getElenco() {
        List<Aula> elenco = new ArrayList<>(aule);
        Collections.sort(elenco);
        return elenco;
    }

    /**
     * @brief Cerca le aule il cui nome contiene `testo` ignorando maiuscole/minuscole (`FI5`).
     *
     * @param[in] testo Sottostringa da ricercare nel nome.
     * @return Una `List<Aula>` ordinata come in `getElenco()`.
     */
    public List<Aula> cercaPerNome(String testo) {
        List<Aula> risultati = new ArrayList<>();
        if (testo == null) {
            return risultati;
        }

        String ricerca = testo.toLowerCase(Locale.ROOT);
        for (Aula aula : aule) {
            if (aula.getNome().toLowerCase(Locale.ROOT).contains(ricerca)) {
                risultati.add(aula);
            }
        }

        Collections.sort(risultati);
        return risultati;
    }

    /**
     * @brief Cerca l'aula il cui codice coincide con `testo` ignorando maiuscole/minuscole (`FI1`, `ED1.1`).
     *
     * @param[in] testo Codice da ricercare.
     * @return Una `List<Aula>` contenente l'eventuale aula trovata (o vuota).
     */
    public List<Aula> cercaPerCodice(String testo) {
        List<Aula> risultati = new ArrayList<>();
        for (Aula aula : aule) {
            if (aula.getCodice().equalsIgnoreCase(testo)) {
                risultati.add(aula);
                break;
            }
        }

        return risultati;
    }

    /**
     * @brief Cerca le aule il cui codice contiene `testo` ignorando maiuscole/minuscole (`FI5`).
     *
     * @param[in] testo Porzione di codice da ricercare (es. `F` trova `FI5`, `F2`, `AF1`).
     * @return Una `List<Aula>` ordinata come in `getElenco()`.
     */
    public List<Aula> filtraPerCodice(String testo) {
        List<Aula> risultati = new ArrayList<>();
        if (testo == null) {
            return risultati;
        }

        String ricerca = testo.toLowerCase(Locale.ROOT);
        for (Aula aula : aule) {
            if (aula.getCodice().toLowerCase(Locale.ROOT).contains(ricerca)) {
                risultati.add(aula);
            }
        }

        Collections.sort(risultati);
        return risultati;
    }
    
    
    
    /**
     * @brief Cerca le aule con capienza maggiore o uguale al valore minimo indicato (`FI5`).
     *
     * @param[in] capienza Capienza minima richiesta.
     * @return Una `List<Aula>` ordinata per codice crescente.
     * @throws DatiNonValidiException Se `capienza < 1`.
     */
    public List<Aula> cercaPerCapienzaMinima(int capienza) throws DatiNonValidiException {
        if (capienza < 1) {
            throw new DatiNonValidiException(
                    "capienza", "La capienza minima deve essere almeno 1.");
        }

        List<Aula> risultati = new ArrayList<>();
        for (Aula aula : aule) {
            if (aula.getCapienza() >= capienza) {
                risultati.add(aula);
            }
        }

        Collections.sort(risultati);
        return risultati;
    }

    private void validaDati(String codice, String nome, String edificio, int capienza)
            throws DatiNonValidiException {
        if (codice == null || codice.isEmpty()
                || !codice.codePoints().allMatch(Character::isLetterOrDigit)) {
            throw new DatiNonValidiException(
                    "codice", "Il codice aula deve contenere solo lettere e cifre.");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new DatiNonValidiException("nome", "Il nome dell'aula è obbligatorio.");
        }
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new DatiNonValidiException("edificio", "L'edificio è obbligatorio.");
        }
        if (capienza < 1) {
            throw new DatiNonValidiException("capienza", "La capienza deve essere almeno 1.");
        }
    }

    /**
     * @brief Sostituisce l'elenco interno delle aule durante caricamento o rollback (package-private).
     *
     * @param[in] aule Lista delle aule da ripristinare.
     */
    void ripristina(List<Aula> aule) {
        this.aule = new ArrayList<>(aule);
    }
}