/**
 * @file DatiArchivio.java
 * @brief Contenitore di trasferimento e snapshot dello stato completo dell'archivio.
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.io.Serializable;
import java.util.List;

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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la lista delle aule contenuta nello snapshot.
     *
     * @return Una `List<Aula>`.
     */
    public List<Aula> getAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la lista dei docenti contenuta nello snapshot.
     *
     * @return Una `List<Docente>`.
     */
    public List<Docente> getDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la lista delle prenotazioni contenuta nello snapshot.
     *
     * @return Una `List<Prenotazione>`.
     */
    public List<Prenotazione> getPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }
}
