# Batteri

L'obiettivo di ogni gruppo è creare un batterio capace di sopravvivere sul campo e raggiungere il cibo prima degli avversari. Ogni strategia è una classe che estende `main.Batterio`.

## Requisiti e avvio

Il progetto richiede un JDK 25 e usa JavaFX 25 con Maven. È incluso Maven Wrapper: non serve installare Maven; al primo avvio scarica Maven 3.9.16 e, se necessario, le dipendenze nella cache dell'utente. È necessaria una connessione Internet per il primo avvio.

### IntelliJ IDEA

Aprire in IntelliJ la cartella che contiene `pom.xml` e importare il progetto Maven. Per avviare l'arena si può eseguire `main.mainForm`.

`mainForm` è il punto di ingresso standard; la finestra JavaFX viene avviata da `BatteriApplication`.
La configurazione del modulo JavaFX è in `src/module-info.java` e non va modificata per aggiungere batteri: le classi degli studenti restano nel package `children`.

### VS Code e riga di comando su Linux

Installare un JDK 25 e impostare `JAVA_HOME` nel terminale da cui si avvia VS Code o si eseguono i comandi:

```bash
export JAVA_HOME="/percorso/al/jdk-25"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
```

Aprire in VS Code la cartella del progetto e installare l'estensione consigliata **Extension Pack for Java**. Dopo l'import Maven, usare la configurazione **Batteri (JavaFX)** nella vista Run and Debug. Per compilare o avviare dal terminale integrato o da una shell:

```bash
./mvnw clean package
./mvnw javafx:run
```

Gli stessi comandi funzionano anche da riga di comando senza VS Code; Maven Wrapper scarica Maven nella cache dell'utente. Se VS Code non rileva il JDK, selezionare JDK 25 con il comando **Java: Configure Java Runtime**.

### Windows PowerShell

Installare un JDK 25 e impostare `JAVA_HOME` al percorso della sua cartella principale (non alla sottocartella `bin`):

```powershell
$env:JAVA_HOME = 'C:\percorso\al\jdk-25'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
.\mvnw.cmd clean package
.\mvnw.cmd javafx:run
```

In VS Code aprire la cartella del progetto e usare la stessa configurazione **Batteri (JavaFX)**.

Le classi degli studenti vanno nel package `children` sotto `src/children`. L'arena carica le classi concrete compilate che trova direttamente in quel package; ogni classe deve avere un costruttore pubblico senza argomenti.

## Regole

- Ogni batterio esegue `move()` a ogni aggiornamento della simulazione. La salute diminuisce in base allo spostamento e all'età; mangiare cibo aumenta la salute.
- La salute e i cicli trascorsi determinano quando un batterio può riprodursi. I cloni iniziano con nuovi valori di età, salute e cicli riproduttivi.
- La gara usa la distribuzione `SQUARE`; l'arena genera altro cibo durante la simulazione.
- Un'eccezione lanciata da `move()` uccide il batterio che l'ha generata.

Prima dell'avvio l'arena crea 100 esemplari temporanei per tipo e misura una chiamata a `run()` per ciascuno, che include `move()` e il lavoro comune di `Batterio`. Mostra in console la media, il massimo e un'indicazione `OK`/`KO` rispetto alla soglia media di 4000 ns. È una stima indicativa, sensibile alla JVM, alla macchina e allo stato del batterio: non è una sandbox, non interrompe codice lento e non esclude automaticamente una classe in base al tempo. Un metodo molto lento o infinito può bloccare anche questa fase preliminare; la valutazione della strategia e del rispetto del limite resta quindi manuale. Gli esemplari usati per la misura non fanno parte della popolazione iniziale, anche se eventuali effetti su campi `static` definiti dagli studenti non possono essere isolati.

## Vittoria

La simulazione si arresta quando, in una gara iniziata con più tipi, ne rimane uno solo, oppure quando non sopravvive nessun batterio. Con un solo tipo iniziale si può usare Stop per terminare la simulazione. Se la gara viene fermata manualmente, il vincitore è il tipo con più esemplari ancora vivi.

## Metodi da implementare

Il metodo principale è `move()`: qui si definisce la strategia per cercare e raggiungere il cibo.

```java
package children;

import main.Batterio;

public class MioBatterio extends Batterio {
    @Override
    protected void move() {
        // Strategia di movimento
    }
}
```

Costruttore e `clone()` sono facoltativi e possono essere ridefiniti per personalizzare la strategia. `children.Dumb` è un esempio minimale. Per informazioni sul campo e sullo stato del batterio si possono consultare le API di `main.Batterio`, `main.Food` e `main.mainForm`; quest'ultima mantiene il metodo statico `getNumeroBatteriIniziali()`.

Per la gara si dovrebbero modificare le classi del proprio package `children`, non le regole comuni dell'arena.
