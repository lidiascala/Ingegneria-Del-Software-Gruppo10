package it.unisa.diem.softeng.gruppo10.prenotazioneaule.controller;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Archivio;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Conflitto;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Prenotazione;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.VistaPrenotazioni;
import java.time.LocalDate;

public class ControllerPrenotazioni {

    private Archivio archivio;
    private VistaPrenotazioni vista;

    public ControllerPrenotazioni(Archivio archivio, VistaPrenotazioni vista) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void aggiornaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onFiltra() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onRimuoviFiltri() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onCercaDisponibili() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onPrenotaDaDisponibilita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onInserisci() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onModifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onCancella() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private Prenotazione risolviConflitto(Prenotazione richiesta, Conflitto conflittoData, Prenotazione esclusa) {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onInserisciSerie(Prenotazione prima, LocalDate termine) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
