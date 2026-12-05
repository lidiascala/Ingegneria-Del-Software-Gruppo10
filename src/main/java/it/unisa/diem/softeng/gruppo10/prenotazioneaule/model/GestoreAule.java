package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.List;

public class GestoreAule {

    private List<Aula> aule;

    public GestoreAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    void inserisci(Aula aula) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    void modifica(String codice, String nome, String edificio, int piano, int capienza)
            throws ElementoNonTrovatoException, DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    Aula rimuovi(String codice) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Aula trova(String codice) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Aula> getElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Aula> cercaPerNome(String testo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Aula> cercaPerCodice(String testo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Aula> cercaPerCapienzaMinima(int capienza) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void validaDati(String codice, String nome, String edificio, int capienza)
            throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    void ripristina(List<Aula> aule) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
