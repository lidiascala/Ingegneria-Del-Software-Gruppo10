/**
 * @file LettoreConfigurazione.java
 * @brief Carica da file esterno i parametri configurabili del sistema (`FI27`, `ED5`).
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;

/**
 * @class LettoreConfigurazione
 * @brief Legge fascia oraria prenotabile e domini e-mail ammessi da file `.properties` applicando fallback predefiniti con avvisi (`ED5`, `FI27`).
 *
 * Utilizza `java.util.Properties` della libreria standard Java sul formato testuale `chiave=valore`, senza dipendenze esterne (`IS1`, `NF1`).
 */
public class LettoreConfigurazione {

    private final List<String> avvisi;

    /**
     * @brief Costruisce un lettore di configurazione pronto all'uso.
     */
    public LettoreConfigurazione() {
        avvisi = new ArrayList<>();
    }

    /**
     * @brief Legge la configurazione dal percorso indicato, sostituendo eventuali valori mancanti o non validi con i default (`FI27`).
     *
     * Il file segue il formato `.properties` (`chiave=valore`) letto tramite `java.util.Properties` e riconosce le chiavi
     * `orario.minimo` (predefinito `08:00`), `orario.massimo` (predefinito `20:00`) e `domini.ammessi`
     * (elenco separato da virgole, dominio predefinito `unisa.it`).
     * Nel file ogni dominio può avere una chiocciola iniziale. Il lettore elimina gli spazi
     * alle estremità di ogni voce e memorizza i domini in minuscolo, senza chiocciola.
     * Se una voce è vuota o non valida, ripristina l'intero elenco dei domini predefiniti.
     * Eventuali anomalie rilevate vengono registrate nella lista interna degli avvisi senza interrompere l'avvio.
     *
     * @param[in] percorso Percorso del file `.properties` di configurazione esterno.
     * @return Istanza valida di `Configurazione`.
     * @post `getAvvisi()` contiene gli eventuali messaggi informativi da mostrare all'Addetto (`BF1`).
     */
    public Configurazione leggi(String percorso) {
        avvisi.clear();
        Configurazione base = Configurazione.predefinita();
        Properties proprieta = new Properties();

        if (percorso == null || percorso.trim().isEmpty()) {
            avvisi.add("Percorso di configurazione assente. Uso i valori predefiniti.");
            return base;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                Paths.get(percorso), StandardCharsets.UTF_8)) {
            proprieta.load(reader);
        } catch (IOException | IllegalArgumentException | SecurityException ex) {
            avvisi.add("Impossibile leggere la configurazione da " + percorso
                    + ". Uso i valori predefiniti.");
            return base;
        }

        LocalTime minimo = base.getOrarioMinimo();
        LocalTime massimo = base.getOrarioMassimo();

        try {
            minimo = LocalTime.parse(proprieta.getProperty("orario.minimo", "").trim());
        } catch (DateTimeParseException ex) {
            avvisi.add("orario.minimo assente o non valido. Uso " + minimo + ".");
        }

        try {
            massimo = LocalTime.parse(proprieta.getProperty("orario.massimo", "").trim());
        } catch (DateTimeParseException ex) {
            avvisi.add("orario.massimo assente o non valido. Uso " + massimo + ".");
        }

        if (!massimo.isAfter(minimo)) {
            minimo = base.getOrarioMinimo();
            massimo = base.getOrarioMassimo();
            avvisi.add("La fine della fascia deve seguire l'inizio. Uso "
                    + minimo + "–" + massimo + ".");
        }

        Set<String> domini = new HashSet<>();
        String elenco = proprieta.getProperty("domini.ammessi", "");
        String etichetta = "[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?";
        String formatoDominio = etichetta + "(?:\\." + etichetta + ")*";

        for (String voce : elenco.split(",", -1)) {
            String dominio = voce.trim().toLowerCase(Locale.ROOT);
            if (dominio.startsWith("@")) {
                dominio = dominio.substring(1);
            }

            if (dominio.length() > 253 || !dominio.matches(formatoDominio)) {
                domini = base.getDominiAmmessi();
                avvisi.add("domini.ammessi assente o non valido. Uso i domini predefiniti.");
                break;
            }
            domini.add(dominio);
        }

        return new Configurazione(minimo, massimo, domini);
    }

    /**
     * @brief Restituisce gli avvisi generati durante l'ultima operazione `leggi()`.
     *
     * @return Una `List<String>` di messaggi di avviso (vuota se tutti i parametri erano validi).
     */
    public List<String> getAvvisi() {
        return Collections.unmodifiableList(new ArrayList<>(avvisi));
    }
}