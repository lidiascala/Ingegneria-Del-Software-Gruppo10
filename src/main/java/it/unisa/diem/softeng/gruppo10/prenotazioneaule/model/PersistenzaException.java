package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

public class PersistenzaException extends Exception {

    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
