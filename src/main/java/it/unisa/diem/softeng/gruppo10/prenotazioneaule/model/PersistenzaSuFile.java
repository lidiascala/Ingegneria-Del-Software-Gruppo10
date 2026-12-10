/**
 * @file PersistenzaSuFile.java
 * @brief Implementazione su file locale dell'interfaccia `Persistenza`.
 * @author Emanuele Picariello
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OptionalDataException;
import java.io.StreamCorruptedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * @class PersistenzaSuFile
 * @brief Gestisce lettura, scrittura atomica su file temporaneo e backup dell'archivio su file system locale (`ED4`, `NF7`, `NF8`).
 *
 * L'archivio viene persistito in formato binario tramite serializzazione standard Java
 * (`ObjectOutputStream` e `ObjectInputStream` su stream bufferizzati), senza dipendenze esterne (`IS1`, `NF1`).
 */
public class PersistenzaSuFile implements Persistenza {

    private static final DateTimeFormatter FORMATO_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private String percorso;

    /**
     * @brief Costruisce l'adattatore di persistenza associato al percorso indicato.
     *
     * @param[in] percorso Percorso del file di archivio su disco.
     * @pre `percorso != null && !percorso.trim().isEmpty()`
     */
    public PersistenzaSuFile(String percorso) {
        if (percorso == null || percorso.trim().isEmpty()) {
            throw new IllegalArgumentException("Il percorso del file di archivio non puo essere nullo o vuoto.");
        }
        this.percorso = percorso;
    }

    /**
     * @brief Verifica l'esistenza del file di archivio al percorso configurato.
     *
     * @return `true` se il file esiste ed e accessibile.
     */
    @Override
    public boolean esiste() {
        Path path = Paths.get(percorso);
        return Files.isRegularFile(path) && Files.isReadable(path);
    }

    /**
     * @brief Legge e deserializza il file di archivio locale tramite `ObjectInputStream` su `BufferedInputStream`.
     *
     * @return `DatiArchivio` ricostruito dal file.
     * @throws ArchivioDanneggiatoException Se il file risulta corrotto o malformato (`FI26.2`); eventuali errori di
     *         deserializzazione (`StreamCorruptedException`, `InvalidClassException`, `EOFException`,
     *         `ClassNotFoundException`, `ClassCastException`, `OptionalDataException`) o dati nulli vengono tradotti in questa eccezione.
     * @throws PersistenzaException In caso di errore di I/O in lettura.
     */
    @Override
    public DatiArchivio carica() throws ArchivioDanneggiatoException, PersistenzaException {
        Path path = Paths.get(percorso);
        if (!Files.isRegularFile(path)) {
            throw new PersistenzaException("Impossibile leggere il file di archivio: file non trovato o non accessibile.", null);
        }

        try (InputStream fis = Files.newInputStream(path);
             BufferedInputStream bis = new BufferedInputStream(fis);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            Object obj = ois.readObject();
            if (obj == null) {
                throw new ArchivioDanneggiatoException("Il file di archivio non contiene dati validi.", null);
            }
            if (!(obj instanceof DatiArchivio)) {
                throw new ArchivioDanneggiatoException("Il contenuto del file di archivio non e valido.", null);
            }
            return (DatiArchivio) obj;
        } catch (ArchivioDanneggiatoException ex) {
            throw ex;
        } catch (StreamCorruptedException | InvalidClassException | EOFException
                | OptionalDataException | ClassNotFoundException | ClassCastException ex) {
            throw new ArchivioDanneggiatoException("Il file di archivio risulta danneggiato o illeggibile.", ex);
        } catch (IOException ex) {
            throw new PersistenzaException("Errore durante la lettura del file di archivio.", ex);
        }
    }

    /**
     * @brief Salva i dati su file in formato binario mediante `ObjectOutputStream` su `BufferedOutputStream`,
     *        con scrittura su file temporaneo e sostituzione atomica (`NF8`).
     *
     * Crea la directory padre se necessario e scrive l'archivio in un file temporaneo
     * nella stessa directory del file di destinazione. Dopo la chiusura dello stream,
     * sostituisce il file di destinazione mediante uno spostamento atomico.
     * Se il file system non supporta lo spostamento atomico, interrompe il salvataggio,
     * conserva l'archivio precedente e segnala l'errore tramite PersistenzaException.
     *
     * @param[in] dati Snapshot da scrivere su disco.
     * @throws PersistenzaException Se la scrittura o la sostituzione atomica fallisce.
     */
    @Override
    public void salva(DatiArchivio dati) throws PersistenzaException {
        Objects.requireNonNull(dati, "I dati da salvare non possono essere nulli.");

        Path destinazione = Paths.get(percorso).toAbsolutePath().normalize();
        if (Files.isDirectory(destinazione)) {
            throw new PersistenzaException("Impossibile salvare l'archivio: il percorso indicato e una directory.", null);
        }

        Path directoryPadre = destinazione.getParent();
        Path temporaneo = null;
        try {
            if (directoryPadre != null) {
                Files.createDirectories(directoryPadre);
            }
            temporaneo = Files.createTempFile(
                    directoryPadre,
                    destinazione.getFileName().toString() + ".",
                    ".tmp"
            );

            try (OutputStream fos = Files.newOutputStream(temporaneo);
                 BufferedOutputStream bos = new BufferedOutputStream(fos);
                 ObjectOutputStream oos = new ObjectOutputStream(bos)) {
                oos.writeObject(dati);
                oos.flush();
            }

            Files.move(
                    temporaneo,
                    destinazione,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );
        } catch (IOException ex) {
            eliminaTemporaneoSilenziosamente(temporaneo);
            throw new PersistenzaException(
                    "Impossibile salvare l'archivio su file. Le modifiche non sono state salvate.", ex
            );
        }
    }

    /**
     * @brief Crea una copia di backup del file corrotto nella stessa directory prima della sovrascrittura (`FI26.2`).
     *
     * Il backup adotta un nome con timestamp (es. `archivio.dat.corrotto-yyyyMMdd-HHmmss.bak`) cosi che eventuali
     * file danneggiati successivi non si sovrascrivano.
     *
     * @throws PersistenzaException Se il salvataggio della copia di backup fallisce.
     */
    @Override
    public void conservaCopiaDanneggiata() throws PersistenzaException {
        Path origine = Paths.get(percorso).toAbsolutePath().normalize();
        if (!Files.isRegularFile(origine)) {
            throw new PersistenzaException("Impossibile creare la copia di backup: file originale non trovato.", null);
        }

        Path directoryPadre = origine.getParent();
        String nomeBase = origine.getFileName().toString()
                + ".corrotto-"
                + LocalDateTime.now().format(FORMATO_TIMESTAMP);
        Path backup = directoryPadre.resolve(nomeBase + ".bak");

        int contatore = 1;
        while (Files.exists(backup)) {
            backup = directoryPadre.resolve(nomeBase + "-" + contatore + ".bak");
            contatore++;
        }

        try {
            Files.copy(origine, backup);
        } catch (IOException ex) {
            throw new PersistenzaException("Impossibile creare la copia di backup del file danneggiato.", ex);
        }
    }

    private void eliminaTemporaneoSilenziosamente(Path temporaneo) {
        if (temporaneo != null) {
            try {
                Files.deleteIfExists(temporaneo);
            } catch (IOException ignored) {
                // La pulizia del file temporaneo non deve mascherare l'eccezione principale
            }
        }
    }
}