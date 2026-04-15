# RUBRICA TELEFONICA

```
  ╔══════════════════════════════════════════════════════════════════╗
  ║                                                                  ║
  ║        ██████╗ ██╗   ██╗██████╗ ██████╗ ██╗ ██████╗ █████╗      ║
  ║        ██╔══██╗██║   ██║██╔══██╗██╔══██╗██║██╔════╝██╔══██╗     ║
  ║        ██████╔╝██║   ██║██████╔╝██████╔╝██║██║     ███████║     ║
  ║        ██╔══██╗██║   ██║██╔══██╗██╔══██╗██║██║     ██╔══██║     ║
  ║        ██║  ██║╚██████╔╝██████╔╝██║  ██║██║╚██████╗██║  ██║     ║
  ║        ╚═╝  ╚═╝ ╚═════╝ ╚═════╝ ╚═╝  ╚═╝╚═╝ ╚═════╝╚═╝  ╚═╝    ║
  ║                                                                  ║
  ║              Gestione contatti  ·  Java Swing  ·  Maven          ║
  ║        Persistenza su file  ·  Modalità MySQL  ·  Docker-ready   ║
  ║                                                                  ║
  ╚══════════════════════════════════════════════════════════════════╝
```

**Riferimento:** `Requisiti Progetto Rubrica` &nbsp;·&nbsp; **Linguaggio:** Java 21 &nbsp;·&nbsp; **Build:** Maven 3.8 &nbsp;·&nbsp; **GUI:** Java Swing

---

## Avvio immediato dopo il clone

```bash
git clone <url-repository>
cd test-java
chmod +x run.sh build.sh
./run.sh
```

Questo è tutto. `run.sh` si occupa di costruire l'immagine Docker, gestire il
display grafico X11 e avviare l'applicazione. I test automatici vengono eseguiti
in parallelo e il loro output appare direttamente nel terminale.

> **Prerequisiti minimi:** Docker Engine 20+ e docker-compose 1.29+ installati,
> con un desktop grafico attivo (Linux nativo, o SSH `-X`).
> Non serve installare JDK né Maven: sono inclusi nel container.

### Se sei su un desktop senza Docker (uso base)

```bash
# Serve JDK 21+ installato localmente
mvn package -DskipTests          # compila
java -jar target/Rubrica.jar     # avvia
```

Il JAR deve essere eseguito **da un terminale aperto nel desktop grafico**, non da
una sessione SSH senza X11 forwarding (vedi sezione [Avvio — scegli il tuo scenario](#avvio--scegli-il-tuo-scenario)).

### Riferimento comandi `run.sh`

| Comando | Effetto |
|---------|---------|
| `./run.sh` | Avvia l'app in modalità **FILE** + test automatici in parallelo |
| `./run.sh --file` | Come sopra (esplicito) |
| `./run.sh --db` | Avvia l'app in modalità **DATABASE** (MySQL via Docker); ricrea sempre il container |
| `./run.sh --rebuild` | Forza ricostruzione immagine Docker in modalità FILE |
| `./run.sh --stop` | Ferma i container senza cancellare i dati |
| `./run.sh --reset` | Ferma e cancella tutto, volumi inclusi |
| `./run.sh --logs` | Mostra gli ultimi log dell'app |

---

## Panoramica architetturale

Il progetto implementa un'architettura a **quattro layer** con separazione netta
delle responsabilità e un middleware di logging trasversale:

```
  ┌─────────────────────────────────────────────────────────┐
  │  VIEW  ·  MainWindow  ·  EditorPersonaWindow             │  Java Swing
  ├─────────────────────────────────────────────────────────┤
  │  MIDDLEWARE  ·  LoggingHandler (Chain of Responsibility) │  logging/
  ├─────────────────────────────────────────────────────────┤
  │  SERVICE  ·  PersonaService  ·  Validator               │  service/ · validation/
  ├─────────────────────────────────────────────────────────┤
  │  REPOSITORY  ·  PersonaRepository (interfaccia)         │
  │              ├── FilePersonaRepository  (modalità FILE) │  repository/
  │              └── DbPersonaRepository   (modalità DB)    │
  ├─────────────────────────────────────────────────────────┤
  │  CONFIG  ·  RepositoryFactory  ·  app.properties        │  config/
  │           seleziona l'implementazione a runtime         │
  └─────────────────────────────────────────────────────────┘
```

**`RepositoryFactory`** è il punto di scambio tra modalità FILE e modalità DB:
legge `persistence.type` da `app.properties` e istanzia l'implementazione corretta
senza che nessun altro layer lo sappia.

### Struttura cartelle

```
test-java/
├── src/main/java/rubrica/
│   ├── Main.java                       punto di ingresso
│   ├── config/    RepositoryFactory    factory modalità file/db
│   ├── exception/ ValidationException · PersistenceException · ContactNotFoundException
│   ├── logging/   LoggingHandler (Chain of Responsibility)  ← middleware
│   ├── model/     Persona              entità dominio
│   ├── repository/PersonaRepository (interfaccia) · FilePersonaRepository
│   ├── service/   PersonaService       orchestrazione e validazione
│   ├── validation/NameValidator · PhoneValidator · AgeValidator
│   └── view/      MainWindow · EditorPersonaWindow
├── src/main/resources/app.properties   persistence.type · data.file.path
├── src/test/java/rubrica/              53 test JUnit 5 + Mockito
├── docker/init.sql                     schema MySQL (EX-05)
├── Dockerfile                          build multi-stage Maven → JRE slim
├── docker-compose.yml                  servizio app (modalità FILE)
├── docker-compose.db.yml               override MySQL (modalità DB)
├── run.sh                              avvio Docker + test paralleli
├── build.sh                            build · test · package
└── pom.xml
```

---

## Use Case — requisiti richiesti vs aggiunti

```mermaid
flowchart TD
    U(["👤 Utente"])

    subgraph REQ["Requisiti dalla consegna"]
        direction TB
        UC1["Visualizza lista contatti\n(JTable · Nome · Cognome · Tel)"]
        UC2["Aggiungi contatto\n(bottone Nuovo → EditorPersonaWindow)"]
        UC3["Modifica contatto\n(seleziona riga → bottone Modifica)"]
        UC4["Elimina contatto\n(seleziona riga → conferma JOptionPane)"]
        UC5["Persistenza su file\ninformazioni.txt  separatore ;"]
        UC6["JAR eseguibile\ndoppio clic senza installazioni"]
    end

    subgraph ADD["Aggiunte architetturali"]
        direction TB
        UC7["Validazione input\nNome · Telefono · Età con msg specifici"]
        UC8["Logging trasversale\nChain of Responsibility"]
        UC9["Test automatici\n53 test JUnit 5 + Mockito"]
        UC10["Modalità DATABASE\nMySQL via JDBC · RepositoryFactory"]
        UC11["Build · Docker · run.sh\nambiente riproducibile"]
    end

    U --> UC1
    U --> UC2
    U --> UC3
    U --> UC4

    UC2 -. "include" .-> UC5
    UC3 -. "include" .-> UC5
    UC4 -. "include" .-> UC5

    UC2 -. "include" .-> UC7
    UC3 -. "include" .-> UC7

    UC2 -. "include" .-> UC8
    UC3 -. "include" .-> UC8
    UC4 -. "include" .-> UC8

    style REQ fill:#1a1a2e,color:#e0e0e0,stroke:#4a90d9
    style ADD fill:#0d2b0d,color:#e0e0e0,stroke:#4caf50
    style UC1 fill:#1e3a5f,color:#fff,stroke:#4a90d9
    style UC2 fill:#1e3a5f,color:#fff,stroke:#4a90d9
    style UC3 fill:#1e3a5f,color:#fff,stroke:#4a90d9
    style UC4 fill:#1e3a5f,color:#fff,stroke:#4a90d9
    style UC5 fill:#1e3a5f,color:#fff,stroke:#4a90d9
    style UC6 fill:#1e3a5f,color:#fff,stroke:#4a90d9
    style UC7 fill:#1a3d1a,color:#b9f6b9,stroke:#4caf50
    style UC8 fill:#1a3d1a,color:#b9f6b9,stroke:#4caf50
    style UC9 fill:#1a3d1a,color:#b9f6b9,stroke:#4caf50
    style UC10 fill:#1a3d1a,color:#b9f6b9,stroke:#4caf50
    style UC11 fill:#1a3d1a,color:#b9f6b9,stroke:#4caf50
    style U fill:#2d2d2d,color:#fff,stroke:#888
```

> **Blu** — requisiti richiesti dalla consegna &nbsp;·&nbsp; **Verde** — aggiunte oltre il minimo

---

## Requisiti osservati — riepilogo per ordine di importanza

Questa sezione riepiloga in ordine decrescente di rilevanza come ogni richiesta del
`Requisiti Progetto Rubrica` è stata soddisfatta, con le aggiunte architetturali effettuate
oltre il minimo richiesto.

### 1 — Funzionalità core della GUI (requisiti primari)

| Requisito richiesto | Come è stato realizzato |
|---------------------|-------------------------|
| Classe `Persona` con 5 campi: nome, cognome, indirizzo, telefono, età | `Persona.java` — 5 campi con getter/setter, `toString()` |
| Lista di oggetti `Persona` gestita dal programma | `PersonaService` mantiene la lista in memoria; `FilePersonaRepository` la sincronizza su disco |
| GUI Swing: finestra principale con `JTable` (Nome / Cognome / Telefono) | `MainWindow.java` — `JTable` con `DefaultTableModel` a 3 colonne |
| Tre pulsanti: **Nuovo**, **Modifica**, **Elimina** | Definiti in `MainWindow` con i listener richiesti |
| **Nuovo** → finestra editor con campi vuoti | `EditorPersonaWindow` aperta senza `Persona` → tutti i `JTextField` vuoti |
| **Modifica** senza selezione → `JOptionPane` di avviso | `getSelectedRow() < 0` → `showMessageDialog` con testo richiesto |
| **Modifica** con selezione → editor con campi precompilati | `EditorPersonaWindow` aperta con la `Persona` selezionata → campi valorizzati |
| **Elimina** senza selezione → `JOptionPane` di avviso | `getSelectedRow() < 0` → `showMessageDialog` con testo richiesto |
| **Elimina** con selezione → `showConfirmDialog` `"Eliminare la persona …?"` | Messaggio esatto con COGNOME Nome; **Sì** rimuove e aggiorna tabella, **No** non fa nulla |
| Editor: **Salva** → chiude e aggiorna tabella | Chiama `service.aggiungi/aggiorna`, poi `dispose()` + `aggiornaTabellaCompleta()` |
| Editor: **Annulla** → chiude senza salvare | Solo `dispose()`, nessuna chiamata al service |

### 2 — Persistenza (requisito esplicito del documento)

| Requisito richiesto | Come è stato realizzato |
|---------------------|-------------------------|
| Caricamento automatico di `informazioni.txt` all'avvio | `Main.java` chiama `service.caricaDaFile()` prima di aprire la finestra; se il file non esiste non viene generato alcun errore |
| Salvataggio ad ogni modifica (aggiunta, modifica, eliminazione) | `PersonaService.aggiungi/aggiorna/elimina` chiama sempre `repository.saveAll(getAll())` |
| Formato file: una riga per contatto, campi separati da `;` | `FilePersonaRepository.saveAll()` usa `PrintStream.printf("%s;%s;%s;%s;%d%n", …)` |
| File non creato se validazione fallisce | `saveAll()` viene invocato solo dopo che tutti i validator hanno dato esito positivo |
| JAR eseguibile `Rubrica.jar` con doppio clic | Configurato in `pom.xml` tramite `maven-jar-plugin` con `mainClass` e `MANIFEST.MF` |

### 3 — Evoluzione extra EX-05: persistenza su MySQL

| Elemento | Come è stato realizzato |
|----------|--------------------------|
| Interfaccia `PersonaRepository` | Astrae il layer di persistenza; `FilePersonaRepository` e la variante DB la implementano entrambe |
| `RepositoryFactory` | Legge `persistence.type` da `app.properties` e istanzia l'implementazione corretta a runtime, senza modificare il codice |
| Schema SQL | `docker/init.sql` — istruzioni `CREATE TABLE` pronte per qualsiasi MySQL |
| Credenziali esterne | `credenziali_database.properties` esterno al JAR, da personalizzare prima dell'avvio |
| Parametrizzazione percorso file | `data.file.path` in `app.properties`; default `informazioni.txt` se assente |

### 4 — Qualità architetturale aggiunta oltre i requisiti

| Aggiunta | Motivazione |
|----------|-------------|
| Validazione input: `NameValidator`, `PhoneValidator`, `AgeValidator` | Impedisce il salvataggio di dati malformati; l'utente riceve un messaggio d'errore specifico per campo |
| Eccezioni tipizzate: `ValidationException`, `PersistenceException`, `ContactNotFoundException` | Separazione netta tra errori di dominio ed errori tecnici; nessun uso di eccezioni generiche |
| Chain of Responsibility per il logging | Tracciamento trasversale di ogni operazione senza accoppiare i layer |
| 53 test automatici (JUnit 5 + Mockito) | Coprono tutti i casi del documento; eseguibili con `mvn verify` prima di ogni consegna |
| Build riproducibile con `build.sh` e Docker | Il programma si avvia identicamente su qualsiasi macchina Linux senza installare JDK |

---

## Come valutare la consegna

### Passo 1 — Eseguire il programma

```bash
java -jar Rubrica.jar
```
oppure doppio clic su `Rubrica.jar`.

All'avvio la tabella mostra i contatti presenti in `informazioni.txt` (se il file
non esiste la tabella è vuota — nessun errore).

### Passo 2 — Eseguire i test automatici (richiede JDK + Maven)

```bash
mvn verify
```

Output atteso:

```
Tests run: 46, Failures: 0, Errors: 0, Skipped: 0   ← test unitari e di modulo
Tests run: 12, Failures: 0, Errors: 0, Skipped: 0   ← test di sistema (casi da requisiti)
BUILD SUCCESS
```

### Passo 3 — Produrre il pacchetto di consegna

```bash
./build.sh package
```

Produce `consegna.zip` contenente `Rubrica.jar` e, se presente,
`schema_database.sql` + `credenziali_database.properties` per la variante MySQL (EX-05).

> Le caselle di posta bloccano i file `.zip`. Inviare il file `consegna` (senza estensione);
> il destinatario aggiunge `.zip` prima di decomprimere.

---

## Copertura dei requisiti

La tabella seguente mappa ogni richiesta del documento ai test automatici
e alle funzionalità implementate. I test citati si trovano in
[src/test/java/rubrica/system/RubricaFlowIT.java](src/test/java/rubrica/system/RubricaFlowIT.java).

| # | Requisito (Requisiti Progetto Rubrica) | Test automatico | Verifica manuale |
|---|-------------------------------------|-----------------|------------------|
| — | Classe `Persona` con 5 campi (nome, cognome, indirizzo, telefono, età) | `PersonaTest` — 6 test | Aprire qualsiasi contatto in editor |
| — | Lista di oggetti `Persona` gestita dal programma | `TC-01`, `TC-03`, `TC-04` | Aggiungere più contatti e verificarli in tabella |
| — | GUI Swing: `JTable` con colonne Nome/Cognome/Telefono | — | Visibile all'avvio |
| — | Tre pulsanti: Nuovo, Modifica, Elimina | — | Visibili in basso nella finestra principale |
| — | **Nuovo** → editor con campi vuoti | — | Clic "Nuovo" → tutti i campi vuoti |
| — | **Modifica** senza selezione → avviso `JOptionPane` | — | Clic "Modifica" senza selezionare riga |
| — | **Modifica** con selezione → editor precompilato | `TC-02` | Selezionare riga → clic "Modifica" → campi valorizzati |
| — | **Elimina** senza selezione → avviso `JOptionPane` | — | Clic "Elimina" senza selezionare riga |
| — | **Elimina** con selezione → conferma `"Eliminare la persona …?"` | `TC-03` | Selezionare riga → clic "Elimina" → dialogo di conferma |
| — | Editor: **Salva** → chiude e aggiorna tabella | `TC-01`, `TC-02` | Compilare campi → Salva → tabella aggiornata |
| — | Editor: **Annulla** → chiude senza salvare | — | Aprire editor → Annulla → nessuna modifica in tabella |
| — | Persistenza: caricamento all'avvio da `informazioni.txt` | `TC-04`, `TC-04b`, `TC-08` | Chiudere e riaprire il programma |
| — | Persistenza: salvataggio ad ogni modifica | `TC-05`, `TC-02b`, `TC-03d` | Aprire `informazioni.txt` dopo ogni operazione |
| — | Avvio senza `informazioni.txt` → nessun errore, tabella vuota | `TC-08` | Cancellare il file e riavviare |
| — | JAR eseguibile `Rubrica.jar` con doppio clic | — | Doppio clic sul file |
| **Caso 1** | Aggiungi persona → verificala in tabella | **TC-01** | Clic Nuovo → Salva → riga in tabella |
| **Caso 2** | Aggiungi, clicca Modifica → dati precompilati in editor | **TC-02**, **TC-02b** | Seleziona riga → Modifica → campi corretti |
| **Caso 3** | Aggiungi 3, elimina centrale, modifica ultima → verifica coerenza | **TC-03**, **TC-03c**, **TC-03d** | Tabella e apertura singoli contatti |
| **Caso 4** | Aggiungi, chiudi, riapri → persona presente; aggiungi 2, riapri → tutte e 3 presenti | **TC-04**, **TC-04b** | Riapertura multipla del programma |
| **Caso 5** | Contenuto `informazioni.txt` nel formato `nome;cognome;indirizzo;telefono;eta` | **TC-05** | Aprire il file con un editor di testo |
| **Caso 6** | Funzionamento su computer diverso | — (manuale) | Copiare `Rubrica.jar` su altra macchina e ripetere i casi |

---

| Componente     | Versione minima                        |
|----------------|----------------------------------------|
| JDK            | 21                                     |
| Maven          | 3.8.x _(solo per compilare da sorgente)_ |
| Docker         | 20.x _(solo modalità Docker, opzionale)_ |
| docker-compose | 1.29.x _(solo modalità Docker, opzionale)_ |

---

## Avvio — scegli il tuo scenario

> **Rubrica è un'applicazione grafica Swing.** Richiede un display grafico attivo.
> Se provi ad avviarla senza display ottieni `HeadlessException` — vedi la sezione
> apposita più avanti.

### Scenario A — Desktop Linux / Windows / macOS (uso più comune)

Hai Java installato e stai lavorando **direttamente sul desktop** (non via SSH):

1. Verifica che Java sia installato: `java -version` (serve JDK/JRE 21+).  
   Se manca: scarica da [adoptium.net](https://adoptium.net).
2. Copia `Rubrica.jar` in una cartella a piacere.
3. **Doppio clic su `Rubrica.jar`** — la finestra si apre.
4. Oppure da terminale **aperto dal desktop grafico**:
   ```bash
   java -jar Rubrica.jar
   ```
5. `informazioni.txt` viene creato automaticamente nella stessa cartella al primo salvataggio.

### Scenario B — Terminale SSH o VS Code Remote (caso tipico di sviluppo)

Se sei connesso via SSH o usi VS Code Remote **senza X11 forwarding**, il display
grafico non è disponibile e `java -jar Rubrica.jar` produce:

```
HeadlessException: No X11 DISPLAY variable was set
```

**Soluzione 1 — Docker (raccomandata, zero configurazione):**

```bash
./run.sh
```

Lo script gestisce tutto automaticamente: display, permessi X11 e container.
Richiede Docker installato sulla macchina remota e un display grafico raggiungibile.

**Soluzione 2 — SSH con X11 forwarding:**

Riconnettiti con:

```bash
ssh -X utente@nomehost
java -jar target/Rubrica.jar
```

**Soluzione 3 — Display locale già attivo sulla macchina remota:**

Se sulla macchina remota c'è una sessione grafica attiva (es. GNOME/KDE), esporta
la variabile corretta. Scopri il display con `echo $DISPLAY` da un terminale **del
desktop grafico** (non SSH), poi:

```bash
export DISPLAY=:0    # sostituisci con il valore trovato sopra
java -jar target/Rubrica.jar
```

> `export DISPLAY=:0` non funziona se non c'è un server X11 effettivamente in ascolto
> su quel display. Non basta impostare la variabile: serve un display reale.

---

## Compilare da sorgente

### Prerequisiti
- JDK 21
- Maven 3.8.x

### Con lo script `build.sh`

```bash
# Rende lo script eseguibile (una volta sola)
chmod +x build.sh

./build.sh            # compila → produce target/Rubrica.jar
./build.sh test       # esegue tutti i test automatici
./build.sh run        # compila e avvia l'applicazione
./build.sh clean      # rimuove i file compilati
./build.sh package    # crea il pacchetto di consegna (consegna.zip)
```

### Con Maven direttamente

```bash
# Compila e produce target/Rubrica.jar
mvn package -DskipTests

# Avvia
java -jar target/Rubrica.jar
```

---

## Funzionamento dell'interfaccia

### Finestra principale

All'avvio viene mostrata la finestra principale con una tabella che elenca
tutti i contatti salvati. Le colonne visibili sono: **Nome**, **Cognome**, **Telefono**.

In basso sono presenti tre pulsanti:

| Pulsante | Comportamento |
|----------|---------------|
| **Nuovo** | Apre la finestra editor con tutti i campi vuoti |
| **Modifica** | Richiede che sia selezionata una riga nella tabella. Se nessuna riga è selezionata mostra un avviso. Altrimenti apre la finestra editor con i campi precompilati con i dati del contatto selezionato. |
| **Elimina** | Richiede che sia selezionata una riga nella tabella. Se nessuna riga è selezionata mostra un avviso. Altrimenti chiede conferma con il messaggio `"Eliminare la persona COGNOME Nome?"`. Premendo **Sì** il contatto viene rimosso dalla lista e la tabella viene aggiornata. Premendo **No** non accade nulla. |

### Finestra editor persona

Contiene un campo di testo (JTextField) per ciascun dato del contatto:
**Nome**, **Cognome**, **Indirizzo**, **Telefono**, **Età**.

| Pulsante  | Comportamento |
|-----------|---------------|
| **Salva** | Valida i dati inseriti. Se la validazione fallisce mostra il messaggio di errore e la finestra rimane aperta per correggere i dati. Se i dati sono validi salva il contatto, aggiorna la tabella e chiude la finestra. |
| **Annulla** | Chiude la finestra senza salvare alcuna modifica. |

### Regole di validazione

| Campo          | Regola                                                              |
|----------------|---------------------------------------------------------------------|
| Nome / Cognome | Non vuoto, massimo 100 caratteri                                    |
| Telefono       | Solo cifre; sono ammessi `+`, `-` e spazi come separatori; lunghezza 5–15 cifre dopo normalizzazione |
| Età            | Numero intero compreso tra 0 e 120                                  |

---

## Persistenza — file `informazioni.txt`

### Dove si trova il file

Il percorso è **relativo alla directory di lavoro** da cui viene eseguito il JAR
(valore di `user.dir` al momento dell'avvio), configurabile in `app.properties`
tramite la chiave `data.file.path`.

| Modalità di avvio | Dove viene creato `informazioni.txt` |
|-------------------|--------------------------------------|
| `java -jar target/Rubrica.jar` da `/home/utente/test-java` | `/home/utente/test-java/informazioni.txt` |
| `java -jar Rubrica.jar` da `~/Desktop` | `~/Desktop/informazioni.txt` |
| Doppio clic su `Rubrica.jar` | stessa cartella del JAR |
| `./run.sh` (Docker, modalità FILE) | **volume Docker `rubrica-data`** — non visibile nel filesystem dell'host; usa `./run.sh --logs` o `docker volume inspect rubrica-data` per ispezionarlo |
| `./run.sh --db` (Docker, modalità DB) | tabella `persone` nel container MySQL — nessun file su disco |

> Per cambiare il percorso senza ricompilare, modifica `data.file.path` in
> `src/main/resources/app.properties` (o crea un `app.properties` nella stessa
> cartella del JAR che sovrascrive quello incluso):
> ```properties
> data.file.path=/home/utente/rubrica/informazioni.txt
> ```

### Formato

Una riga per contatto, campi separati da `;`:

```
Steve;Jobs;via Cupertino 13;0612344;56
Bill;Gates;via Redmond 10;06688989;60
Babbo;Natale;via del Polo Nord;00000111;99
```

### Comportamento

- **All'avvio**: il file viene letto automaticamente e i contatti compaiono in tabella.  
  Se il file non esiste non viene generato alcun errore: la tabella si presenta vuota.
- **Ad ogni salvataggio**: il file viene riscritto integralmente con tutti i contatti presenti.
- **Il file non viene mai creato** se la validazione di un contatto fallisce.

---

## Test automatici

I test coprono tutto il flusso applicativo senza richiedere interazione con la GUI.

```bash
mvn verify
```

Output atteso:

```
Tests run: 46, Failures: 0, Errors: 0, Skipped: 0   ← test unitari
Tests run:  7, Failures: 0, Errors: 0, Skipped: 0   ← test di sistema
BUILD SUCCESS
```

### Solo test unitari (più rapido)

```bash
mvn test
```

### Test in ambiente senza display (CI/server)

```bash
mvn verify -Pheadless
```

### Casi di test coperti automaticamente

I seguenti casi corrispondono direttamente ai casi di test richiesti nel documento di requisiti:

| Caso requisiti | ID test | Descrizione |
|----------------|---------|-------------|
| Caso 1 | TC-01 | Aggiungi persona → compare nella lista |
| Caso 3 | TC-03 | Elimina elemento centrale → lista coerente |
| Caso 4 | TC-04 | Dati persistono tra due istanze separate del servizio |
| Caso 5 | TC-05 | Contenuto di `informazioni.txt` nel formato corretto con separatore `;` |
| Caso 4 (avvio) | TC-08 | Avvio senza `informazioni.txt` → nessun errore, lista vuota |
| Validazione | TV-01 | Nome vuoto → eccezione di validazione, file non creato |

### Casi di test da eseguire manualmente sull'interfaccia

Questi casi richiedono interazione con la GUI e non sono automatizzabili senza display:

**Caso 1** — Aggiunta e verifica in tabella  
Avviare il programma → clic **Nuovo** → inserire i dati → **Salva** → verificare che il contatto compaia nella tabella.

**Caso 2** — Modifica con dati precompilati  
Aggiungere un contatto → selezionarlo in tabella → clic **Modifica** → verificare che i campi dell'editor siano precompilati con i dati corretti.

**Caso 3** — Eliminazione e modifica con verifica coerenza  
Aggiungere 3 contatti → eliminare quello centrale → modificare l'ultimo →
verificare che la tabella rifletta le modifiche → aprire ciascun contatto con **Modifica** e verificare la coerenza dei dati.

**Caso 4** — Persistenza tra sessioni  
Aggiungere 1 contatto → chiudere il programma → riaprirlo → verificare che il contatto sia presente sia in tabella che nell'editor.  
Aggiungere altri 2 contatti → chiudere e riaprire → verificare che tutti e 3 i contatti siano presenti e corretti.

**Caso 5** — Verifica contenuto file  
Dopo aver aggiunto contatti, aprire `informazioni.txt` con un editor di testo e verificare che ogni riga rispetti il formato `nome;cognome;indirizzo;telefono;eta`.

**Caso 6** — Test su computer diverso  
Copiare `Rubrica.jar` su un altro computer con JVM installata.  
Avviare con doppio clic o `java -jar Rubrica.jar` e ripetere i casi precedenti.

---

## Pacchetto di consegna

### Versione base

```bash
./build.sh package
```

Produce `consegna.zip` (e `consegna` senza estensione per l'invio via email) contenente:

```
Rubrica.jar
```

> Le caselle di posta bloccano gli allegati `.zip`. Inviare il file rinominato
> `consegna` (senza estensione) e comunicare al destinatario di aggiungere `.zip`
> prima di decomprimerlo.

**Istruzioni per chi riceve il pacchetto base:**

1. Rinominare `consegna` in `consegna.zip` e decomprimere.
2. Assicurarsi che Java sia installato (`java -version`).
3. Doppio clic su `Rubrica.jar` oppure `java -jar Rubrica.jar`.

### Versione con MySQL — EX-05

```bash
./build.sh package
```

Se il file `credenziali_database.properties` è presente nella cartella del progetto,
viene incluso automaticamente nel pacchetto insieme a `schema_database.sql`.

Contenuto del pacchetto EX-05:

```
Rubrica.jar
schema_database.sql               istruzioni SQL per creare il database
credenziali_database.properties   credenziali da personalizzare
```

**Istruzioni per chi riceve il pacchetto EX-05:**

1. Rinominare `consegna` in `consegna.zip` e decomprimere.
2. Aprire `credenziali_database.properties` e inserire le credenziali del proprio MySQL:
   ```properties
   db.host=localhost
   db.port=3306
   db.name=rubrica
   db.user=TUO_UTENTE
   db.password=TUA_PASSWORD
   ```
3. Costruire il database eseguendo lo script SQL:
   ```bash
   mysql -u TUO_UTENTE -p < schema_database.sql
   ```
4. Avviare `Rubrica.jar`.

---

## Evoluzioni extra implementabili

| ID    | Descrizione |
|-------|-------------|
| EX-01 | Persistenza multi-file: un file per contatto nella cartella `informazioni/` |
| EX-02 | Login: finestra di autenticazione all'avvio con username e password |
| EX-03 | JToolBar: pulsanti spostati in una barra degli strumenti con icone |
| EX-04 | Repository su GitHub o BitBucket per condivisione open-source |
| EX-05 | Persistenza su database MySQL tramite JDBC |

L'architettura a layer (interfaccia `PersonaRepository` + `RepositoryFactory`) è
progettata per rendere l'aggiunta di queste funzionalità indipendente dal resto del codice.

---

## Le due modalità di persistenza

Il programma supporta due implementazioni dello strato di persistenza,
selezionabili **senza ricompilare il codice**:

| Modalità | Dove vengono salvati i dati | Quando usarla |
|----------|-----------------------------|---------------|
| **FILE** _(default)_ | `./data/informazioni.txt` (leggibile sull'host) | Consegna base, uso normale, test |
| **DATABASE** (EX-05) | Tabella `persone` in MySQL 8 | Evoluzione extra con JDBC |

La selezione avviene tramite la variabile `PERSISTENCE_MODE` nel file `.env`
oppure, per l'avvio senza Docker, tramite `persistence.type` in `app.properties`.
L'intera logica di scambio è incapsulata in `RepositoryFactory`.

---

### Come passare dalla modalità FILE alla modalità DATABASE

#### Con Docker (modo raccomandato)

1. Copia il template se non esiste ancora:
   ```bash
   cp .env.example .env
   ```

2. Apri `.env` e cambia la riga `PERSISTENCE_MODE`:
   ```dotenv
   # PRIMA:
   PERSISTENCE_MODE=file

   # DOPO:
   PERSISTENCE_MODE=db
   ```

3. Personalizza le credenziali MySQL nello stesso `.env` (quelle di default
   funzionano già con il container Docker interno):
   ```dotenv
   DB_NAME=rubrica
   DB_USER=rubrica_user
   DB_PASSWORD=rubrica_pass
   DB_ROOT_PASSWORD=rootpassword
   ```

4. Avvia con:
   ```bash
   ./run.sh --db
   ```
   MySQL viene creato e inizializzato automaticamente da `docker/init.sql`.
   Al primo avvio attendere ~20 secondi per l'healthcheck del database.

#### Senza Docker (JAR locale)

1. Modifica `src/main/resources/app.properties`:
   ```properties
   persistence.type=db
   ```

2. Crea `credenziali_database.properties` nella stessa cartella del JAR:
   ```properties
   db.host=localhost
   db.port=3306
   db.name=rubrica
   db.user=TUO_UTENTE
   db.password=TUA_PASSWORD
   ```

3. Crea il database sul tuo MySQL:
   ```bash
   mysql -u TUO_UTENTE -p < docker/init.sql
   ```

4. Avvia:
   ```bash
   java -jar Rubrica.jar
   ```

---

### Come tornare alla modalità FILE

In `.env` (Docker):
```dotenv
PERSISTENCE_MODE=file
```

In `app.properties` (JAR locale):
```properties
persistence.type=file
data.file.path=data/informazioni.txt
```

I dati in `./data/informazioni.txt` vengono ricreati automaticamente al primo salvataggio.
Le credenziali DB non vengono lette e possono essere lasciate invariate.

---

## Avvio con Docker

Docker risolve il problema dell'ambiente: non serve JDK installato e il programma
funziona su qualsiasi macchina Linux con un display grafico.

> **Prerequisiti:** Docker Engine 20.x, docker-compose 1.29.x, desktop Linux (o SSH con `-X`).

### Modalità FILE — persistenza su file (default)

```bash
./run.sh
```

Lo script si occupa automaticamente di:
- verificare che `DISPLAY` sia impostato e dare un messaggio d'errore chiaro se mancante
- eseguire `xhost +local:docker` per il forwarding X11
- costruire l'immagine (solo la prima volta, ~2 min) e avviare il container

I dati (`informazioni.txt`) vengono salvati nel volume Docker `rubrica-data`
e sopravvivono al riavvio del container. `app.properties` nel container
è impostato su `persistence.type=file`.

### Modalità DATABASE — con MySQL (EX-05)

```bash
./run.sh --db
```

Avvia **due** container:
- `rubrica-app` — l'applicazione con `persistence.type=db`
- `rubrica-mysql` — MySQL 8.0 con lo schema già inizializzato da `docker/init.sql`

Al primo avvio attendere ~20 secondi: lo script aspetta che MySQL sia `healthy`
prima di aprire la GUI. La connessione MySQL è esposta sulla porta **3307**
dell'host per evitare conflitti con eventuali MySQL locali sulla 3306.

> **Passare tra le due modalità con Docker** significa solo cambiare comando:
> - Modalità file → `./run.sh`
> - Modalità database → `./run.sh --db`
>
> Non occorre modificare nessun file: `run.sh --db` inietta nel container
> `persistence.type=db` tramite le variabili d'ambiente del `docker-compose.db.yml`.

### Altri comandi Docker

| Comando | Effetto |
|---------|---------|
| `./run.sh --stop` | Ferma i container senza cancellare i dati |
| `./run.sh --reset` | Ferma e cancella container **e volumi** (tutti i dati vengono persi) |
| `./run.sh --logs` | Mostra gli ultimi log dell'applicazione |
| `./run.sh --help` | Mostra la guida |

### Se la finestra non compare

| Problema | Causa | Soluzione |
|----------|-------|-----------|
| `No X11 DISPLAY variable` | Terminale senza display grafico | Aprire un terminale dal desktop grafico o usare `ssh -X` |
| Finestra non appare ma nessun errore | `xhost` non autorizzato | Eseguire `xhost +local:docker` manualmente |
| `Cannot connect to X server` | Socket `/tmp/.X11-unix` non accessibile | Verificare che il desktop sia avviato e riprovare |

### Nota: avvio locale senza Docker

Se JDK 21 è installato, il JAR si trova in `target/` dopo la compilazione:

```bash
mvn package -DskipTests      # compila
java -jar target/Rubrica.jar # esegui
```

Oppure usare `./build.sh run` che automatizza entrambi i passi.

---

## Struttura del progetto

```
Rubrica/
├── src/
│   ├── main/java/rubrica/
│   │   ├── Main.java
│   │   ├── config/        RepositoryFactory — sceglie l'implementazione da app.properties
│   │   ├── exception/     ValidationException, ContactNotFoundException, PersistenceException
│   │   ├── logging/       Chain of Responsibility (RequestLogging → Validation → Outcome/Error)
│   │   ├── model/         Persona
│   │   ├── repository/    PersonaRepository (interfaccia), FilePersonaRepository
│   │   ├── service/       PersonaService — validazione e orchestrazione
│   │   └── view/          MainWindow, EditorPersonaWindow
│   ├── main/resources/
│   │   └── app.properties persistence.type=file, data.file.path=informazioni.txt
│   └── test/java/rubrica/ test unitari (Mockito), test di sistema (JUnit5 + TempDir)
├── docker/
│   └── init.sql           schema MySQL per EX-05
├── build.sh               script di build, test, packaging
├── run.sh                 avvio Docker con X11 (modalità file e db)
├── Dockerfile             build multi-stage Maven + JRE slim
├── docker-compose.yml     servizio app (modalità file, default)
├── docker-compose.db.yml  override per modalità database (EX-05)
└── pom.xml
```

---

## Diagrammi UML

> **Legenda**
>
> | Colore | Significato |
> |--------|-------------|
> | ⬜ Bianco / grigio | Elemento richiesto da `Requisiti Progetto Rubrica` |
> | 🔵 **Blu** | Aggiunta architetturale oltre i requisiti minimi del documento |

---

### Navigation Diagram

Cliccare un nodo per navigare alla sezione corrispondente.

```mermaid
flowchart LR
    NAV(["Diagrammi UML"])
    RT["Tabelle Requisiti"]
    UC["Use Case"]
    PG["Package Graph"]
    CD["Class Diagram"]
    SD["Sequence Diagrams"]
    DEP["Deployment"]

    NAV --> RT
    NAV --> UC
    NAV --> PG
    NAV --> CD
    NAV --> SD
    NAV --> DEP

    click RT "#tabelle-requisiti"
    click UC "#use-case"
    click PG "#package-graph"
    click CD "#class-diagram"
    click SD "#sequence-diagrams"
    click DEP "#deployment"

    style NAV fill:#333,color:#fff,stroke:#222
```

---

### Tabelle Requisiti

#### Sistema

| ID | Requisito | Fonte | Implementazione |
|----|-----------|-------|-----------------|
| RS-01 | Gestione contatti: creazione, modifica, eliminazione | DocumentoRequisiti | `PersonaService`, `MainWindow` |
| RS-02 | GUI Swing: `JTable` con nome/cognome/telefono, 3 pulsanti | DocumentoRequisiti | `MainWindow` |
| RS-03 | Finestra editor con campi per tutti gli attributi di `Persona` | DocumentoRequisiti | `EditorPersonaWindow` |
| RS-04 | Persistenza su file `informazioni.txt` (caricamento avvio, salvataggio ad ogni modifica) | DocumentoRequisiti | `FilePersonaRepository` |
| RS-05 | JAR eseguibile `Rubrica.jar` (doppio clic) | DocumentoRequisiti | `pom.xml` (jar-plugin) |
| **RS-06** | **Validazione input con messaggi d'errore specifici per campo** | **Aggiunto** | `NameValidator`, `PhoneValidator`, `AgeValidator` |
| **RS-07** | **Architettura a layer con separazione Model / Repository / Service / View** | **Aggiunto** | Pattern Repository + DI |
| **RS-08** | **Logging trasversale delle operazioni** | **Aggiunto** | Chain of Responsibility |
| **RS-09** | **Suite di test automatici (53 test)** | **Aggiunto** | JUnit 5, Mockito |
| **RS-10** | **Build e packaging riproducibili** | **Aggiunto** | Maven, `build.sh`, Docker |

#### Modulo

| Modulo | Classi principali | Fonte |
|--------|-------------------|-------|
| `model` | `Persona` | DocumentoRequisiti |
| `view` | `MainWindow`, `EditorPersonaWindow` | DocumentoRequisiti |
| `main` | `Main` | DocumentoRequisiti |
| **`exception`** | **`ValidationException`, `ContactNotFoundException`, `PersistenceException`** | **Aggiunto** |
| **`validation`** | **`NameValidator`, `PhoneValidator`, `AgeValidator`** | **Aggiunto** |
| **`repository`** | **`PersonaRepository` (interfaccia), `FilePersonaRepository`** | **Aggiunto** |
| **`config`** | **`RepositoryFactory`**, `app.properties` | **Aggiunto** |
| **`service`** | **`PersonaService`** | **Aggiunto** |
| **`logging`** | **`LogEvent`, `LoggingHandler` + 4 handler concreti** | **Aggiunto** |

#### Unità

| ID | Classe | Modulo | Fonte |
|----|--------|--------|-------|
| UNIT-001 | `Persona` | model | DocumentoRequisiti |
| UNIT-014 | `MainWindow` | view | DocumentoRequisiti |
| UNIT-015 | `EditorPersonaWindow` | view | DocumentoRequisiti |
| UNIT-025 | `Main` | main | DocumentoRequisiti |
| **UNIT-002** | **`ValidationException`** | **exception** | **Aggiunto** |
| **UNIT-003** | **`ContactNotFoundException`** | **exception** | **Aggiunto** |
| **UNIT-004** | **`PersistenceException`** | **exception** | **Aggiunto** |
| **UNIT-008** | **`NameValidator`** | **validation** | **Aggiunto** |
| **UNIT-009** | **`PhoneValidator`** | **validation** | **Aggiunto** |
| **UNIT-010** | **`AgeValidator`** | **validation** | **Aggiunto** |
| **UNIT-011** | **`PersonaRepository`** | **repository** | **Aggiunto** |
| **UNIT-012** | **`FilePersonaRepository`** | **repository** | **Aggiunto** |
| **UNIT-016** | **`PersonaService`** | **service** | **Aggiunto** |
| **UNIT-017** | **`RepositoryFactory`** | **config** | **Aggiunto** |
| **UNIT-019** | **`LogEvent`** | **logging** | **Aggiunto** |
| **UNIT-018** | **`LoggingHandler`** | **logging** | **Aggiunto** |
| **UNIT-020–023** | **4 handler concreti** | **logging** | **Aggiunto** |

---

### Use Case

```mermaid
flowchart LR
    U(["Utente"])

    UC1["UC-01: Visualizza contatti"]
    UC2["UC-02: Aggiungi contatto"]
    UC3["UC-03: Modifica contatto"]
    UC4["UC-04: Elimina contatto"]
    UC5["UC-05: Valida dati"]
    UC6["UC-06: Carica contatti all'avvio"]
    UC7["UC-07: Salva su file"]
    UC8["UC-08: Log operazione"]
    UC9["UC-09: Autenticazione (EX-02)"]

    U --> UC1
    U --> UC2
    U --> UC3
    U --> UC4
    U --> UC6

    UC2 -. "include" .-> UC5
    UC3 -. "include" .-> UC5
    UC2 -. "include" .-> UC7
    UC3 -. "include" .-> UC7
    UC4 -. "include" .-> UC7
    UC2 -. "include" .-> UC8
    UC3 -. "include" .-> UC8
    UC4 -. "include" .-> UC8
    UC9 -. "extend" .-> UC1

    style UC5 fill:#1e6bb8,color:#fff,stroke:#1565C0
    style UC8 fill:#1e6bb8,color:#fff,stroke:#1565C0
    style UC9 fill:#1e6bb8,color:#fff,stroke:#1565C0
```

---

### Package Graph

```mermaid
graph TD
    subgraph VIEW["view"]
        MW["MainWindow"]
        EPW["EditorPersonaWindow"]
    end

    subgraph SVC["service ★"]
        PS["PersonaService"]
    end

    subgraph REPO["repository ★"]
        PR["PersonaRepository (interface)"]
        FPR["FilePersonaRepository"]
    end

    subgraph VAL["validation ★"]
        NV["NameValidator"]
        PV["PhoneValidator"]
        AV["AgeValidator"]
    end

    subgraph MODEL["model"]
        P["Persona"]
    end

    subgraph EXC["exception ★"]
        VE["ValidationException"]
        CNF["ContactNotFoundException"]
        PE["PersistenceException"]
    end

    subgraph LOG["logging ★"]
        LE["LogEvent"]
        LH["LoggingHandler (abstract)"]
        RLH["RequestLoggingHandler"]
        VLH["ValidationLoggingHandler"]
        OLH["OutcomeLoggingHandler"]
        ELH["ErrorLoggingHandler"]
    end

    subgraph CFG["config ★"]
        RF["RepositoryFactory"]
    end

    subgraph MAIN["main"]
        M["Main"]
    end

    VIEW --> SVC
    SVC --> REPO
    SVC --> VAL
    SVC --> EXC
    SVC --> LOG
    REPO --> MODEL
    REPO --> EXC
    CFG --> REPO
    MAIN --> SVC
    MAIN --> CFG

    style SVC fill:#1e6bb8,color:#fff,stroke:#1565C0
    style REPO fill:#1e6bb8,color:#fff,stroke:#1565C0
    style VAL fill:#1e6bb8,color:#fff,stroke:#1565C0
    style EXC fill:#1e6bb8,color:#fff,stroke:#1565C0
    style LOG fill:#1e6bb8,color:#fff,stroke:#1565C0
    style CFG fill:#1e6bb8,color:#fff,stroke:#1565C0
```

---

### Class Diagram

```mermaid
classDiagram
    classDef req   fill:#f0f0f0,color:#333,stroke:#999
    classDef added fill:#1e6bb8,color:#fff,stroke:#1565C0

    class Persona {
        +String nome
        +String cognome
        +String indirizzo
        +String telefono
        +int eta
        +toString() String
    }

    class MainWindow {
        -PersonaService service
        -DefaultTableModel tableModel
    }

    class EditorPersonaWindow {
        -PersonaService service
        -Persona personaOriginale
        -int indice
    }

    class Main {
        +main(String[])$
    }

    class PersonaService {
        -PersonaRepository repository
        +aggiungi(Persona)
        +aggiorna(int, Persona)
        +elimina(int)
        +getAll() List~Persona~
        +caricaDaFile()
    }

    class PersonaRepository {
        <<interface>>
        +add(Persona)
        +update(int, Persona)
        +delete(int)
        +findAll() List~Persona~
        +saveAll(List~Persona~)
        +loadAll() List~Persona~
    }

    class FilePersonaRepository {
        -String filePath
        -List~Persona~ persone
    }

    class RepositoryFactory {
        +createPersonaRepository()$ PersonaRepository
    }

    class ValidationException
    class ContactNotFoundException
    class PersistenceException

    class NameValidator {
        +validate(String, String)
    }
    class PhoneValidator {
        +validate(String)
    }
    class AgeValidator {
        +validate(int)
    }

    class LoggingHandler {
        <<abstract>>
        +handle(LogEvent)*
        +setNext(LoggingHandler) LoggingHandler
        #propagate(LogEvent)
    }

    class LogEvent {
        +String operazione
        +String esito
        +String messaggio
        +long timestamp
    }

    PersonaRepository <|.. FilePersonaRepository
    ValidationException --|> RuntimeException
    ContactNotFoundException --|> RuntimeException
    PersistenceException --|> RuntimeException
    LoggingHandler <|-- RequestLoggingHandler
    LoggingHandler <|-- ValidationLoggingHandler
    LoggingHandler <|-- OutcomeLoggingHandler
    LoggingHandler <|-- ErrorLoggingHandler

    PersonaService --> PersonaRepository
    PersonaService --> NameValidator
    PersonaService --> PhoneValidator
    PersonaService --> AgeValidator
    PersonaService --> LoggingHandler
    MainWindow --> PersonaService
    EditorPersonaWindow --> PersonaService
    RepositoryFactory --> PersonaRepository
    PersonaRepository ..> Persona

    class Persona req
    class MainWindow req
    class EditorPersonaWindow req
    class Main req
    class PersonaService added
    class PersonaRepository added
    class FilePersonaRepository added
    class RepositoryFactory added
    class ValidationException added
    class ContactNotFoundException added
    class PersistenceException added
    class NameValidator added
    class PhoneValidator added
    class AgeValidator added
    class LoggingHandler added
    class LogEvent added
```

---

### Sequence Diagrams

#### Aggiunta contatto — percorso valido

```mermaid
sequenceDiagram
    actor U as Utente
    participant MW as MainWindow
    participant EPW as EditorPersonaWindow
    participant SVC as PersonaService ★
    participant VAL as Validator ★
    participant REPO as FilePersonaRepository ★
    participant FILE as informazioni.txt

    U->>MW: clic "Nuovo"
    MW->>EPW: apri (campi vuoti)
    U->>EPW: compila i campi e clic "Salva"
    EPW->>SVC: aggiungi(persona)

    rect rgb(30, 107, 184)
        Note over SVC,VAL: layer di validazione (aggiunto)
        SVC->>VAL: nameValidator.validate(nome)
        VAL-->>SVC: OK
        SVC->>VAL: phoneValidator.validate(telefono)
        VAL-->>SVC: OK
        SVC->>VAL: ageValidator.validate(eta)
        VAL-->>SVC: OK
    end

    SVC->>REPO: add(persona)
    SVC->>REPO: saveAll(getAll())
    REPO->>FILE: riscrive informazioni.txt
    FILE-->>REPO: OK
    REPO-->>SVC: OK
    SVC-->>EPW: OK
    EPW->>EPW: dispose()
    MW->>MW: aggiornaTabellaCompleta()
```

#### Aggiunta contatto — validazione fallisce

```mermaid
sequenceDiagram
    actor U as Utente
    participant EPW as EditorPersonaWindow
    participant SVC as PersonaService ★
    participant VAL as Validator ★
    participant REPO as FilePersonaRepository ★

    U->>EPW: clic "Salva" (nome vuoto)
    EPW->>SVC: aggiungi(persona)

    rect rgb(30, 107, 184)
        Note over SVC,VAL: ValidationException blocca tutto (aggiunto)
        SVC->>VAL: nameValidator.validate("")
        VAL--xSVC: ValidationException
        Note over SVC,REPO: repository NON viene mai chiamato
    end

    SVC--xEPW: ValidationException
    EPW->>U: JOptionPane errore (finestra rimane aperta)
    Note over REPO: informazioni.txt non viene toccato
```

#### Eliminazione contatto

```mermaid
sequenceDiagram
    actor U as Utente
    participant MW as MainWindow
    participant SVC as PersonaService ★
    participant REPO as FilePersonaRepository ★
    participant FILE as informazioni.txt

    U->>MW: seleziona riga e clic "Elimina"
    MW->>U: JOptionPane "Eliminare la persona COGNOME Nome?"
    U->>MW: conferma SI
    MW->>SVC: elimina(indice)
    SVC->>REPO: delete(indice)
    SVC->>REPO: saveAll(getAll())
    REPO->>FILE: riscrive informazioni.txt
    FILE-->>REPO: OK
    REPO-->>SVC: OK
    SVC-->>MW: OK
    MW->>MW: aggiornaTabellaCompleta()
```

---

### Deployment

```mermaid
graph TD
    subgraph LOCAL["Esecuzione locale (consegna base)"]
        JVM["JVM 21"]
        JAR["Rubrica.jar"]
        TXT["informazioni.txt"]
        JVM --> JAR
        JAR <--> TXT
    end

    subgraph DOCKER["Docker — modalità avanzata ★"]
        subgraph APP_C["Container rubrica-app ★"]
            JVM_D["JVM 21 slim"]
            JAR_D["Rubrica.jar"]
            VOL["Volume rubrica-data"]
            X11["X11 socket"]
            JVM_D --> JAR_D
            JAR_D <--> VOL
            JAR_D --> X11
        end
        subgraph DB_C["Container rubrica-mysql ★  (EX-05)"]
            MYSQL["MySQL 8.0"]
            DBVOL["Volume rubrica-mysql-data"]
            MYSQL <--> DBVOL
        end
        APP_C -- "JDBC :3307" --> DB_C
    end

    subgraph HOST["Host (schermo utente)"]
        DISPLAY["Display X11"]
    end

    X11 --> DISPLAY

    style DOCKER fill:#1e6bb8,color:#fff,stroke:#1565C0
    style APP_C  fill:#2471a3,color:#fff,stroke:#1565C0
    style DB_C   fill:#2471a3,color:#fff,stroke:#1565C0
```
