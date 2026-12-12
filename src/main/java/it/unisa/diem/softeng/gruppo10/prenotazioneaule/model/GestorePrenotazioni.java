/**
 * @file GestorePrenotazioni.java
 * @brief Gestore di dominio per prenotazioni singole, ricorrenti,
 * conflitti e disponibilità.
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/**
 * @class GestorePrenotazioni
 * @brief Gestisce la validazione delle prenotazioni, le serie settimanali,
 * le sovrapposizioni e la disponibilità delle aule.
 */
public class GestorePrenotazioni {

    private List<Prenotazione> prenotazioni;
    private final Configurazione configurazione;
    private final Clock orologio;

    /**
     * @brief Costruisce un gestore vuoto con la configurazione e l'orologio indicati.
     */
    public GestorePrenotazioni(Configurazione configurazione, Clock orologio) {
        this.configurazione = Objects.requireNonNull(configurazione);
        this.orologio = Objects.requireNonNull(orologio);
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Inserisce una prenotazione singola valida e libera da conflitti.
     */
    void inserisci(Prenotazione p)
            throws DatiNonValidiException, SovrapposizioneException {
        valida(p);

        List<Conflitto> conflitti = verificaConflitti(p, null);
        if (!conflitti.isEmpty()) {
            throw new SovrapposizioneException(conflitti);
        }

        if (prenotazioni.stream().anyMatch(x -> x.getId().equals(p.getId()))) {
            throw new DatiNonValidiException("", "Identificativo già presente.");
        }

        prenotazioni.add(p);
    }

    /**
     * @brief Registra tutte le occorrenze solo dopo aver verificato
     * i dati e i conflitti dell'intera richiesta.
     */
    void inserisciTutte(List<Prenotazione> occorrenze)
            throws DatiNonValidiException, SovrapposizioneException {
        if (occorrenze == null || occorrenze.size() < 2) {
            throw new DatiNonValidiException(
                    "occorrenze", "Servono almeno due occorrenze.");
        }

        Set<UUID> idUsati = new HashSet<>();
        for (Prenotazione p : prenotazioni) {
            idUsati.add(p.getId());
        }

        for (Prenotazione p : occorrenze) {
            if (p == null) {
                throw new DatiNonValidiException("occorrenze", "La serie contiene un’occorrenza mancante.");
            }
            valida(p);
            if (!idUsati.add(p.getId())) {
                throw new DatiNonValidiException(
                        "", "Identificativo duplicato.");
            }
        }

        List<Conflitto> conflitti = conflittiSerie(occorrenze);
        if (!conflitti.isEmpty()) {
            throw new SovrapposizioneException(conflitti);
        }

        prenotazioni.addAll(occorrenze);
    }

    /**
     * @brief Modifica una prenotazione futura conservandone identità e serie.
     */
    void sostituisci(Prenotazione originale, Prenotazione nuova)
            throws ElementoNonTrovatoException, DatiNonValidiException,
                   SovrapposizioneException {
        for (int i = 0; i < prenotazioni.size(); i++) {
            Prenotazione salvata = prenotazioni.get(i);

            if (originale == null || !salvata.getId().equals(originale.getId())) {
                continue;
            }

            if (salvata.isIniziata(adesso())) {
                throw new DatiNonValidiException(
                        "oraInizio", "Prenotazione già iniziata.");
            }

            valida(nuova);

            if (!salvata.getId().equals(nuova.getId())
                    || !Objects.equals(salvata.getIdSerie(), nuova.getIdSerie())) {
                throw new DatiNonValidiException(
                        "", "La modifica deve conservare identità e serie.");
            }

            if (!Objects.equals(salvata.getDataTermineSerie(), nuova.getDataTermineSerie())) {
                throw new DatiNonValidiException(
                        "dataTermine", "La modifica deve conservare il termine della serie.");
            }

            List<Conflitto> conflitti = verificaConflitti(nuova, salvata);
            if (!conflitti.isEmpty()) {
                throw new SovrapposizioneException(conflitti);
            }

            prenotazioni.set(i, nuova);
            return;
        }

        throw new ElementoNonTrovatoException("Prenotazione da modificare assente.");
    }

    /**
     * @brief Rimuove la prenotazione identificata dal suo UUID.
     */
    void rimuovi(Prenotazione p) throws ElementoNonTrovatoException {
        if (p == null || !prenotazioni.removeIf(x -> x.getId().equals(p.getId()))) {
            throw new ElementoNonTrovatoException(
                    "Prenotazione da rimuovere assente.");
        }
    }

    /**
     * @brief Rimuove l'occorrenza futura scelta e le successive della stessa serie.
     */
    int rimuoviOccorrenzaESuccessive(Prenotazione occorrenza)
            throws ElementoNonTrovatoException, DatiNonValidiException {
        Prenotazione scelta = null;
        for (Prenotazione p : prenotazioni) {
            if (occorrenza != null && p.getId().equals(occorrenza.getId())) {
                scelta = p;
                break;
            }
        }

        if (scelta == null) {
            throw new ElementoNonTrovatoException("Occorrenza assente.");
        }
        if (!scelta.isOccorrenza() || scelta.isIniziata(adesso())) {
            throw new DatiNonValidiException(
                    "occorrenze", "Selezionare un'occorrenza futura.");
        }

        String serie = scelta.getIdSerie();
        LocalDateTime da = scelta.getInizio();
        int prima = prenotazioni.size();

        prenotazioni.removeIf(p -> serie.equals(p.getIdSerie())
                && !p.getInizio().isBefore(da));

        return prima - prenotazioni.size();
    }

    /**
     * @brief Rimuove le prenotazioni concluse dell'aula indicata.
     */
    void rimuoviConcluse(Aula aula) {
        LocalDateTime ora = adesso();
        prenotazioni.removeIf(p -> p.getAula().compareTo(aula) == 0
                && p.isConclusa(ora));
    }

    /**
     * @brief Rimuove le prenotazioni concluse del docente indicato.
     */
    void rimuoviConcluse(Docente docente) {
        LocalDateTime ora = adesso();
        prenotazioni.removeIf(p -> p.getDocente().getId().equals(docente.getId())
                && p.isConclusa(ora));
    }

    /**
     * @brief Verifica dati obbligatori, capienza, fascia oraria e termine serie.
     */
    void valida(Prenotazione p) throws DatiNonValidiException {
        if (p == null) {
            throw new DatiNonValidiException("", "La prenotazione è obbligatoria.");
        }
        if (p.getAula() == null) {
            throw new DatiNonValidiException("aula", "Selezionare un’aula.");
        }
        if (p.getDocente() == null) {
            throw new DatiNonValidiException("docente", "Selezionare un docente.");
        }
        if (p.getTipo() == null) {
            throw new DatiNonValidiException("tipo", "Selezionare il tipo di attività.");
        }

        if (p.getDenominazione() == null || p.getDenominazione().trim().isEmpty()) {
            throw new DatiNonValidiException(
                    "denominazione", "Indicare il nome dell'attività.");
        }

        if (p.getPartecipanti() < 1
                || p.getPartecipanti() > p.getAula().getCapienza()) {
            throw new DatiNonValidiException(
                    "partecipanti", "Numero di partecipanti fuori dai limiti.");
        }

        validaDataEOre(p.getData(), p.getOraInizio(), p.getOraFine());

        if (p.isOccorrenza() && (p.getDataTermineSerie() == null
                || p.getData().isAfter(p.getDataTermineSerie()))) {
            throw new DatiNonValidiException(
                    "dataTermine", "Data oltre il termine della serie.");
        }
    }

    /**
    * @brief Individua i conflitti di aula e docente
    *        per la prenotazione candidata.
    *
    * @param[in] p Prenotazione candidata da verificare.
    * @param[in] esclusa Prenotazione originale da escludere
    *            durante una modifica, oppure null
    *            durante un inserimento.
    *
    * @return Elenco dei conflitti rilevati, vuoto
    *         se non sono presenti sovrapposizioni.
    */
    public List<Conflitto> verificaConflitti(Prenotazione p, Prenotazione esclusa) {
        List<Prenotazione> coinvolte = new ArrayList<>();
        boolean aulaOccupata = false;
        boolean docenteImpegnato = false;

        for (Prenotazione esistente : prenotazioni) {
            if (esclusa != null && esclusa.getId().equals(esistente.getId())) {
                continue;
            }

            if (p.siSovrapponeA(esistente)) {
                boolean stessaAula = p.getAula().compareTo(esistente.getAula()) == 0;
                boolean stessoDocente = p.getDocente().getId()
                        .equals(esistente.getDocente().getId());

                if (stessaAula || stessoDocente) {
                    coinvolte.add(esistente);
                    aulaOccupata |= stessaAula;
                    docenteImpegnato |= stessoDocente;
                }
            }
        }

        if (coinvolte.isEmpty()) {
            return Collections.emptyList();
        }

        CausaConflitto causa;
        if (aulaOccupata && docenteImpegnato) {
            causa = CausaConflitto.ENTRAMBI;
        } else if (aulaOccupata) {
            causa = CausaConflitto.AULA_OCCUPATA;
        } else {
            causa = CausaConflitto.DOCENTE_IMPEGNATO;
        }

        return Collections.singletonList(new Conflitto(causa, p.getData(), coinvolte));
    }

    /**
     * @brief Genera le occorrenze ogni sette giorni fino al termine incluso.
     */
    public List<Prenotazione> generaOccorrenze(Prenotazione prima, LocalDate dataTermine)
            throws DatiNonValidiException {
        valida(prima);

        if (dataTermine == null
                || dataTermine.toEpochDay() - prima.getData().toEpochDay() < 7) {
            throw new DatiNonValidiException("dataTermine",
                    "Servono almeno sette giorni dalla prima occorrenza.");
        }

        String idSerie = UUID.randomUUID().toString();
        List<Prenotazione> serie = new ArrayList<>();
        LocalDate data = prima.getData();

        while (true) {
            Prenotazione p = new Prenotazione(
                    prima.getAula(), prima.getDocente(), prima.getTipo(),
                    prima.getDenominazione(), prima.getPartecipanti(), data,
                    prima.getOraInizio(), prima.getOraFine());

            p.setSerie(idSerie, dataTermine);
            serie.add(p);

            if (dataTermine.toEpochDay() - data.toEpochDay() < 7) {
                return serie;
            }
            data = data.plusWeeks(1);
        }
    }

    /**
     * @brief Conta le occorrenze coinvolte nella cancellazione dalla selezione in avanti.
     */
    public int contaOccorrenzeDaRimuovere(Prenotazione occorrenza) {
        for (Prenotazione scelta : prenotazioni) {
            if (occorrenza != null && scelta.getId().equals(occorrenza.getId())
                    && scelta.isOccorrenza() && !scelta.isIniziata(adesso())) {
                int totale = 0;

                for (Prenotazione p : prenotazioni) {
                    if (scelta.getIdSerie().equals(p.getIdSerie())
                            && !p.getInizio().isBefore(scelta.getInizio())) {
                        totale++;
                    }
                }
                return totale;
            }
        }
        return 0;
    }

    /**
     * @brief Conta le prenotazioni in corso o future dell'aula.
     */
    public int contaNonConcluse(Aula aula) {
        LocalDateTime ora = adesso();
        int totale = 0;

        for (Prenotazione p : prenotazioni) {
            if (p.getAula().compareTo(aula) == 0 && !p.isConclusa(ora)) {
                totale++;
            }
        }
        return totale;
    }

    /**
     * @brief Conta le prenotazioni in corso o future del docente.
     */
    public int contaNonConcluse(Docente docente) {
        LocalDateTime ora = adesso();
        int totale = 0;

        for (Prenotazione p : prenotazioni) {
            if (p.getDocente().getId().equals(docente.getId()) && !p.isConclusa(ora)) {
                totale++;
            }
        }
        return totale;
    }

    /**
     * @brief Restituisce il massimo numero di partecipanti tra le prenotazioni
     * non concluse dell'aula, oppure zero quando l'elenco è vuoto.
     */
    public int maxPartecipantiNonConcluse(Aula aula) {
        LocalDateTime ora = adesso();
        int massimo = 0;

        for (Prenotazione p : prenotazioni) {
            if (p.getAula().compareTo(aula) == 0 && !p.isConclusa(ora)) {
                massimo = Math.max(massimo, p.getPartecipanti());
            }
        }
        return massimo;
    }

    /**
     * @brief Restituisce tutte le prenotazioni ordinate per data, ora e codice aula.
     */
    public List<Prenotazione> getElenco() {
        return filtra(null, null);
    }

    /**
     * @brief Restituisce le prenotazioni che soddisfano entrambi i filtri indicati.
     * Un parametro null lascia libero il criterio corrispondente.
     */
    public List<Prenotazione> filtra(Aula aula, Docente docente) {
        List<Prenotazione> risultati = new ArrayList<>();

        for (Prenotazione p : prenotazioni) {
            if ((aula == null || p.getAula().compareTo(aula) == 0)
                    && (docente == null || p.getDocente().getId().equals(docente.getId()))) {
                risultati.add(p);
            }
        }

        Collections.sort(risultati);
        return risultati;
    }

    /**
     * @brief Cerca le aule libere nella fascia richiesta, applicando
     * l'eventuale soglia di capienza e ordinando i risultati per codice.
     */
    public List<Aula> auleDisponibili(List<Aula> aule, LocalDate data,
            LocalTime inizio, LocalTime fine, Integer capienzaMinima)
            throws DatiNonValidiException {
        validaDataEOre(data, inizio, fine);

        if (capienzaMinima != null && capienzaMinima < 1) {
            throw new DatiNonValidiException(
                    "capienzaMinima", "La capienza minima deve essere positiva.");
        }

        Set<String> occupate = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Prenotazione p : prenotazioni) {
            if (data.equals(p.getData()) && inizio.isBefore(p.getOraFine())
                    && p.getOraInizio().isBefore(fine)) {
                occupate.add(p.getAula().getCodice());
            }
        }

        List<Aula> libere = new ArrayList<>();
        for (Aula aula : aule) {
            if ((capienzaMinima == null || aula.getCapienza() >= capienzaMinima)
                    && !occupate.contains(aula.getCodice())) {
                libere.add(aula);
            }
        }

        Collections.sort(libere);
        return libere;
    }

    /**
     * @brief Controlla i campi temporali comuni al form e alla ricerca disponibilità.
     */
    private void validaDataEOre(LocalDate data, LocalTime inizio, LocalTime fine)
            throws DatiNonValidiException {
        LocalDateTime ora = adesso();
        if (data == null || data.isBefore(ora.toLocalDate())) {
            throw new DatiNonValidiException("data", "Indicare la data odierna o una data futura.");
        }
        if (inizio == null || inizio.getSecond() != 0 || inizio.getNano() != 0) {
            throw new DatiNonValidiException("oraInizio", "Indicare l’ora di inizio in ore e minuti.");
        }
        if (inizio.isBefore(configurazione.getOrarioMinimo())
                || !inizio.isBefore(configurazione.getOrarioMassimo())) {
            throw new DatiNonValidiException("oraInizio", "L’inizio è fuori dalla fascia prenotabile.");
        }
        if (data.atTime(inizio).isBefore(ora)) {
            throw new DatiNonValidiException("oraInizio", "L’ora di inizio è già trascorsa.");
        }
        if (fine == null || fine.getSecond() != 0 || fine.getNano() != 0) {
            throw new DatiNonValidiException("oraFine", "Indicare l’ora di fine in ore e minuti.");
        }
        if (!fine.isAfter(inizio)) {
            throw new DatiNonValidiException("oraFine", "La fine deve essere successiva all’inizio.");
        }
        if (!configurazione.isFasciaAmmessa(inizio, fine)) {
            throw new DatiNonValidiException("oraFine", "La fine supera il limite della fascia prenotabile.");
        }
    }

    /**
     * @brief Restituisce l'istante corrente secondo l'orologio del gestore.
     */
    public LocalDateTime adesso() {
        return LocalDateTime.now(orologio);
    }

    /**
     * @brief Raccoglie i conflitti della serie prima di registrare le occorrenze.
     */
    public List<Conflitto> conflittiSerie(List<Prenotazione> occorrenze) {
        GestorePrenotazioni simulazione =
                new GestorePrenotazioni(configurazione, orologio);
        simulazione.ripristina(prenotazioni);

        List<Conflitto> conflitti = new ArrayList<>();

        for (Prenotazione p : occorrenze) {
            conflitti.addAll(simulazione.verificaConflitti(p, null));
            simulazione.prenotazioni.add(p);
        }

        return conflitti;
    }

    /**
     * @brief Ripristina la lista delle prenotazioni dopo caricamento o rollback.
     */
    void ripristina(List<Prenotazione> prenotazioni) {
        this.prenotazioni = new ArrayList<>(prenotazioni);
    }
}