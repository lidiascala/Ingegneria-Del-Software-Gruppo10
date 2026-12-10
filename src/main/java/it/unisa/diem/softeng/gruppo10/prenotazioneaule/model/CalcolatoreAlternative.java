/**
 * @file CalcolatoreAlternative.java
 * @brief Servizio dedicato al calcolo delle alternative valide in caso di conflitto (`FI19`).
 * @author Emanuele Picariello
 * @author Andrea Sabatino Ripa
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * @class CalcolatoreAlternative
 * @brief Calcola al massimo un'aula alternativa (`FI19.1`) e una fascia oraria alternativa (`FI19.2`)
 *        rispettando tutti i vincoli di dominio (`FI20`-`FI24`).
 */
public class CalcolatoreAlternative {

    private GestoreAule aule;
    private GestorePrenotazioni prenotazioni;
    private Configurazione configurazione;

    /**
     * @brief Costruisce il calcolatore delle alternative collegato ai gestori e alla configurazione.
     *
     * @param[in] aule Gestore delle aule registrate.
     * @param[in] prenotazioni Gestore delle prenotazioni correnti.
     * @param[in] configurazione Parametri della fascia prenotabile (`ED5.1`).
     * @pre `aule != null && prenotazioni != null && configurazione != null`
     */
    public CalcolatoreAlternative(GestoreAule aule, GestorePrenotazioni prenotazioni, Configurazione configurazione) {
        this.aule = Objects.requireNonNull(aule, "Il gestore aule non puo essere nullo.");
        this.prenotazioni = Objects.requireNonNull(prenotazioni, "Il gestore prenotazioni non puo essere nullo.");
        this.configurazione = Objects.requireNonNull(configurazione, "La configurazione non puo essere nulla.");
    }

    /**
     * @brief Calcola le alternative disponibili per la richiesta e il conflitto specificati (`FI19`).
     *
     * Propone un'aula alternativa solo quando il conflitto riguarda esclusivamente l'aula (`AULA_OCCUPATA`),
     * e una fascia oraria alternativa nella stessa aula e data con la stessa durata della richiesta.
     *
     * @param[in] richiesta Prenotazione richiesta che ha generato il conflitto.
     * @param[in] conflittoData Dettaglio del conflitto rilevato per quella data.
     * @param[in] esclusa Eventuale prenotazione originale da escludere in modifica (`null` in inserimento).
     * @return Lista contenente da `0` a `2` proposte di `Prenotazione` valide.
     * @pre `richiesta != null && conflittoData != null`
     */
    public List<Prenotazione> calcola(Prenotazione richiesta, Conflitto conflittoData, Prenotazione esclusa) {
        Objects.requireNonNull(richiesta, "La prenotazione richiesta non puo essere nulla.");
        Objects.requireNonNull(conflittoData, "Il conflitto rilevato non puo essere nullo.");

        List<Prenotazione> alternative = new ArrayList<>();

        if (conflittoData.getCausa() == CausaConflitto.AULA_OCCUPATA) {
            Prenotazione altAula = aulaAlternativa(richiesta, esclusa);
            if (altAula != null) {
                alternative.add(altAula);
            }
        }

        Prenotazione altFascia = fasciaAlternativa(richiesta, esclusa);
        if (altFascia != null) {
            alternative.add(altFascia);
        }

        return alternative;
    }

    private Prenotazione aulaAlternativa(Prenotazione richiesta, Prenotazione esclusa) {
        if (!configurazione.isFasciaAmmessa(richiesta.getOraInizio(), richiesta.getOraFine())) {
            return null;
        }
        if (richiesta.getInizio().isBefore(prenotazioni.adesso())) {
            return null;
        }

        List<Aula> candidate = new ArrayList<>();
        String codiceRichiesto = richiesta.getAula().getCodice();
        int partecipanti = richiesta.getPartecipanti();

        for (Aula aula : aule.getElenco()) {
            if (!aula.getCodice().equalsIgnoreCase(codiceRichiesto)
                    && aula.getCapienza() >= partecipanti) {
                candidate.add(aula);
            }
        }

        // FI19.1: capienza minore; a parita di capienza, codice minore in ordine alfabetico
        candidate.sort(Comparator.comparingInt(Aula::getCapienza)
                .thenComparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER));

        for (Aula candidata : candidate) {
            Prenotazione proposta = richiesta.conAula(candidata);
            if (prenotazioni.verificaConflitti(proposta, esclusa).isEmpty()) {
                return proposta;
            }
        }
        return null;
    }

    private Prenotazione fasciaAlternativa(Prenotazione richiesta, Prenotazione esclusa) {
        if (richiesta.getPartecipanti() > richiesta.getAula().getCapienza()) {
            return null;
        }

        long durataLong = Duration.between(richiesta.getOraInizio(), richiesta.getOraFine()).toMinutes();
        if (durataLong <= 0) {
            return null;
        }
        int durataMinuti = (int) durataLong;

        LocalTime oraMin = configurazione.getOrarioMinimo();
        LocalTime oraMax = configurazione.getOrarioMassimo();
        int minFascia = toMinuti(oraMin);
        int maxFascia = toMinuti(oraMax);
        int ultimoInizio = maxFascia - durataMinuti;

        if (ultimoInizio < minFascia) {
            return null;
        }

        LocalDate data = richiesta.getData();
        LocalDateTime adesso = prenotazioni.adesso();
        if (data.isBefore(adesso.toLocalDate())) {
            return null;
        }

        // FI22.3: sulla data odierna l'inizio non puo precedere il momento corrente
        int limiteMinimo = minFascia;
        if (data.equals(adesso.toLocalDate())) {
            int minutiAdesso = calcolaMinimoOrarioOdierno(adesso);
            if (minutiAdesso < 0) {
                return null;
            }
            if (minutiAdesso > limiteMinimo) {
                limiteMinimo = minutiAdesso;
            }
        }

        if (limiteMinimo > ultimoInizio) {
            return null;
        }

        int inizioRichiesto = toMinuti(richiesta.getOraInizio());

        // 1) Primo orario libero a partire dall'ora di inizio richiesta fino a fine fascia prenotabile
        int partenzaPrimaRicerca = Math.max(inizioRichiesto, limiteMinimo);
        Prenotazione trovata = cercaPrimaFasciaLibera(
                richiesta, esclusa, partenzaPrimaRicerca, ultimoInizio, durataMinuti
        );
        if (trovata != null) {
            return trovata;
        }

        // 2) Fallback: primo orario libero dall'inizio della fascia prenotabile (rispettando FI22.3)
        int fineSecondaRicerca = Math.min(inizioRichiesto - 1, ultimoInizio);
        if (limiteMinimo <= fineSecondaRicerca) {
            return cercaPrimaFasciaLibera(
                    richiesta, esclusa, limiteMinimo, fineSecondaRicerca, durataMinuti
            );
        }

        return null;
    }

    private Prenotazione cercaPrimaFasciaLibera(Prenotazione richiesta, Prenotazione esclusa,
                                                int daMinuti, int aMinuti, int durataMinuti) {
        for (int m = daMinuti; m <= aMinuti; m++) {
            LocalTime inizio = LocalTime.of(m / 60, m % 60);
            int fineMinuti = m + durataMinuti;
            LocalTime fine = LocalTime.of(fineMinuti / 60, fineMinuti % 60);
            Prenotazione proposta = richiesta.conNuoviOrari(richiesta.getData(), inizio, fine);
            if (prenotazioni.verificaConflitti(proposta, esclusa).isEmpty()) {
                return proposta;
            }
        }
        return null;
    }

    private int calcolaMinimoOrarioOdierno(LocalDateTime adesso) {
        LocalTime oraTroncata = adesso.toLocalTime().truncatedTo(ChronoUnit.MINUTES);
        int minuti = toMinuti(oraTroncata);
        if (adesso.getSecond() > 0 || adesso.getNano() > 0) {
            minuti++;
            if (minuti >= 24 * 60) {
                return -1;
            }
        }
        return minuti;
    }

    private int toMinuti(LocalTime ora) {
        return ora.getHour() * 60 + ora.getMinute();
    }
}