/**
 * @file Configurazione.java
 * @brief Parametri di configurazione esterni del sistema (`ED5`, `FI27`).
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.LocalTime;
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
     */
    public Configurazione(LocalTime orarioMinimo, LocalTime orarioMassimo, Set<String> dominiAmmessi) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la configurazione predefinita prevista dal SRS (`08:00-20:00`, dominio `@unisa.it`).
     *
     * @return Istanza di `Configurazione` con i valori di default (`ED5.1`, `ED5.2`).
     */
    public static Configurazione predefinita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario minimo di inizio della fascia prenotabile.
     *
     * @return L'orario minimo (`LocalTime`).
     */
    public LocalTime getOrarioMinimo() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario massimo di fine della fascia prenotabile.
     *
     * @return L'orario massimo (`LocalTime`).
     */
    public LocalTime getOrarioMassimo() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica che la fascia `[inizio, fine]` rispetti la fascia prenotabile (`FI23`).
     *
     * @param[in] inizio Ora di inizio da verificare.
     * @param[in] fine Ora di fine da verificare.
     * @return `true` se `inizio >= orarioMinimo`, `fine <= orarioMassimo` e `fine.isAfter(inizio)`.
     */
    public boolean isFasciaAmmessa(LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se il dominio di un indirizzo e-mail rientra tra quelli ammessi (`ED2.1`, `ED5.2`).
     *
     * Il controllo sul dominio e case-insensitive.
     *
     * @param[in] email Indirizzo e-mail da controllare.
     * @return `true` se l'e-mail appartiene a uno dei domini configurati.
     */
    public boolean isDominioAmmesso(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'insieme non modificabile dei domini e-mail ammessi.
     *
     * @return Un `Set<String>` non modificabile contenente i domini configurati.
     */
    public Set<String> getDominiAmmessi() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
