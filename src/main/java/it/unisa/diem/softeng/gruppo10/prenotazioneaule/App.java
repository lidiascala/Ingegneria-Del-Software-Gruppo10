/**
 * @file App.java
 * @brief Punto di ingresso (entry point) dell'applicazione Prenotazione Aule.
 * @author Manuel Sabato
 * @author Andrea Sabatino Ripa
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule;

import it.unisa.diem.softeng.gruppo10.prenotazioneaule.controller.ControllerPrincipale;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Archivio;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Configurazione;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.LettoreConfigurazione;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.Persistenza;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.model.PersistenzaSuFile;
import it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre.VistaPrincipale;
import java.nio.file.Paths;
import java.time.Clock;
import java.util.List;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * @class App
 * @brief Classe di avvio che inizializza configurazione, persistenza, modello, vista e controller principale (`BF1`).
 *
 * Determina i percorsi dei file esterni da riga di comando oppure tramite i valori predefiniti portabili
 * nella cartella `.prenotazioneaule` dentro la home dell'utente (`ED4`, `ED5`, `NF3.2`).
 */
public class App extends Application {

    private static final String CARTELLA_DATI = ".prenotazioneaule";
    private static final String FILE_ARCHIVIO = "archivio.dat";
    private static final String FILE_CONFIGURAZIONE = "config.properties";

    /**
     * @brief Inizializza il grafo dei componenti applicativi sul JavaFX Application Thread e avvia il controller principale (`BF1`).
     *
     * @param[in] primaryStage Stage primario creato dal runtime JavaFX (la finestra applicativa e gestita da `VistaPrincipale`).
     */
    @Override
    public void start(Stage primaryStage) {
        List<String> argomenti = getParameters().getRaw();
        String percorsoArchivio = risolviPercorso(argomenti, 0, FILE_ARCHIVIO);
        String percorsoConfigurazione = risolviPercorso(argomenti, 1, FILE_CONFIGURAZIONE);

        LettoreConfigurazione lettore = new LettoreConfigurazione();
        Configurazione configurazione = lettore.leggi(percorsoConfigurazione);
        List<String> avvisiConfigurazione = lettore.getAvvisi();

        Persistenza persistenza = new PersistenzaSuFile(percorsoArchivio);
        Archivio archivio = new Archivio(persistenza, configurazione, Clock.systemDefaultZone());

        VistaPrincipale vistaPrincipale = new VistaPrincipale();
        ControllerPrincipale controllerPrincipale =
                new ControllerPrincipale(archivio, vistaPrincipale, avvisiConfigurazione);
        controllerPrincipale.avvia();
    }

    /**
     * @brief Metodo principale di avvio dell'applicazione desktop stand-alone (`IS1`).
     *
     * @param[in] args Argomenti opzionali da riga di comando: `args[0]` indica il percorso del file di archivio
     *                 (valore predefinito calcolato tramite `System.getProperty("user.home")` e `java.nio.file.Paths`
     *                 in `.prenotazioneaule/archivio.dat`); `args[1]` indica il percorso del file `.properties` di
     *                 configurazione (valore predefinito `.prenotazioneaule/config.properties` nella home dell'utente).
     */
    public static void main(String[] args) {
        launch(args != null ? args : new String[0]);
    }

    private static String risolviPercorso(List<String> argomenti, int indice, String nomeFilePredefinito) {
        if (argomenti != null && indice < argomenti.size()) {
            String valore = argomenti.get(indice);
            if (valore != null && !valore.trim().isEmpty()) {
                return valore.trim();
            }
        }
        return Paths.get(System.getProperty("user.home"), CARTELLA_DATI, nomeFilePredefinito).toString();
    }
}
