/**
 * @file ControllerAule.java
 * @brief Controller dell'area Aule che coordina `VistaAule`, `FormAula` e `Archivio`.
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.controller;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Archivio;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.VistaAule;

/**
 * @class ControllerAule
 * @brief Gestisce ricerca, inserimento, modifica ed eliminazione delle aule in risposta agli eventi della vista (`BF2`).
 */
public class ControllerAule {

    private Archivio archivio;
    private VistaAule vista;

    /**
     * @brief Costruisce il controller dell'area Aule collegando le callback della vista al modello.
     *
     * @param[in] archivio Facciata del modello applicativo.
     * @param[in] vista Vista grafica dedicata alle aule.
     * @pre `archivio != null && vista != null`
     */
    public ControllerAule(Archivio archivio, VistaAule vista) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ricarica l'elenco delle aule applicando i criteri attivi e ripristinando la selezione (`IU2`, `IU6`).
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
