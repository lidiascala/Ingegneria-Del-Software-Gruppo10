/**
 * @file App.java
 * @brief Punto di ingresso (entry point) dell'applicazione Prenotazione Aule.
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule;

/**
 * @class App
 * @brief Classe di avvio che inizializza configurazione, persistenza, modello, vista e controller principale (`BF1`).
 *
 * Determina i percorsi dei file esterni da riga di comando oppure tramite i valori predefiniti portabili
 * nella cartella `.prenotazioneaule` dentro la home dell'utente (`ED4`, `ED5`, `NF3.2`).
 */
public class App {

    /**
     * @brief Metodo principale di avvio dell'applicazione desktop stand-alone (`IS1`).
     *
     * @param[in] args Argomenti opzionali da riga di comando: `args[0]` indica il percorso del file di archivio
     *                 (valore predefinito calcolato tramite `System.getProperty("user.home")` e `java.nio.file.Paths`
     *                 in `.prenotazioneaule/archivio.dat`); `args[1]` indica il percorso del file `.properties` di
     *                 configurazione (valore predefinito `.prenotazioneaule/config.properties` nella home dell'utente).
     */
    public static void main(String[] args) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
