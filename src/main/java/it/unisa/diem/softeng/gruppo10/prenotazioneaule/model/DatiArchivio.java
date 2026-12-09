/**
 * @file DatiArchivio.java
 * @brief Contenitore di trasferimento e snapshot dello stato completo dell'archivio.
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * @class DatiArchivio
 * @brief Raggruppa gli elenchi di aule, docenti e prenotazioni per la persistenza e il rollback (`FI26.3`, `FI26.4`).
 *
 * Implementa `Serializable` per la persistenza binaria standard dell'archivio (`ED4`) e fornisce il metodo
 * `copiaProfonda()` per isolare gli snapshot in memoria prima di ogni mutazione.
 */
public class DatiArchivio implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Aula> aule;
    private List<Docente> docenti;
    private List<Prenotazione> prenotazioni;

    /**
     * @brief Costruisce un contenitore `DatiArchivio` con le collezioni fornite.
     *
     * @param[in] aule Lista delle aule.
     * @param[in] docenti Lista dei docenti.
     * @param[in] prenotazioni Lista delle prenotazioni.
     *
     * @pre `aule != null && docenti != null && prenotazioni != null`
     * @post Le tre collezioni sono memorizzate internamente come copie `ArrayList`, cosi da garantire isolamento e serializzabilita a runtime.
     */
    public DatiArchivio(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
        Objects.requireNonNull(aule, "La lista delle aule non puo essere nulla.");
        Objects.requireNonNull(docenti, "La lista dei docenti non puo essere nulla.");
        Objects.requireNonNull(prenotazioni, "La lista delle prenotazioni non puo essere nulla.");

        this.aule = new ArrayList<>(aule);
        this.docenti = new ArrayList<>(docenti);
        this.prenotazioni = new ArrayList<>(prenotazioni);
    }

    /**
     * @brief Restituisce la lista delle aule contenuta nello snapshot.
     *
     * @return Una `List<Aula>`.
     */
    public List<Aula> getAule() {
        return new ArrayList<>(aule);
    }

    /**
     * @brief Restituisce la lista dei docenti contenuta nello snapshot.
     *
     * @return Una `List<Docente>`.
     */
    public List<Docente> getDocenti() {
        return new ArrayList<>(docenti);
    }

    /**
     * @brief Restituisce la lista delle prenotazioni contenuta nello snapshot.
     *
     * @return Una `List<Prenotazione>`.
     */
    public List<Prenotazione> getPrenotazioni() {
        return new ArrayList<>(prenotazioni);
    }

    /**
     * @brief Produce una copia profonda e indipendente di aule, docenti e prenotazioni (`FI26.4`).
     *
     * Duplica aule e docenti preservandone gli identificatori e ricollega le nuove istanze di `Prenotazione`
     * alle copie corrispondenti, cosi che un eventuale rollback ripristini fedelmente l'intero grafo di oggetti.
     *
     * @return Nuovo `DatiArchivio` completamente disaccoppiato dalle istanze correnti in memoria.
     */
    public DatiArchivio copiaProfonda() {
        List<Aula> nuoveAule = new ArrayList<>(aule.size());
        Map<String, Aula> mappaAule = new HashMap<>();
        for (Aula a : aule) {
            Aula copia = clonaAula(a);
            nuoveAule.add(copia);
            mappaAule.put(chiaveAula(a), copia);
        }

        List<Docente> nuoviDocenti = new ArrayList<>(docenti.size());
        Map<UUID, Docente> mappaDocenti = new HashMap<>();
        for (Docente d : docenti) {
            Docente copia = clonaDocente(d);
            nuoviDocenti.add(copia);
            mappaDocenti.put(d.getId(), copia);
        }

        List<Prenotazione> nuovePrenotazioni = new ArrayList<>(prenotazioni.size());
        for (Prenotazione p : prenotazioni) {
            Aula aulaCopia = mappaAule.get(chiaveAula(p.getAula()));
            if (aulaCopia == null) {
                aulaCopia = clonaAula(p.getAula());
            }

            Docente docenteCopia = mappaDocenti.get(p.getDocente().getId());
            if (docenteCopia == null) {
                docenteCopia = clonaDocente(p.getDocente());
            }

            Prenotazione copia = new Prenotazione(
                    p.getId(),
                    aulaCopia,
                    docenteCopia,
                    p.getTipo(),
                    p.getDenominazione(),
                    p.getPartecipanti(),
                    p.getData(),
                    p.getOraInizio(),
                    p.getOraFine()
            );
            if (p.isOccorrenza()) {
                copia.setSerie(p.getIdSerie(), p.getDataTermineSerie());
            }
            nuovePrenotazioni.add(copia);
        }

        return new DatiArchivio(nuoveAule, nuoviDocenti, nuovePrenotazioni);
    }

    private String chiaveAula(Aula aula) {
        return aula.getCodice().toLowerCase(Locale.ROOT);
    }

    private Aula clonaAula(Aula originale) {
        return new Aula(
                originale.getCodice(),
                originale.getNome(),
                originale.getEdificio(),
                originale.getPiano(),
                originale.getCapienza()
        );
    }

    private Docente clonaDocente(Docente originale) {
        return new Docente(
                originale.getId(),
                originale.getEmail(),
                originale.getNome(),
                originale.getCognome()
        );
    }
}