package it.unisa.diem.softeng.gruppo10.prenotazioneaule.controller;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Archivio;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.Area;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.VistaPrincipale;
import java.util.List;

public class ControllerPrincipale {

    private Archivio archivio;
    private VistaPrincipale vista;
    private ControllerAule controllerAule;
    private ControllerDocenti controllerDocenti;
    private ControllerPrenotazioni controllerPrenotazioni;
    private List<String> avvisiConfigurazione;

    public ControllerPrincipale(Archivio archivio, VistaPrincipale vista, List<String> avvisiConfigurazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void avvia() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void caricaArchivio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onCambioArea(Area area) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
