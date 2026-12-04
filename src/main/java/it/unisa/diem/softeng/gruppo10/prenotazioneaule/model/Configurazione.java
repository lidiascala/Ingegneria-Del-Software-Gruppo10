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
import java.time.LocalTime;
import java.util.Set;

public class Configurazione {

    private LocalTime orarioMinimo;
    private LocalTime orarioMassimo;
    private Set<String> dominiAmmessi;

    public Configurazione(LocalTime orarioMinimo, LocalTime orarioMassimo, Set<String> dominiAmmessi) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public static Configurazione predefinita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalTime getOrarioMinimo() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalTime getOrarioMassimo() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public boolean isFasciaAmmessa(LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public boolean isDominioAmmesso(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public Set<String> getDominiAmmessi() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
