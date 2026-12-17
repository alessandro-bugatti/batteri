package main;

import javafx.application.Application;

/**
 * Punto di ingresso separato dall'applicazione JavaFX per l'avvio da IntelliJ.
 */
public class mainForm {

    public static int getNumeroBatteriIniziali() {
        return BatteriApplication.getNumeroBatteriIniziali();
    }

    public static void main(String[] args) {
        Application.launch(BatteriApplication.class, args);
    }
}
