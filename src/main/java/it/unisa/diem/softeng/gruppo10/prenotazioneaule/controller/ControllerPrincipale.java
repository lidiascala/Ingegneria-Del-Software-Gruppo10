/**
 * @file ControllerPrincipale.java
 * @brief Controller orchestratore dell'avvio applicativo e del cambio tra aree funzionali (`BF1`, `IU1`).
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.controller;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Archivio;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.ArchivioDanneggiatoException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.PersistenzaException;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.Area;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.VistaPrincipale;
import java.util.List;
import java.util.Objects;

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
        // Salva i riferimenti ricevuti da App. requireNonNull fa rispettare la @pre:
        // se uno è null il programma si ferma subito con un messaggio chiaro.
        // Stesso stile dei costruttori di ControllerAule, ControllerDocenti e ControllerPrenotazioni.
        this.archivio = Objects.requireNonNull(archivio, "L'archivio non può essere nullo.");
        this.vista = Objects.requireNonNull(vista, "La vista principale non può essere nulla.");
        this.avvisiConfigurazione = Objects.requireNonNull(
                avvisiConfigurazione, "La lista degli avvisi non può essere nulla.");

        // Crea i tre controller delle aree. Ognuno riceve lo stesso archivio (il modello è uno solo)
        // e la propria sotto-vista, presa dalla finestra principale.
        this.controllerAule = new ControllerAule(archivio, vista.getVistaAule());
        this.controllerDocenti = new ControllerDocenti(archivio, vista.getVistaDocenti());
        this.controllerPrenotazioni = new ControllerPrenotazioni(archivio, vista.getVistaPrenotazioni());

        // Registra la reazione al cambio di area: quando l'Addetto passa ad Aule, Docenti
        // o Prenotazioni, la vista chiama onCambioArea passando l'area scelta.
        this.vista.setOnCambioArea(this::onCambioArea);
    }

    /**
     * @brief Avvia l'applicazione caricando l'archivio, mostrando eventuali avvisi e aprendo la vista principale (`BF1`).
     */
    public void avvia() {
        // FI27: mostra uno alla volta gli eventuali avvisi raccolti dal LettoreConfigurazione
        // (es. file di configurazione non valido -> uso dei valori predefiniti).
        for (String messaggio : avvisiConfigurazione) {
            vista.mostraAvviso(messaggio);
        }

        // BF1 / FI26: carica l'archivio; la finestra principale si apre solo se si può proseguire
        // (opt [avvio riuscito] nel diagramma di sequenza 1).
        if (caricaArchivio()) {
            controllerAule.aggiornaElenco();
            vista.mostra();
        }
    }

    private boolean caricaArchivio() {
         String messaggio;
        try {
            // FI26.1: se il file non esiste Archivio parte da vuoto da solo;
            // se esiste ed è integro lo carica. In entrambi i casi si prosegue.
            archivio.carica();
            return true;
        } catch (ArchivioDanneggiatoException e) {
            // FI26.2: file presente ma corrotto o illeggibile.
            messaggio = "Il file di archivio risulta danneggiato o illeggibile.";
        } catch (PersistenzaException e) {
            // Altro errore di lettura: gestito come il file danneggiato (scelta concordata).
            messaggio = "Si è verificato un errore durante la lettura del file di archivio.";
        }

        // Si arriva qui solo se il caricamento è fallito: decide l'Addetto.
        if (vista.chiediSeProseguireConArchivioVuoto(messaggio)) {
            // Archivio vuoto in memoria; al primo salvataggio Archivio conserva
            // una copia del file danneggiato invece di sovrascriverlo e basta.
            archivio.proseguiDopoDanno();
            return true;
        }

        // L'Addetto sceglie di chiudere: il file non viene toccato.
        vista.chiudi();
        return false;
    }
    

    private void onCambioArea(Area area) {
        switch (area) {
            case AULE:
                controllerAule.aggiornaElenco();
                break;
            case DOCENTI:
                controllerDocenti.aggiornaElenco();
                break;
            case PRENOTAZIONI:
                controllerPrenotazioni.aggiornaElenco();
                break;
        }
    }
}
