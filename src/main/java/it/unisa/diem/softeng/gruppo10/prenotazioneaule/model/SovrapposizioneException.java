/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

/**
 *
 * @author lilly
 */
import java.util.List;

public class SovrapposizioneException extends Exception {

    private List<Conflitto> conflitti;

    public SovrapposizioneException(List<Conflitto> conflitti) {
        super("Rilevata sovrapposizione con prenotazioni esistenti");
        this.conflitti = conflitti;
    }

    public List<Conflitto> getConflitti() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
