package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

public interface Persistenza {

    boolean esiste();

    DatiArchivio carica() throws ArchivioDanneggiatoException, PersistenzaException;

    void salva(DatiArchivio dati) throws PersistenzaException;

    void conservaCopiaDanneggiata() throws PersistenzaException;
}
