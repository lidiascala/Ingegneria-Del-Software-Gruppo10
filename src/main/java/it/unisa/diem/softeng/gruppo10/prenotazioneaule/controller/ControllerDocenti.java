/**
 * @file ControllerDocenti.java
 * @brief Controller dell'area Docenti che coordina `VistaDocenti`, `FormDocente` e `Archivio`.
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.controller;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Archivio;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.VistaDocenti;

/**
 * @class ControllerDocenti
 * @brief Gestisce consultazione, ricerca, inserimento, modifica ed eliminazione dei docenti (`BF3`).
 */
public class ControllerDocenti {

    private Archivio archivio;
    private VistaDocenti vista;

    /**
     * @brief Costruisce il controller dell'area Docenti collegando vista e modello.
     *
     * @param[in] archivio Facciata del modello applicativo.
     * @param[in] vista Vista grafica dedicata ai docenti.
     * @pre `archivio != null && vista != null`
     */
    public ControllerDocenti(Archivio archivio, VistaDocenti vista) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ricarica l'elenco dei docenti applicando i criteri attivi e ripristinando la selezione (`IU2`, `IU11`).
     */
    public void aggiornaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onCerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onRimuoviCriterio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onInserisci() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onModifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    private void onElimina() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
