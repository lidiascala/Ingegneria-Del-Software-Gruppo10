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
public class DatiNonValidiException extends Exception {

    private String campo;

    public DatiNonValidiException(String campo, String motivo) {
        super(motivo);
        this.campo = campo;
    }

    public String getCampo() {
        throw new UnsupportedOperationException("Da implementare");
    }
}

