package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

public class ArchivioDanneggiatoException extends PersistenzaException {

    public ArchivioDanneggiatoException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
