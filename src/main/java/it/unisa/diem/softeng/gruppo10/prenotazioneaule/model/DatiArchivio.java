package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.List;

public class DatiArchivio {

    private List<Aula> aule;
    private List<Docente> docenti;
    private List<Prenotazione> prenotazioni;

    public DatiArchivio(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Aula> getAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Docente> getDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Prenotazione> getPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public DatiArchivio copiaProfonda() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
