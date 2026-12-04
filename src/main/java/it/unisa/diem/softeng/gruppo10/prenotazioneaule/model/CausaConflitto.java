/**
 * @file CausaConflitto.java
 * @brief Enumerazione delle cause possibili di un conflitto di prenotazione.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

/**
 * @brief Enumerazione che classifica la causa di una violazione dei vincoli di sovrapposizione (`FI20`, `FI21`, `FI25`).
 */
public enum CausaConflitto {
    /** L'aula richiesta risulta gia impegnata nella data e fascia oraria indicate (`FI20`). */
    AULA_OCCUPATA,
    /** Il docente responsabile risulta gia impegnato in un'altra aula nello stesso intervallo (`FI21`). */
    DOCENTE_IMPEGNATO,
    /** Sia l'aula sia il docente risultano contemporaneamente occupati (`FI20`, `FI21`). */
    ENTRAMBI
}

