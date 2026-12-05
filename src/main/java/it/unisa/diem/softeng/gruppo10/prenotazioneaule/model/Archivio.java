package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.Clock;
import java.util.List;

public class Archivio {

    private Persistenza persistenza;
    private Configurazione configurazione;
    private GestoreAule aule;
    private GestoreDocenti docenti;
    private GestorePrenotazioni prenotazioni;
    private CalcolatoreAlternative calcolatoreAlternative;
    private boolean backupDanneggiatoPendente;

    public Archivio(Persistenza persistenza, Configurazione configurazione, Clock orologio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void carica() throws ArchivioDanneggiatoException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void inizializzaVuoto() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public GestoreAule getAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public GestoreDocenti getDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public GestorePrenotazioni getPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void inserisciAula(Aula aula) throws DatiNonValidiException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void modificaAula(String codice, String nome, String edificio, int piano, int capienza)
            throws ElementoNonTrovatoException, DatiNonValidiException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void eliminaAula(String codice)
            throws ElementoNonTrovatoException, EliminazioneNonConsentitaException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void inserisciDocente(Docente docente) throws DatiNonValidiException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void modificaDocente(String emailAttuale, String nome, String cognome, String nuovaEmail)
            throws ElementoNonTrovatoException, DatiNonValidiException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void eliminaDocente(String email)
            throws ElementoNonTrovatoException, EliminazioneNonConsentitaException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void inserisciPrenotazione(Prenotazione p)
            throws DatiNonValidiException, ElementoNonTrovatoException, SovrapposizioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void inserisciSerie(List<Prenotazione> occorrenze)
            throws DatiNonValidiException, ElementoNonTrovatoException, SovrapposizioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void modificaPrenotazione(Prenotazione originale, Prenotazione nuova)
            throws ElementoNonTrovatoException, DatiNonValidiException, SovrapposizioneException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void cancellaPrenotazione(Prenotazione p)
            throws ElementoNonTrovatoException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public int cancellaOccorrenzaESuccessive(Prenotazione occorrenza)
            throws ElementoNonTrovatoException, DatiNonValidiException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Prenotazione> calcolaAlternative(Prenotazione richiesta, Conflitto conflittoData, Prenotazione esclusa) {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void salvaORipristina(DatiArchivio precedente) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    private DatiArchivio fotografa() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void ripristina(DatiArchivio precedente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void proseguiDopoDanno() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
