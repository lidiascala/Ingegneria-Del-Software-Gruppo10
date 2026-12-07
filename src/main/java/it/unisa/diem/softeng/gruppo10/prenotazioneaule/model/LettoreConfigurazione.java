/**
 * @file LettoreConfigurazione.java
 * @brief Carica da file esterno i parametri configurabili del sistema (`FI27`, `ED5`).
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.List;

/**
 * @class LettoreConfigurazione
 * @brief Legge fascia oraria prenotabile e domini e-mail ammessi da file `.properties` applicando fallback predefiniti con avvisi (`ED5`, `FI27`).
 *
 * Utilizza `java.util.Properties` della libreria standard Java sul formato testuale `chiave=valore`, senza dipendenze esterne (`IS1`, `NF1`).
 */
public class LettoreConfigurazione {

    private List<String> avvisi;

    /**
     * @brief Costruisce un lettore di configurazione pronto all'uso.
     */
    public LettoreConfigurazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Legge la configurazione dal percorso indicato, sostituendo eventuali valori mancanti o non validi con i default (`FI27`).
     *
     * Il file segue il formato `.properties` (`chiave=valore`) letto tramite `java.util.Properties` e riconosce le chiavi
     * `orario.minimo` (predefinito `08:00`), `orario.massimo` (predefinito `20:00`) e `domini.ammessi`
     * (elenco separato da virgola, confronto case-insensitive, predefinito `@unisa.it`).
     * Eventuali anomalie rilevate vengono registrate nella lista interna degli avvisi senza interrompere l'avvio.
     *
     * @param[in] percorso Percorso del file `.properties` di configurazione esterno.
     * @return Istanza valida di `Configurazione`.
     * @post `getAvvisi()` contiene gli eventuali messaggi informativi da mostrare all'Addetto (`BF1`).
     */
    public Configurazione leggi(String percorso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce gli avvisi generati durante l'ultima operazione `leggi()`.
     *
     * @return Una `List<String>` di messaggi di avviso (vuota se tutti i parametri erano validi).
     */
    public List<String> getAvvisi() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
