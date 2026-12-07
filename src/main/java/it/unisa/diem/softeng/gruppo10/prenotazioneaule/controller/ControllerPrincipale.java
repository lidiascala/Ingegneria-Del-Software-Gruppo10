/**
 * @file ControllerPrincipale.java
 * @brief Controller orchestratore dell'avvio applicativo e del cambio tra aree funzionali (`BF1`, `IU1`).
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.controller;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Archivio;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.Area;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.VistaPrincipale;
import java.util.List;

/**
 * @class ControllerPrincipale
 * @brief Coordina i controller delle tre aree e gestisce caricamento iniziale ed errori di archivio all'avvio.
 */
public class ControllerPrincipale {

    private Archivio archivio;
    private VistaPrincipale vista;
    private ControllerAule controllerAule;
    private ControllerDocenti controllerDocenti;
    private ControllerPrenotazioni controllerPrenotazioni;
    private List<String> avvisiConfigurazione;

    /**
     * @brief Costruisce il controller principale ricevendo modello, vista e avvisi di configurazione iniziali (`FI27`).
     *
     * @param[in] archivio Facciata del modello applicativo.
     * @param[in] vista Finestra principale della GUI.
     * @param[in] avvisiConfigurazione Eventuali avvisi generati dal `LettoreConfigurazione` all'avvio.
     * @pre `archivio != null && vista != null && avvisiConfigurazione != null`
     */
    public ControllerPrincipale(Archivio archivio, VistaPrincipale vista, List<String> avvisiConfigurazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Avvia l'applicazione caricando l'archivio, mostrando eventuali avvisi e aprendo la vista principale (`BF1`).
     */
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
