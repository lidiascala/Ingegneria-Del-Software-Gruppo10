/**
 * @file VistaPrincipale.java
 * @brief Finestra principale dell'applicazione che ospita la navigazione tra le tre aree (`IU1`).
 * @author Andrea Sabatino Ripa
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre;

import java.util.function.Consumer;

/**
 * @class VistaPrincipale
 * @brief Contenitore principale della GUI (`VistaAule`, `VistaDocenti`, `VistaPrenotazioni`) e gestore dei messaggi globali di avvio (`BF1`).
 */
public class VistaPrincipale {

    private VistaAule vistaAule;
    private VistaDocenti vistaDocenti;
    private VistaPrenotazioni vistaPrenotazioni;

    /**
     * @brief Costruisce la finestra principale e le tre viste delle aree funzionali.
     */
    public VistaPrincipale() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la sotto-vista dell'area Aule.
     *
     * @return Istanza di `VistaAule`.
     */
    public VistaAule getVistaAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la sotto-vista dell'area Docenti.
     *
     * @return Istanza di `VistaDocenti`.
     */
    public VistaDocenti getVistaDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la sotto-vista dell'area Prenotazioni.
     *
     * @return Istanza di `VistaPrenotazioni`.
     */
    public VistaPrenotazioni getVistaPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Visualizza la finestra principale all'avvio dell'applicazione.
     */
    public void mostra() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un avviso non bloccante (es. fallback su configurazione non valida all'avvio, `FI27`).
     *
     * @param[in] messaggio Testo dell'avviso da presentare all'Addetto.
     */
    public void mostraAvviso(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede all'Addetto se proseguire con un archivio vuoto quando il file locale risulta danneggiato (`FI26.2`).
     *
     * @param[in] messaggio Messaggio che descrive il problema sul file di archivio.
     * @return `true` se l'Addetto sceglie di proseguire con archivio vuoto, `false` se preferisce chiudere.
     */
    public boolean chiediSeProseguireConArchivioVuoto(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiude la finestra principale e termina la sessione grafica.
     */
    public void chiudi() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra l'azione da invocare al cambio di area selezionata dall'Addetto (`IU1`, `IU2`).
     *
     * @param[in] azione Callback `Consumer<Area>` che riceve la nuova area attiva.
     */
    public void setOnCambioArea(Consumer<Area> azione) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
