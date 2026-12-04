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
import java.time.LocalDate;
import java.util.List;

public class Conflitto {

    private CausaConflitto causa;
    private LocalDate data;
    private List<Prenotazione> prenotazioniInConflitto;

    public Conflitto(CausaConflitto causa, LocalDate data, List<Prenotazione> prenotazioniInConflitto) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public CausaConflitto getCausa() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public LocalDate getData() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public List<Prenotazione> getPrenotazioniInConflitto() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
