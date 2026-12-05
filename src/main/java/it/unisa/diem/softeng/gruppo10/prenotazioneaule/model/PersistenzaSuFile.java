package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

public class PersistenzaSuFile implements Persistenza {

    private String percorso;

    public PersistenzaSuFile(String percorso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    @Override
    public boolean esiste() {
        throw new UnsupportedOperationException("Da implementare");
    }

    @Override
    public DatiArchivio carica() throws ArchivioDanneggiatoException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    @Override
    public void salva(DatiArchivio dati) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    @Override
    public void conservaCopiaDanneggiata() throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
