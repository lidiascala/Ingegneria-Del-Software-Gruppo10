/**
 * @file Prenotazione.java
 * @brief Entita di dominio che rappresenta una prenotazione (singola o occorrenza di serie).
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;


import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

/**
 * @class Prenotazione
 * @brief Rappresenta la prenotazione di un'aula da parte di un docente responsabile in una specifica data e fascia oraria.
 *
 * Supporta sia prenotazioni singole sia occorrenze appartenenti a una serie settimanale ricorrente (`ED3.7`).
 * Implementa `Comparable<Prenotazione>` per l'ordinamento cronologico crescente richiesto da `FI14`
 * e `Serializable` per consentire la persistenza binaria dell'archivio (`ED4`).
 *
 * @invariant `id != null`
 * @invariant `aula != null && docente != null && tipo != null`
 * @invariant `denominazione != null && !denominazione.trim().isEmpty()`
 * @invariant `partecipanti >= 1`
 * @invariant `data != null && oraInizio != null && oraFine != null && oraFine.isAfter(oraInizio)`
 */

public class Prenotazione implements Comparable<Prenotazione>, Serializable {


    private static final long serialVersionUID = 1L;
    
    private UUID id;
    private Aula aula;
    private Docente docente;
    private TipoAttivita tipo;
    private String denominazione;
    private int partecipanti;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private String idSerie;
    private LocalDate dataTermineSerie;
    
    /**
     * @brief Costruisce una nuova `Prenotazione` singola generando un `UUID` univoco.
     *
     * @param[in] aula Aula associata alla prenotazione (`ED3.1`).
     * @param[in] docente Docente responsabile dell'attivita (`ED3.2`).
     * @param[in] tipo Tipologia di attivita (`ED3.3`).
     * @param[in] denominazione Titolo del corso o dell'evento (`ED3.4`).
     * @param[in] partecipanti Numero di partecipanti previsti (`ED3.5`).
     * @param[in] data Data della prenotazione (`ED3.6`).
     * @param[in] oraInizio Ora di inizio (`ED3.6`).
     * @param[in] oraFine Ora di fine (`ED3.6`).
     *
     * @pre Tutti i parametri oggetto non nulli; `denominazione` non vuota; `partecipanti >= 1`; `oraFine.isAfter(oraInizio)`.
     * @post La prenotazione e creata come singola (`idSerie == null`, `dataTermineSerie == null`).
     */

    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                        int partecipanti, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this.aula=aula;
        this.docente=docente;
        this.data=data;
        this.denominazione=denominazione;
        this.tipo=tipo;
        this.partecipanti=partecipanti;
        this.oraInizio=oraInizio;
        this.oraFine=oraFine;
        this.id=UUID.randomUUID();
        this.idSerie = null;
        this.dataTermineSerie = null;
    }

    /**
     * @brief Costruttore package-private per ricostruire o sostituire una prenotazione mantenendone l'`id`.
     *
     * Utilizzato da `copiaProfonda()` e `sostituisci()`; in caricamento la deserializzazione ripristina direttamente l'`id`.
     *
     * @param[in] id Identificatore univoco gia assegnato.
     * @param[in] aula Aula associata.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipologia di attivita.
     * @param[in] denominazione Nome del corso o evento.
     * @param[in] partecipanti Numero partecipanti previsti.
     * @param[in] data Data della prenotazione.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     */
    Prenotazione(UUID id, Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                 int partecipanti, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this.id = id;
        this.aula = aula;
        this.docente = docente;
        this.tipo = tipo;
        this.denominazione = denominazione;
        this.partecipanti = partecipanti;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.idSerie = null;
        this.dataTermineSerie = null;
    }

    /**
     * @brief Restituisce l'aula prenotata.
     *
     * @return L'oggetto `Aula` associato.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente responsabile della prenotazione.
     *
     * @return L'oggetto `Docente` responsabile.
     */
    public Docente getDocente() {
        
        return docente;
        
    }

    /**
     * @brief Restituisce la tipologia di attivita prenotata.
     *
     * @return Il valore `TipoAttivita`.
     */
    public TipoAttivita getTipo() {
        
        return tipo;
        
    }

    /**
     * @brief Restituisce la denominazione dell'attivita.
     *
     * @return La denominazione del corso o seminario.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce il numero di partecipanti previsti.
     *
     * @return Il numero di partecipanti (`>= 1`).
     */
    public int getPartecipanti() {
        return partecipanti;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     *
     * @return La data (`LocalDate`).
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'orario di inizio della prenotazione.
     *
     * @return L'orario di inizio (`LocalTime`).
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'orario di fine della prenotazione.
     *
     * @return L'orario di fine (`LocalTime`).
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Restituisce l'identificatore della serie ricorrente, se presente.
     *
     * @return L'`idSerie` oppure `null` se la prenotazione e singola.
     */
    public String getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Restituisce la data di termine della serie ricorrente, se presente.
     *
     * @return La data di termine serie oppure `null` se la prenotazione e singola.
     */
    public LocalDate getDataTermineSerie() {
        return dataTermineSerie;
    }

    /**
     * @brief Restituisce l'istante completo di inizio (`data` combinata con `oraInizio`).
     *
     * @return `LocalDateTime` di inizio prenotazione.
     */
    public LocalDateTime getInizio() {
        return data.atTime(oraInizio);
    }

    /**
     * @brief Restituisce l'istante completo di fine (`data` combinata con `oraFine`).
     *
     * @return `LocalDateTime` di fine prenotazione.
     */
    public LocalDateTime getFine() {
        return data.atTime(oraFine);
    }

    /**
     * @brief Verifica se la prenotazione appartiene a una serie ricorrente (`ED3.7`).
     *
     * @return `true` se fa parte di una serie (`idSerie != null`), `false` se e singola.
     */
    public boolean isOccorrenza() {
        return idSerie!=null;
    }

    /**
     * @brief Verifica se la prenotazione e gia iniziata rispetto all'istante indicato.
     *
     * Usato per impedire modifica o cancellazione di serie su prenotazioni in corso o passate (`FI17`, `FI18`).
     *
     * @param[in] adesso Istante temporale corrente di riferimento.
     * @return `true` se `adesso` e uguale o successivo all'inizio della prenotazione.
     * @pre `adesso != null`
     */
    public boolean isIniziata(LocalDateTime adesso) {
        //is before restituisce true se adesso è strettamente prima di inizio, e quindi noi invertiamo il risultato
        return !adesso.isBefore(getInizio());
    }

    /**
     * @brief Verifica se la fascia temporale di questa prenotazione si sovrappone a quella di `altra` (`FI20`).
     *
     * Due prenotazioni consecutive (una termina esattamente quando inizia l'altra) non si sovrappongono.
     *
     * @param[in] altra Altra prenotazione con cui verificare l'intersezione temporale.
     * @return `true` se hanno la stessa data e gli intervalli orari si intersecano con durata positiva.
     * @pre `altra != null`
     */
    public boolean siSovrapponeA(Prenotazione altra) {
        return data.equals(altra.getData())
            && oraInizio.isBefore(altra.getOraFine())
            && altra.getOraInizio().isBefore(oraFine);
    }

    /**
     * @brief Crea una copia della prenotazione con nuova data e nuovi orari, preservando gli altri campi (`FI19.2`).
     *
     * @param[in] data Nuova data.
     * @param[in] inizio Nuova ora di inizio.
     * @param[in] fine Nuova ora di fine.
     * @return Nuova istanza `Prenotazione` con data e fascia oraria aggiornate.
     * @pre `data != null && inizio != null && fine != null && fine.isAfter(inizio)`
     */
    public Prenotazione conNuoviOrari(LocalDate data, LocalTime inizio, LocalTime fine) {
        Prenotazione copia = new Prenotazione(this.id, this.aula, this.docente, this.tipo, this.denominazione, this.partecipanti, data, inizio, fine);
        copia.idSerie=this.idSerie;
        copia.dataTermineSerie=this.dataTermineSerie;
        return copia;
    }

    /**
     * @brief Crea una copia della prenotazione sostituendo l'aula assegnata (`FI19.1`).
     *
     * @param[in] aula Nuova aula da associare.
     * @return Nuova istanza `Prenotazione` con l'aula aggiornata.
     * @pre `aula != null`
     */
    public Prenotazione conAula(Aula aula) {
        Prenotazione copia = new Prenotazione(this.id, aula, this.docente, this.tipo, this.denominazione, this.partecipanti, this.data, this.oraInizio, this.oraFine );
        copia.idSerie=this.idSerie;
        copia.dataTermineSerie=this.dataTermineSerie;
        return copia;
    }

    /**
     * @brief Associa i metadati di ricorrenza alla prenotazione (accesso package-private).
     *
     * @param[in] idSerie Identificatore univoco della serie.
     * @param[in] dataTermineSerie Data finale della serie.
     */
    void setSerie(String idSerie, LocalDate dataTermineSerie) {
        this.idSerie=idSerie;
        this.dataTermineSerie=dataTermineSerie;
    }

    /**
     * @brief Ordina cronologicamente le prenotazioni per data, ora di inizio e, a parità, codice dell'aula (FI14).
     *
     * @param[in] altra Altra prenotazione da confrontare.
     * @return Valore negativo, zero o positivo in base all'ordine temporale.
     * @pre `altra != null`
     */
    @Override
    public int compareTo(Prenotazione altra) {
        int cmp = this.getData().compareTo(altra.getData());
        if (cmp != 0) {
            return cmp;
        }

        cmp = this.getOraInizio().compareTo(altra.getOraInizio());
        if (cmp != 0) {
            return cmp;
        }
        return this.aula.getCodice().compareToIgnoreCase(altra.getAula().getCodice());
    }

    /**
     * @brief Verifica se la prenotazione e conclusa rispetto all'istante indicato (`adesso >= fine`).
     *
     * Utilizzato per distinguere le prenotazioni passate da quelle in corso/future in `FI3`, `FI8` e `FI2`.
     *
     * @param[in] adesso Istante temporale corrente di riferimento.
     * @return `true` se `adesso` e uguale o successivo alla fine della prenotazione.
     * @pre `adesso != null`
     */
    public boolean isConclusa(LocalDateTime adesso) {
        
        return !adesso.isBefore(getFine());
    }

    /**
     * @brief Restituisce l'identificatore univoco immutabile della prenotazione.
     *
     * @return L'`UUID` associato alla prenotazione.
     */
    public UUID getId() {
        return id;
    }
}