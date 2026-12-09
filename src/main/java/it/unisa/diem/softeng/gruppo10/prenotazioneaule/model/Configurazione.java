/**
 * @file Configurazione.java
 * @brief Parametri di configurazione esterni del sistema (`ED5`, `FI27`).
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.LocalTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * @class Configurazione
 * @brief Mantiene i parametri operativi configurabili senza cablare costanti nel codice (`NF5.2`).
 *
 * Comprende la fascia oraria prenotabile (`ED5.1`) e i domini e-mail ammessi (`ED5.2`).
 *
 * @invariant `orarioMinimo != null && orarioMassimo != null && orarioMassimo.isAfter(orarioMinimo)`
 * @invariant `dominiAmmessi != null && !dominiAmmessi.isEmpty()`
 */
public class Configurazione {

    private LocalTime orarioMinimo;
    private LocalTime orarioMassimo;
    private Set<String> dominiAmmessi;

    /**
     * @brief Costruisce una `Configurazione` con i parametri specificati.
     *
     * @param[in] orarioMinimo Ora minima di inizio consentita per una prenotazione (`ED5.1`).
     * @param[in] orarioMassimo Ora massima di fine consentita per una prenotazione (`ED5.1`).
     * @param[in] dominiAmmessi Insieme dei domini e-mail istituzionali ammessi (`ED5.2`).
     *
     * @pre `orarioMassimo.isAfter(orarioMinimo)` e `dominiAmmessi` non vuoto.
     * @post L'oggetto contiene i parametri impostati e protegge l'insieme dei domini da modifiche esterne.
     * @throws IllegalArgumentException se la fascia oraria non e valida o l'insieme dei domini e vuoto.
     */
    public Configurazione(LocalTime orarioMinimo, LocalTime orarioMassimo, Set<String> dominiAmmessi) {
        if (orarioMinimo == null || orarioMassimo == null || !orarioMassimo.isAfter(orarioMinimo)) {
            throw new IllegalArgumentException("Fascia oraria non valida");
        }
        if (dominiAmmessi == null || dominiAmmessi.isEmpty()) {
            throw new IllegalArgumentException("Nessun dominio ammesso");
        }
        this.orarioMinimo = orarioMinimo;
        this.orarioMassimo = orarioMassimo;
        this.dominiAmmessi = new HashSet<>(dominiAmmessi);
    
    }

    /**
     * @brief Restituisce la configurazione predefinita prevista dal SRS (`08:00-20:00`, dominio `unisa.it`).
     *
     * @return Istanza di `Configurazione` con i valori di default (`ED5.1`, `ED5.2`).
     */
    public static Configurazione predefinita() {
        LocalTime minimo = LocalTime.of(8, 0);
        LocalTime massimo = LocalTime.of(20, 0);
        Set<String> domini = Collections.singleton("unisa.it");
        return new Configurazione(minimo, massimo, domini);
    }

    /**
     * @brief Restituisce l'orario minimo di inizio della fascia prenotabile.
     *
     * @return L'orario minimo (`LocalTime`).
     */
    public LocalTime getOrarioMinimo() {
        return orarioMinimo;
    }

    /**
     * @brief Restituisce l'orario massimo di fine della fascia prenotabile.
     *
     * @return L'orario massimo (`LocalTime`).
     */
    public LocalTime getOrarioMassimo() {
        return orarioMassimo;
    }

    /**
     * @brief Verifica che la fascia `[inizio, fine]` rispetti la fascia prenotabile (`FI23`).
     *
     * @param[in] inizio Ora di inizio da verificare.
     * @param[in] fine Ora di fine da verificare.
     * @return `true` se `inizio >= orarioMinimo`, `fine <= orarioMassimo` e `fine.isAfter(inizio)`.
     */
    public boolean isFasciaAmmessa(LocalTime inizio, LocalTime fine) {
        return !inizio.isBefore(orarioMinimo)&&!fine.isAfter(orarioMassimo)&&fine.isAfter(inizio);
    }

     /**
     * @brief Verifica se il dominio di un indirizzo e-mail rientra tra quelli ammessi (`ED2.1`, `ED5.2`).
     *
     * Il controllo sul dominio e case-insensitive. Il metodo non verifica il formato
     * dell'indirizzo (una sola `@`, nessuno spazio): questo controllo spetta a
     * `GestoreDocenti`, che lo esegue prima e segnala separatamente i due errori (`FI6`).
     *
     * @param[in] email Indirizzo e-mail da controllare.
     * @return `true` se l'e-mail appartiene a uno dei domini configurati.
     */
    public boolean isDominioAmmesso(String email) {
        // Verifica che l'indirizzo e-mail non sia nullo o vuoto.
         if (email == null) {
            return false;
        }
        String emailMinuscola = email.trim().toLowerCase();
        // Individua la posizione dell'ultima chiocciola presente nell'indirizzo.
        int posizioneChiocciola = emailMinuscola.lastIndexOf('@');
        // Se non è presente una chiocciola, l'indirizzo non è valido.
        if (posizioneChiocciola == -1) {
            return false;
        }
        // Estrae il dominio: la parte dopo la chiocciola (ED2.1).
        String dominio = emailMinuscola.substring(posizioneChiocciola+1);
        for(String dominioAmmesso : dominiAmmessi){
            String ammesso = dominioAmmesso.toLowerCase();
            // Normalizza il dominio configurato: minuscolo e senza l'eventuale "@" iniziale,
            // cosi il confronto funziona sia con "unisa.it" sia con "@unisa.it" (ED2.1, ED5.2).
            if (ammesso.startsWith("@")) {
                ammesso = ammesso.substring(1);
            }
            if (dominio.equals(ammesso)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Restituisce l'insieme non modificabile dei domini e-mail ammessi.
     *
     * @return Un `Set<String>` non modificabile contenente i domini configurati.
     */
    public Set<String> getDominiAmmessi() {
        return Collections.unmodifiableSet(dominiAmmessi);
    }
}
    