# Prenotazione Aule

Progetto del **Gruppo 10** per il corso di **Ingegneria del Software** del Corso di Laurea in Ingegneria Informatica, Università degli Studi di Salerno.

Il progetto riguarda un’applicazione desktop per la gestione delle aule universitarie. L’addetto può cercare un’aula disponibile, gestire i dati di aule e docenti e registrare prenotazioni singole o ricorrenti. Il sistema è progettato per rilevare le sovrapposizioni che coinvolgono la stessa aula o lo stesso docente e proporre alternative quando disponibili.

## Stato del progetto

Versione 1.1.1 — Consegna del 14 dicembre 2026 (Implementazione e testing). L’applicazione desktop JavaFX è completa e include la gestione di aule, docenti, prenotazioni e conflitti, la persistenza locale su file binario, i controller MVC, le interfacce grafiche e i test automatizzati con la suite JUnit 5 (unità, integrazione e prestazioni), oltre alla specifica dei requisiti, ai diagrammi UML e alla documentazione Doxygen.

## Gestione delle versioni

Il progetto adotta il **Semantic Versioning** (`MAJOR.MINOR.PATCH`), mantenuto allineato tra `pom.xml` e `Doxyfile`.

| Cifra | Quando aumenta |
| --- | --- |
| `MAJOR` | Modifiche incompatibili (*breaking changes*) |
| `MINOR` | Nuove funzionalità retrocompatibili |
| `PATCH` | Correzioni di bug |

- **Versione corrente** `v1.1.1` — Quando l’addetto modifica la data, gli orari o la capienza minima, l’applicazione cancella i risultati della ricerca precedente e richiede una nuova ricerca prima di consentire la prenotazione. Il rilascio include anche l’adeguamento dei file FXML a JavaFX 8 e il completamento della matrice di tracciabilità dei requisiti.

## Documentazione

| Elaborato | Contenuto |
| --- | --- |
| [Specifica dei requisiti software (SRS)](documentazione/SRS.pdf) | Requisiti funzionali e non funzionali, casi d’uso e matrice di tracciabilità. |
| [Design — Diagrammi delle classi](documentazione/progettazione/Design%20—%20Diagrammi_delle_classi.pdf) | Architettura MVC, responsabilità delle classi, persistenza e motivazioni delle scelte progettuali. |
| [Design — Diagrammi di sequenza](documentazione/progettazione/Design%20⎯⎯%20Diagrammi_di_sequenza.pdf) | Sei interazioni significative, tra cui l’avvio dell’applicazione, la gestione dei conflitti e la modifica di una prenotazione. |

### Consultare i singoli diagrammi

Le tavole in formato SVG possono essere aperte e ingrandite singolarmente.

- [Diagrammi dei casi d’uso](documentazione/UML_diagrams/figure)
- [Diagrammi delle classi](documentazione/progettazione/class_diagrams/figure)
- [Diagrammi di sequenza](documentazione/progettazione/sequence_diagrams/figure)

Per consultare i diagrammi **in locale**, clonare il repository oppure estrarre interamente lo ZIP scaricato da GitHub. Aprire quindi `Apri_diagrammi.html` nella cartella `UML_diagrams`, `class_diagrams` o `sequence_diagrams`. I sorgenti modificabili delle tavole si trovano nelle rispettive sottocartelle `plantuml/`.

## Architettura

Il progetto adotta il modello **Model–View–Controller (MVC)**. Il package radice è `it.unisa.diem.softeng.gruppo10.prenotazioneaule`.

| Componente | Responsabilità |
| --- | --- |
| `App` | Punto di ingresso dell’applicazione e inizializzazione dei componenti. |
| `model` | Entità di dominio, gestione di aule, docenti e prenotazioni, controllo dei conflitti e persistenza. |
| `controller` | Coordinamento tra le azioni dell’addetto, le viste e le operazioni del modello. |
| `view.finestre` | Finestra principale e viste dedicate ad aule, docenti e prenotazioni. |
| `view.dialoghi` | Moduli di inserimento e modifica e dialogo per la scelta delle alternative in caso di conflitto. |

Nel modello, `Archivio` coordina le modifiche e delega il salvataggio all’interfaccia `Persistenza`. Il design di `PersistenzaSuFile` prevede la **serializzazione binaria Java** di `DatiArchivio`. Il percorso predefinito è `.prenotazioneaule/archivio.dat` nella directory personale dell’utente. È possibile indicare un percorso diverso tramite il primo argomento di avvio.

## Compilazione

Il progetto utilizza **JDK 8** e **Apache Maven**. Eseguire i comandi dalla cartella che contiene `pom.xml`.

| Operazione | Comando |
| --- | --- |
| Compilare i sorgenti | `mvn compile` |
| Eseguire i test disponibili | `mvn test` |
| Ripetere la build da zero e creare il JAR | `mvn clean verify` |

Il JAR viene generato in `target/PrenotazioneAule-1.1.1.jar`. Con **NetBeans 12.4**, aprire come progetto Maven la cartella che contiene `pom.xml` e selezionare **Clean and Build** e poi **Run** per avviare l’applicazione.

## Generazione della documentazione con Doxygen

### API delle classi Java

1. Compilare il progetto con `mvn compile` oppure con **Build Project** in NetBeans. Questo passaggio crea la cartella `target/`.
2. In **Doxywizard**, aprire il `Doxyfile` nella radice del repository, accanto a `pom.xml`.
3. Impostare la radice del repository come directory di lavoro e selezionare **Run doxygen**.
4. Aprire `target/doxygen/html/index.html` per consultare le API.

Da terminale, dopo la compilazione, la stessa documentazione si genera con `doxygen Doxyfile` dalla radice del progetto.

### Documentazione HTML dei diagrammi

Per generare la documentazione delle classi o delle sequenze, aprire in Doxywizard il `Doxyfile` nella cartella `documentazione/progettazione/class_diagrams/` oppure `documentazione/progettazione/sequence_diagrams/`.

Impostare come directory di lavoro la cartella che contiene il `Doxyfile` e selezionare **Run doxygen**. Al termine, aprire nel browser il file `build/html/index.html` all’interno della stessa cartella.

Le cartelle `build/` sono generate in locale ed escluse dal controllo di versione.

## Gruppo di lavoro

| Componente | GitHub |
| --- | --- |
| Manuel Sabato | [@SabatoManuel](https://github.com/SabatoManuel) |
| Emanuele Picariello | [@EmanuelePicariello](https://github.com/EmanuelePicariello) |
| Lidia Scala | [@lidiascala](https://github.com/lidiascala) |
| Andrea Sabatino Ripa | [@aripa4](https://github.com/aripa4) |
