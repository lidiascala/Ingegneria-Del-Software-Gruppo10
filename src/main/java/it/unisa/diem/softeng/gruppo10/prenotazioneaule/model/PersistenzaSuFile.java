/**
 * @file PersistenzaSuFile.java
 * @brief Implementazione su file locale dell'interfaccia `Persistenza`.
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

/**
 * @class PersistenzaSuFile
 * @brief Gestisce lettura, scrittura atomica su file temporaneo e backup dell'archivio su file system locale (`ED4`, `NF8`).
 */
public class PersistenzaSuFile implements Persistenza {

    private String percorso;

    /**
     * @brief Costruisce l'adattatore di persistenza associato al percorso indicato.
     *
     * @param[in] percorso Percorso del file di archivio su disco.
     * @pre `percorso != null && !percorso.trim().isEmpty()`
     */
    public PersistenzaSuFile(String percorso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica l'esistenza del file di archivio al percorso configurato.
     *
     * @return `true` se il file esiste ed e accessibile.
     */
    @Override
    public boolean esiste() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Legge e deserializza il file di archivio locale.
     *
     * @return `DatiArchivio` ricostruito dal file.
     * @throws ArchivioDanneggiatoException Se il file risulta corrotto o malformato (`FI26.2`).
     * @throws PersistenzaException In caso di errore di I/O in lettura.
     */
    @Override
    public DatiArchivio carica() throws ArchivioDanneggiatoException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Salva i dati su file utilizzando scrittura su file temporaneo e sostituzione atomica (`NF8`).
     *
     * @param[in] dati Snapshot da scrivere su disco.
     * @throws PersistenzaException Se la scrittura o la sostituzione atomica fallisce.
     */
    @Override
    public void salva(DatiArchivio dati) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Crea una copia di backup del file corrotto prima della sovrascrittura (`FI26.2`).
     *
     * @throws PersistenzaException Se il salvataggio della copia di backup fallisce.
     */
    @Override
    public void conservaCopiaDanneggiata() throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
