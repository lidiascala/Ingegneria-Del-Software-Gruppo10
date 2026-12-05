package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class GestorePrenotazioni {

    private List<Prenotazione> prenotazioni;
    private Configurazione configurazione;
    private Clock orologio;

    public GestorePrenotazioni(Configurazione configurazione, Clock orologio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    void inserisci(Prenotazione p) throws DatiNonValidiException, SovrapposizioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    void inserisciTutte(List<Prenotazione> occorrenze)
            throws DatiNonValidiException, SovrapposizioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    void sostituisci(Prenotazione originale, Prenotazione nuova)
            throws ElementoNonTrovatoException, DatiNonValidiException, SovrapposizioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    void rimuovi(Prenotazione p) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Da implementare");
    }

    int rimuoviOccorrenzaESuccessive(Prenotazione occorrenza)
            throws ElementoNonTrovatoException, DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    void rimuoviConcluse(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    void rimuoviConcluse(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    void valida(Prenotazione p) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Conflitto> verificaConflitti(Prenotazione p, Prenotazione esclusa) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Prenotazione> generaOccorrenze(Prenotazione prima, LocalDate dataTermine)
            throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public int contaOccorrenzeDaRimuovere(Prenotazione occorrenza) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public int contaNonConcluse(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public int contaNonConcluse(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public int maxPartecipantiNonConcluse(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Prenotazione> getElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Prenotazione> filtra(Aula aula, Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Aula> auleDisponibili(List<Aula> aule, LocalDate data, LocalTime inizio,
                                      LocalTime fine, Integer capienzaMinima) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalDateTime adesso() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Conflitto> conflittiSerie(List<Prenotazione> occorrenze) {
        throw new UnsupportedOperationException("Da implementare");
    }

    void ripristina(List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
