/**
 * @file SceltaCancellazione.java
 * @brief Enumerazione delle opzioni di cancellazione per una prenotazione ricorrente.
 * @author Andrea Sabatino Ripa
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre;

/**
 * @brief Enumerazione che rappresenta la scelta espressa dall'Addetto alla cancellazione di un'occorrenza futura di una serie (`FI16`, `FI17`, `IU19`).
 */
public enum SceltaCancellazione {
    /** L'operazione di cancellazione viene annullata e l'archivio resta invariato. */
    ANNULLA,
    /** Viene eliminata esclusivamente l'occorrenza selezionata (`FI16`). */
    SOLO_OCCORRENZA,
    /** Vengono eliminate l'occorrenza selezionata e tutte le successive della stessa serie (`FI17`). */
    OCCORRENZA_E_SUCCESSIVE
}
