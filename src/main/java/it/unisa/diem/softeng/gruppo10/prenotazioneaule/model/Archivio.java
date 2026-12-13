/**
 * @file Archivio.java
 * @brief Facciata principale del modello applicativo che coordina gestori, alternative e persistenza atomica.
 * @author Emanuele Picariello
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

/**
 * @class Archivio
 * @brief Coordina `GestoreAule`, `GestoreDocenti`, `GestorePrenotazioni`, `CalcolatoreAlternative`
 *        e `Persistenza`, garantendo la coerenza transazionale in memoria tramite snapshot e rollback (`FI26.4`).
 */
public class Archivio {

    private Persistenza persistenza;
    private Configurazione configurazione;
    private GestoreAule aule;
    private GestoreDocenti docenti;
    private GestorePrenotazioni prenotazioni;
    private CalcolatoreAlternative calcolatoreAlternative;
    private boolean backupDanneggiatoPendente;

    /**
     * @brief Costruisce la facciata `Archivio` iniettando persistenza, configurazione e orologio.
     *
     * @param[in] persistenza Adattatore di persistenza (`PersistenzaSuFile` in produzione o stub nei test).
     * @param[in] configurazione Parametri operativi del sistema (`ED5`).
     * @param[in] orologio Sorgente temporale (`Clock`).
     * @pre `persistenza != null && configurazione != null && orologio != null`
     */
    public Archivio(Persistenza persistenza, Configurazione configurazione, Clock orologio) {
        this.persistenza = persistenza;
        this.configurazione = configurazione;
        this.aule = new GestoreAule();
        this.docenti = new GestoreDocenti(configurazione);
        this.prenotazioni = new GestorePrenotazioni(configurazione, orologio);
        this.calcolatoreAlternative = new CalcolatoreAlternative(this.aule, this.prenotazioni, configurazione);
        this.backupDanneggiatoPendente = false;
    }

    /**
     * @brief Carica l'archivio all'avvio o lo inizializza vuoto se il file non esiste (`FI26.1`, `FI26.2`).
     *
     * @throws ArchivioDanneggiatoException Se il file esiste ma risulta corrotto o illeggibile.
     * @throws PersistenzaException Se si verifica un altro errore di lettura.
     */
    public void carica() throws ArchivioDanneggiatoException, PersistenzaException {
        if (!persistenza.esiste()) {
            inizializzaVuoto();
            return;
        }
        DatiArchivio dati = persistenza.carica();
        if (dati == null) {
            throw new ArchivioDanneggiatoException("Archivio vuoto o danneggiato", null);
        }
        ripristina(dati);
        this.backupDanneggiatoPendente = false;
    }

    /**
     * @brief Inizializza le collezioni di dominio come vuote in memoria.
     */
    public void inizializzaVuoto() {
        aule.ripristina(new ArrayList<>());
        docenti.ripristina(new ArrayList<>());
        prenotazioni.ripristina(new ArrayList<>());
        this.backupDanneggiatoPendente = false;
    }

    /**
     * @brief Restituisce il gestore delle aule per operazioni di lettura e ricerca.
     *
     * @return Istanza di `GestoreAule`.
     */
    public GestoreAule getAule() {
        return aule;
    }

    /**
     * @brief Restituisce il gestore dei docenti per operazioni di lettura e ricerca.
     *
     * @return Istanza di `GestoreDocenti`.
     */
    public GestoreDocenti getDocenti() {
        return docenti;
    }

    /**
     * @brief Restituisce il gestore delle prenotazioni per operazioni di lettura, filtro e controllo.
     *
     * @return Istanza di `GestorePrenotazioni`.
     */
    public GestorePrenotazioni getPrenotazioni() {
        return prenotazioni;
    }

    /**
     * @brief Inserisce una nuova aula e salva l'archivio con rollback automatico su errore (`FI1`, `FI26`).
     *
     * @param[in] aula Aula da inserire.
     * @throws DatiNonValidiException Se i dati dell'aula violano `ED1` o il codice e duplicato.
     * @throws PersistenzaException Se il salvataggio fallisce (stato ripristinato in memoria).
     */
    public void inserisciAula(Aula aula) throws DatiNonValidiException, PersistenzaException {
        DatiArchivio precedente = fotografa();
        aule.inserisci(aula);
        salvaORipristina(precedente);
    }

    /**
     * @brief Modifica un'aula esistente verificando la compatibilita della capienza e salva su file (`FI2`, `FI24`, `FI26`).
     *
     * @param[in] codice Codice identificativo immutabile dell'aula.
     * @param[in] nome Nuovo nome dell'aula.
     * @param[in] edificio Nuovo edificio.
     * @param[in] piano Nuovo piano.
     * @param[in] capienza Nuova capienza.
     * @throws ElementoNonTrovatoException Se l'aula non esiste.
     * @throws DatiNonValidiException Se i dati violano `ED1` o `capienza` e inferiore ai partecipanti di prenotazioni non concluse.
     * @throws PersistenzaException Se il salvataggio fallisce (stato ripristinato in memoria).
     */
    public void modificaAula(String codice, String nome, String edificio, int piano, int capienza)
            throws ElementoNonTrovatoException, DatiNonValidiException, PersistenzaException {
        Aula esistente = aule.trova(codice);
        int maxPartecipanti = prenotazioni.maxPartecipantiNonConcluse(esistente);
        if (capienza >= 1 && capienza < maxPartecipanti) {
            throw new DatiNonValidiException("capienza",
                    "La capienza non può essere inferiore ai partecipanti ("
                            + maxPartecipanti + ") di una prenotazione in corso o futura");
        }
        DatiArchivio precedente = fotografa();
        aule.modifica(codice, nome, edificio, piano, capienza);
        salvaORipristina(precedente);
    }

    /**
     * @brief Elimina un'aula priva di prenotazioni in corso o future rimuovendone quelle concluse (`FI3`, `FI26`).
     *
     * @param[in] codice Codice dell'aula da eliminare.
     * @throws ElementoNonTrovatoException Se l'aula non esiste in archivio.
     * @throws EliminazioneNonConsentitaException Se esistono prenotazioni non concluse nell'aula.
     * @throws PersistenzaException Se il salvataggio fallisce (stato ripristinato in memoria).
     */
    public void eliminaAula(String codice)
            throws ElementoNonTrovatoException, EliminazioneNonConsentitaException, PersistenzaException {
        Aula esistente = aule.trova(codice);
        int attive = prenotazioni.contaNonConcluse(esistente);
        if (attive > 0) {
            throw new EliminazioneNonConsentitaException(attive);
        }
        DatiArchivio precedente = fotografa();
        prenotazioni.rimuoviConcluse(esistente);
        aule.rimuovi(codice);
        salvaORipristina(precedente);
    }

    /**
     * @brief Inserisce un nuovo docente e salva l'archivio su file (`FI6`, `FI26`).
     *
     * @param[in] docente Docente da registrare.
     * @throws DatiNonValidiException Se i dati violano `ED2` o l'e-mail e duplicata/non ammessa.
     * @throws PersistenzaException Se il salvataggio fallisce (stato ripristinato in memoria).
     */
    public void inserisciDocente(Docente docente) throws DatiNonValidiException, PersistenzaException {
        DatiArchivio precedente = fotografa();
        docenti.inserisci(docente);
        salvaORipristina(precedente);
    }

    /**
     * @brief Modifica anagrafica ed e-mail di un docente preservando le associazioni alle prenotazioni (`FI7`, `FI26`).
     *
     * @param[in] emailAttuale E-mail attuale del docente.
     * @param[in] nome Nuovo nome.
     * @param[in] cognome Nuovo cognome.
     * @param[in] nuovaEmail Nuova e-mail istituzionale.
     * @throws ElementoNonTrovatoException Se il docente non e registrato.
     * @throws DatiNonValidiException Se i nuovi dati violano `ED2` o `nuovaEmail` e gia in uso.
     * @throws PersistenzaException Se il salvataggio fallisce (stato ripristinato in memoria).
     */
    public void modificaDocente(String emailAttuale, String nome, String cognome, String nuovaEmail)
            throws ElementoNonTrovatoException, DatiNonValidiException, PersistenzaException {
        DatiArchivio precedente = fotografa();
        docenti.modifica(emailAttuale, nome, cognome, nuovaEmail);
        salvaORipristina(precedente);
    }

    /**
     * @brief Elimina un docente privo di prenotazioni in corso o future rimuovendone quelle concluse (`FI8`, `FI26`).
     *
     * @param[in] email E-mail del docente da eliminare.
     * @throws ElementoNonTrovatoException Se il docente non esiste in archivio.
     * @throws EliminazioneNonConsentitaException Se al docente risultano associate prenotazioni non concluse.
     * @throws PersistenzaException Se il salvataggio fallisce (stato ripristinato in memoria).
     */
    public void eliminaDocente(String email)
            throws ElementoNonTrovatoException, EliminazioneNonConsentitaException, PersistenzaException {
        Docente esistente = docenti.trova(email);
        int attive = prenotazioni.contaNonConcluse(esistente);
        if (attive > 0) {
            throw new EliminazioneNonConsentitaException(attive);
        }
        DatiArchivio precedente = fotografa();
        prenotazioni.rimuoviConcluse(esistente);
        docenti.rimuovi(email);
        salvaORipristina(precedente);
    }

    /**
     * @brief Registra una prenotazione singola verificando esistenza di aula e docente e assenza di conflitti (`FI12`, `FI26`).
     *
     * @param[in] p Prenotazione da inserire.
     * @throws DatiNonValidiException Se i vincoli temporali o di capienza sono violati.
     * @throws ElementoNonTrovatoException Se l'aula o il docente associati non esistono piu in archivio.
     * @throws SovrapposizioneException Se sono rilevati conflitti (`FI20`, `FI21`).
     * @throws PersistenzaException Se il salvataggio fallisce (stato ripristinato in memoria).
     */
    public void inserisciPrenotazione(Prenotazione p)
            throws DatiNonValidiException, ElementoNonTrovatoException, SovrapposizioneException, PersistenzaException {
        Prenotazione richiesta = risolviRiferimenti(p);
        DatiArchivio precedente = fotografa();
        prenotazioni.inserisci(richiesta);
        salvaORipristina(precedente);
    }

    /**
     * @brief Registra un'intera serie ricorrente e salva l'archivio su file (`FI13`, `FI26`).
     *
     * @param[in] occorrenze Lista delle occorrenze della serie da salvare.
     * @throws DatiNonValidiException Se una o piu occorrenze violano i vincoli di dominio.
     * @throws ElementoNonTrovatoException Se aula o docente associati non esistono in archivio.
     * @throws SovrapposizioneException Se una o piu occorrenze generano conflitti.
     * @throws PersistenzaException Se il salvataggio fallisce (stato ripristinato in memoria).
     */
    public void inserisciSerie(List<Prenotazione> occorrenze)
            throws DatiNonValidiException, ElementoNonTrovatoException, SovrapposizioneException, PersistenzaException {
        if (occorrenze == null || occorrenze.isEmpty()) {
            throw new DatiNonValidiException("occorrenze", "La serie deve contenere almeno una prenotazione");
        }
        List<Prenotazione> richieste = new ArrayList<>(occorrenze.size());
        for (Prenotazione p : occorrenze) {
            richieste.add(risolviRiferimenti(p));
        }
        DatiArchivio precedente = fotografa();
        prenotazioni.inserisciTutte(richieste);
        salvaORipristina(precedente);
    }

    /**
     * @brief Modifica una prenotazione futura esistente e salva l'archivio (`FI18`, `FI26`).
     *
     * @param[in] originale Prenotazione da sostituire.
     * @param[in] nuova Nuova versione della prenotazione.
     * @throws ElementoNonTrovatoException Se `originale`, aula o docente non esistono.
     * @throws DatiNonValidiException Se la modifica viola i vincoli statici o riguarda una prenotazione gia iniziata.
     * @throws SovrapposizioneException Se i nuovi dati provocano conflitti.
     * @throws PersistenzaException Se il salvataggio fallisce (stato ripristinato in memoria).
     */
    public void modificaPrenotazione(Prenotazione originale, Prenotazione nuova)
            throws ElementoNonTrovatoException, DatiNonValidiException, SovrapposizioneException, PersistenzaException {
        Prenotazione richiesta = risolviRiferimenti(nuova);
        Prenotazione daSalvare = richiesta;
        if (originale != null) {
            daSalvare = new Prenotazione(
                    originale.getId(),
                    richiesta.getAula(),
                    richiesta.getDocente(),
                    richiesta.getTipo(),
                    richiesta.getDenominazione(),
                    richiesta.getPartecipanti(),
                    richiesta.getData(),
                    richiesta.getOraInizio(),
                    richiesta.getOraFine());
            daSalvare.setSerie(originale.getIdSerie(), originale.getDataTermineSerie());
        }
        DatiArchivio precedente = fotografa();
        prenotazioni.sostituisci(originale, daSalvare);
        salvaORipristina(precedente);
    }

    /**
     * @brief Cancella una singola prenotazione e salva l'archivio su file (`FI16`, `FI26`).
     *
     * @param[in] p Prenotazione da eliminare.
     * @throws ElementoNonTrovatoException Se la prenotazione non e presente in archivio.
     * @throws PersistenzaException Se il salvataggio fallisce (stato ripristinato in memoria).
     */
    public void cancellaPrenotazione(Prenotazione p)
            throws ElementoNonTrovatoException, PersistenzaException {
        DatiArchivio precedente = fotografa();
        prenotazioni.rimuovi(p);
        salvaORipristina(precedente);
    }

    /**
     * @brief Cancella un'occorrenza futura e tutte le successive della serie salvando l'archivio (`FI17`, `FI26`).
     *
     * @param[in] occorrenza Occorrenza iniziale da cui rimuovere fino al termine della serie.
     * @return Numero di prenotazioni cancellate.
     * @throws ElementoNonTrovatoException Se `occorrenza` non e presente in archivio.
     * @throws DatiNonValidiException Se la prenotazione e singola o gia iniziata.
     * @throws PersistenzaException Se il salvataggio fallisce (stato ripristinato in memoria).
     */
    public int cancellaOccorrenzaESuccessive(Prenotazione occorrenza)
            throws ElementoNonTrovatoException, DatiNonValidiException, PersistenzaException {
        DatiArchivio precedente = fotografa();
        int rimosse = prenotazioni.rimuoviOccorrenzaESuccessive(occorrenza);
        salvaORipristina(precedente);
        return rimosse;
    }

    /**
     * @brief Calcola le alternative possibili per risolvere un conflitto (`FI19`).
     *
     * @param[in] richiesta Prenotazione richiesta.
     * @param[in] conflittoData Conflitto riscontrato sulla data.
     * @param[in] esclusa Prenotazione da escludere in caso di modifica (`null` in inserimento).
     * @return Lista di alternative valide (`0..2` elementi).
     */
    public List<Prenotazione> calcolaAlternative(Prenotazione richiesta, Conflitto conflittoData, Prenotazione esclusa) {
        return calcolatoreAlternative.calcola(richiesta, conflittoData, esclusa);
    }

    /**
     * @brief Verifica il docente e associa alla richiesta l'aula registrata.
     *
     * GestorePrenotazioni controlla così la capienza attuale (FI24) anche
     * quando la richiesta contiene una copia dell'aula con dati superati.
     *
     * @param[in] p Prenotazione da verificare.
     * @return Prenotazione con l'aula registrata, lo stesso ID e gli stessi dati di serie.
     * @throws DatiNonValidiException Se mancano la prenotazione, l'aula o il docente.
     * @throws ElementoNonTrovatoException Se l'aula o il docente non risultano in archivio.
     */
    private Prenotazione risolviRiferimenti(Prenotazione p)
            throws DatiNonValidiException, ElementoNonTrovatoException {
        if (p == null) {
            throw new DatiNonValidiException("prenotazione", "La prenotazione non può essere nulla");
        }
        if (p.getAula() == null) {
            throw new DatiNonValidiException("aula", "L'aula associata alla prenotazione è obbligatoria");
        }
        if (p.getDocente() == null) {
            throw new DatiNonValidiException("docente", "Il docente responsabile della prenotazione è obbligatorio");
        }
        Aula aulaRegistrata = aule.trova(p.getAula().getCodice());
        Docente registrato = docenti.trova(p.getDocente().getEmail());
        if (!registrato.getId().equals(p.getDocente().getId())) {
            throw new ElementoNonTrovatoException(p.getDocente().getEmail());
        }

        // Il solo codice non distingue due istanze con capienze diverse.
        if (p.getAula() == aulaRegistrata) {
            return p;
        }
        return p.conAula(aulaRegistrata);
    }

    private void salvaORipristina(DatiArchivio precedente) throws PersistenzaException {
        try {
            if (backupDanneggiatoPendente) {
                persistenza.conservaCopiaDanneggiata();
                backupDanneggiatoPendente = false;
            }
            DatiArchivio corrente = new DatiArchivio(
                    aule.getElenco(), docenti.getElenco(), prenotazioni.getElenco());
            persistenza.salva(corrente);
        } catch (PersistenzaException e) {
            ripristina(precedente);
            throw e;
        }
    }

    private DatiArchivio fotografa() {
        return new DatiArchivio(aule.getElenco(), docenti.getElenco(), prenotazioni.getElenco()).copiaProfonda();
    }

    private void ripristina(DatiArchivio precedente) {
        aule.ripristina(precedente.getAule());
        docenti.ripristina(precedente.getDocenti());
        prenotazioni.ripristina(precedente.getPrenotazioni());
    }

    /**
     * @brief Prepara l'archivio vuoto dopo un errore di caricamento segnalando il backup al primo salvataggio (`FI26.2`).
     */
    public void proseguiDopoDanno() {
        inizializzaVuoto();
        this.backupDanneggiatoPendente = true;
    }
}
