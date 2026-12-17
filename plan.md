# Piano di intervento

## Obiettivo e vincoli

Rendere il progetto più chiaro e affidabile senza snaturare l'esercizio: gli studenti devono poter continuare a scrivere una classe semplice che estende `main.Batterio`, definisce `move()` e, se serve, personalizza costruttore e `clone()`. `Dumb` resta un esempio leggibile, non un modello da trasformare in codice più sofisticato.

La migrazione grafica deve sostituire Swing con JavaFX senza cambiare le regole del gioco. Il progetto viene sviluppato con IntelliJ e usa Maven: `pom.xml` nella root sarà la configurazione di build di riferimento. Preservare i settaggi esistenti in `.idea/`, non ricreare `nbproject/` e verificare se l'attuale `build.xml` è solo un residuo della configurazione NetBeans. Non introdurre librerie o tecniche avanzate non necessarie; verificare il livello Java prima di scegliere dipendenze e sintassi.

## Quadro iniziale (prima dell'implementazione)

- `Batterio` contiene lo stato e le regole comuni: movimento, consumo di cibo, salute, età, costo dello spostamento e riproduzione.
- `Food` fornisce il terreno e il cibo; l'avvio attuale usa la distribuzione `SQUARE`.
- `mainForm` è una finestra Swing. Usa timer con cadenze di 50 ms per la simulazione, 500 ms per il cibo e 1 s per i risultati, e carica le classi concrete dal package `children`.
- Prima della simulazione, `mainForm` effettua una misura preliminare del tempo richiesto dalle classi dei batteri, per individuare strategie eccessivamente costose. È una stima a secco, non un isolamento o un limite di CPU garantito.
- `Terrain.paintComponent()` non si limita a disegnare: esegue i batteri, rimuove i morti, crea i cloni e aggiorna i conteggi. La simulazione dipende quindi dal ridisegno.
- `readme.md` descrive il contratto per gli studenti e le regole della gara; `Progetto Batteri.md` contiene soprattutto istruzioni di lavoro con Git. Le impostazioni attuali di IntelliJ sono in `.idea/`; `nbproject/` è stato rimosso. È presente un `build.xml` legacy e al momento non c'è un `pom.xml` nella root.

## Fasi

1. **Consolidare regole, contratto didattico e controllo dei tempi.** Ricostruire il ciclo completo in `Batterio`, `Food` e `Terrain` e confrontarlo con README e commenti. Verificare in particolare bordi del terreno, costo del movimento, raccolta del cibo, condizioni di morte e riproduzione, conteggi e comportamento quando una specie si estingue. Esaminare in `mainForm` esattamente quali operazioni e quante volte vengono cronometrate, come viene usata la misura e quali sono le soglie. Una misura a secco può segnalare codice palesemente costoso, ma nello stesso processo Java non può garantire l'interruzione di un `move()` arbitrariamente lungo o infinito; non presentarla come sandbox o limite rigido. Valutare eventuali miglioramenti solo se riducono errori di stima senza aggiungere complessità sproporzionata, e documentare sia il comportamento sia i limiti. Distinguere inoltre le correzioni intenzionali per l'equità dai difetti accidentali; non cambiare una regola solo per uniformare lo stile.

2. **Correggere in modo mirato.** Correggere solo comportamenti errati o ambigui dopo averne stabilito l'effetto atteso. Se l'infrastruttura esistente lo consente, aggiungere verifiche focalizzate sulle singole regole corrette; non introdurre un framework solo per questa pulizia e non creare test automatici o benchmark per misurare le prestazioni della simulazione. Mantenere semplici e stabili i metodi e i dati che servono alle classi degli studenti, e conservare in `Dumb` un esempio essenziale.

3. **Separare simulazione e presentazione.** Estrarre da `Terrain.paintComponent()` un passo esplicito della simulazione: aggiornamento dei batteri, morti, nascite e conteggi. Il rendering dovrà solo mostrare lo stato corrente; ridisegnare la finestra non dovrà mai far avanzare il gioco. Conservare l'ordine e la frequenza degli aggiornamenti definiti dalle regole.

4. **Migrare l'interfaccia a JavaFX e Maven.** Aggiungere un `pom.xml` nella root e configurare JavaFX con dipendenze e modalità di avvio compatibili con la versione Java del progetto e con l'uso da IntelliJ. Non ripristinare file NetBeans né alterare `.idea/` senza necessità; verificare se `build.xml` è obsoleto e rimuoverlo o lasciarlo chiaramente fuori dal flusso di build solo dopo averne confermato l'uso. Sostituire finestra, pannelli, controlli, etichette e timer Swing con componenti JavaFX. Usare un singolo `Canvas` per il terreno, invece di creare un nodo grafico per ogni batterio: disegnare sfondo, cibo e batteri in un passaggio per fotogramma. Mantenere le dimensioni e la distribuzione attuali, i colori e i conteggi per tipo, i comandi Start/Stop e il caricamento delle classi in `children`.

5. **Preservare la fluidità.** Mantenere inizialmente l'esecuzione seriale sul thread grafico JavaFX, come avviene ora sul thread Swing, con cadenze equivalenti di 50/500/1000 ms. Evitare nodi per batterio e lavoro duplicato tra aggiornamento e disegno. Non predisporre benchmark o test automatici di prestazione: dopo la migrazione l'utente valuterà visivamente la fluidità con le popolazioni abituali. Se emergeranno rallentamenti, intervenire sul collo di bottiglia senza introdurre thread per ogni batterio o altre strutture complesse senza una motivazione concreta.

6. **Allineare la documentazione e verificare il risultato.** Aggiornare `readme.md` per riflettere regole confermate, avvio JavaFX/Maven, controllo preliminare dei tempi e relativi limiti; modificare `Progetto Batteri.md` solo se la migrazione rende obsolete le sue istruzioni. Verificare la build Maven e il funzionamento di avvio/arresto, cibo, statistiche e caricamento di più classi figlie. Lasciare la valutazione visiva della fluidità all'utente.

## Criteri di completamento

- Le classi degli studenti continuano a compilare e a interagire con le stesse regole documentate; `Dumb` resta un esempio semplice.
- La grafica non contiene più dipendenze Swing/AWT e il disegno non modifica lo stato della simulazione.
- Avvio, arresto, aggiornamento del cibo, statistiche e gestione delle nascite/morti restano coerenti.
- La build Maven e le eventuali verifiche mirate passano; non vengono aggiunti benchmark automatici per la simulazione e la fluidità viene valutata visivamente dall'utente, senza creare un nodo JavaFX per ogni batterio.
- Il controllo preliminare dei tempi è descritto correttamente come stima, con i suoi limiti, e non come garanzia di isolamento o di interruzione del codice studente.
- Codice e documentazione descrivono lo stesso comportamento.
