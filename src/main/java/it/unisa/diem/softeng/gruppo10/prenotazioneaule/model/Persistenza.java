/**
 * @file Persistenza.java
 * @brief Interfaccia di astrazione per il salvataggio e caricamento dell'archivio (`DIP`).
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

/**
 * @interface Persistenza
 * @brief Definisce il contratto astratto di persistenza per disaccoppiare `Archivio` dal formato su disco.
 *
 * Consente inoltre la sostituibilita in fase di unit testing (JUnit) tramite stub in memoria.
 */
public interface Persistenza {

    /**
     * @brief Verifica se la sorgente dati persistente esiste gia (`FI26.1`).
     *
     * @return `true` se l'archivio persistente e presente, `false` altrimenti.
     */
    boolean esiste();

    /**
     * @brief Carica l'intero archivio dalla sorgente persistente (`FI26.1`, `FI26.2`).
     *
     * @return I dati caricati incapsulati in `DatiArchivio`.
     * @throws ArchivioDanneggiatoException Se l'archivio esiste ma e corrotto o illeggibile.
     * @throws PersistenzaException Se si verifica un errore di lettura generico.
     */
    DatiArchivio carica() throws ArchivioDanneggiatoException, PersistenzaException;

    /**
     * @brief Salva l'intero stato dell'archivio sulla sorgente persistente (`FI26.3`, `NF8`).
     *
     * @param[in] dati Snapshot dei dati da rendere persistenti.
     * @throws PersistenzaException Se il salvataggio fallisce.
     * @pre `dati != null`
     */
    void salva(DatiArchivio dati) throws PersistenzaException;

    /**
     * @brief Conserva una copia di backup del file danneggiato prima che venga sovrascritto (`FI26.2`).
     *
     * @throws PersistenzaException Se la creazione della copia di sicurezza fallisce.
     */
    void conservaCopiaDanneggiata() throws PersistenzaException;
}
