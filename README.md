# Prenotazione Aule

Sistema software locale per la gestione e la prenotazione delle aule universitarie (DIEM – Università di Salerno, Gruppo 10).

## Descrizione
Il progetto ha l'obiettivo di sviluppare un sistema che consenta
di gestire le aule, i docenti e le relative prenotazioni, facilitando
l'organizzazione e l'utilizzo degli spazi universitari.

## Tecnologie utilizzate
- Java 8
- Maven
- `it.unisa.diem.softeng.gruppo10.prenotazioneaule` — Classe di avvio `App`
- `it.unisa.diem.softeng.gruppo10.prenotazioneaule.model` — Entità di dominio, gestori, persistenza, configurazione, alternativa conflitti ed eccezioni
- `it.unisa.diem.softeng.gruppo10.prenotazioneaule.controller` — Controller MVC
- `it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.finestre` — Viste delle aree funzionali
- `it.unisa.diem.softeng.gruppo10.prenotazioneaule.view.dialoghi` — Form modali e dialogo risoluzione conflitti

## Tecnologie e Build
- Java 1.8 (JavaFX 8)
- Maven (`mvn compile` / `mvn test`)
- JUnit 5
- Doxygen (`doxygen Doxyfile` genera la documentazione HTML in `target/doxygen/html/index.html`)
- Git e GitHub

## Team (Gruppo 10)
- Lidia Scala (`lidiascala`)
- Emanuele Picariello (`EmanuelePicariello`)
- Andrea Sabatino Ripa (`aripa4`)
- Manuel Sabato (`SabatoManuel`)
