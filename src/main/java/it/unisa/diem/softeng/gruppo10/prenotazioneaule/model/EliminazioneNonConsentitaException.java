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
public class EliminazioneNonConsentitaException extends Exception {

    private int numeroPrenotazioni;

    public EliminazioneNonConsentitaException(int numeroPrenotazioni) {
        super("Eliminazione non consentita: presenti prenotazioni in corso o future");
        this.numeroPrenotazioni = numeroPrenotazioni;
    }

    public int getNumeroPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }
}

