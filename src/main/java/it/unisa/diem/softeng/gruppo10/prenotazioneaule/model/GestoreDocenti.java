package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.List;

public class GestoreDocenti {

    private List<Docente> docenti;
    private Configurazione configurazione;

    public GestoreDocenti(Configurazione configurazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    void inserisci(Docente docente) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    void modifica(String emailAttuale, String nome, String cognome, String nuovaEmail)
            throws ElementoNonTrovatoException, DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    Docente rimuovi(String email) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Docente trova(String email) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Docente> getElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Docente> cercaPerCognome(String testo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Docente> cercaPerEmail(String testo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void validaEmail(String email) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void validaDati(String nome, String cognome) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    void ripristina(List<Docente> docenti) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
