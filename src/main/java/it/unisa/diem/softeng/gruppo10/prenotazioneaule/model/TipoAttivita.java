/**
 * @file TipoAttivita.java
 * @brief Enumerazione delle tipologie di attivita didattica prenotabili.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

/**
 * @brief Enumerazione delle tipologie consentite per l'attivita svolta in una prenotazione (`ED3.3`).
 */
public enum TipoAttivita {
    /** Attivita di lezione frontale o esercitazione. */
    LEZIONE,
    /** Seduta d'esame o prova di verifica. */
    ESAME,
    /** Seminario, convegno o evento accademico. */
    SEMINARIO,
    /** Altra tipologia di attivita istituzionale. */
    ALTRO
}

