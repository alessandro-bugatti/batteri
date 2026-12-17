package main;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Finestra principale dell'arena.
 */
public class BatteriApplication extends Application {

    private static final int PANEL_WIDTH = 300;
    private static final int INITIAL_BACTERIA_PER_TYPE = 100;
    private static final long MAX_AVERAGE_RUN_TIME_NS = 4000;

    private LinkedList<Batterio> batteri;
    private final Map<String, Integer> numeroBatteri = new LinkedHashMap<>();
    private final Map<String, Color> coloreBatteri = new LinkedHashMap<>();
    private final Map<String, Label> values = new LinkedHashMap<>();
    private int numeroSpecieIniziali;
    private boolean finished;

    private Food food;
    private Terrain terrain;
    private Timeline timerUpdateSimulation;
    private Timeline timerUpdateFood;
    private Timeline timerUpdateResult;
    private Button btnStart;
    private Button btnStop;
    private Label status;
    private VBox valuesPanel;

    @Override
    public void start(Stage stage) throws IOException, URISyntaxException {
        food = new Food.Builder(1024, 640, Food.Distribution.SQUARE, 1000).build();
        Batterio.setFood(food);
        batteri = new LinkedList<>();
        inizializzaBatteri();

        terrain = new Terrain(batteri, Color.WHITE, numeroBatteri, coloreBatteri);
        terrain.render();

        btnStart = new Button("Start");
        btnStart.setMaxWidth(Double.MAX_VALUE);
        btnStart.setOnAction(event -> startSimulation());

        btnStop = new Button("Stop");
        btnStop.setMaxWidth(Double.MAX_VALUE);
        btnStop.setDisable(true);
        btnStop.setOnAction(event -> pauseSimulation());

        status = new Label("Pronto");
        Label title = new Label("Bacteria");
        valuesPanel = new VBox(4);
        ScrollPane valuesScrollPane = new ScrollPane(valuesPanel);
        valuesScrollPane.setFitToWidth(true);
        valuesScrollPane.setPrefHeight(520);

        VBox sidePanel = new VBox(10, title, btnStart, btnStop, status, new Separator(), valuesScrollPane);
        sidePanel.setPadding(new Insets(10));
        sidePanel.setPrefWidth(PANEL_WIDTH);

        BorderPane root = new BorderPane();
        root.setCenter(terrain);
        root.setRight(sidePanel);

        inizializzaTimer();
        updateResults();

        stage.setTitle("Bacteria");
        stage.setResizable(false);
        stage.setScene(new Scene(root, Food.getWidth() + PANEL_WIDTH, Food.getHeight()));
        stage.show();
    }

    private void inizializzaTimer() {
        timerUpdateSimulation = new Timeline(new KeyFrame(Duration.millis(50), event -> {
            terrain.advanceSimulation();
            terrain.render();
        }));
        timerUpdateSimulation.setCycleCount(Animation.INDEFINITE);

        timerUpdateFood = new Timeline(new KeyFrame(Duration.millis(500), event -> food.toggle()));
        timerUpdateFood.setCycleCount(Animation.INDEFINITE);

        timerUpdateResult = new Timeline(new KeyFrame(Duration.seconds(1), event -> updateResults()));
        timerUpdateResult.setCycleCount(Animation.INDEFINITE);
    }

    private void startSimulation() {
        if (finished) {
            return;
        }
        timerUpdateSimulation.playFromStart();
        timerUpdateFood.playFromStart();
        timerUpdateResult.playFromStart();
        btnStart.setDisable(true);
        btnStop.setDisable(false);
        status.setText("Simulazione in corso");
    }

    private void pauseSimulation() {
        timerUpdateSimulation.stop();
        timerUpdateFood.stop();
        timerUpdateResult.stop();
        btnStart.setDisable(finished);
        btnStop.setDisable(true);
        if (!finished) {
            status.setText("In pausa");
        }
    }

    private void updateResults() {
        int specieVive = 0;
        String vincitore = null;
        for (Map.Entry<String, Integer> entry : numeroBatteri.entrySet()) {
            String nome = entry.getKey();
            int numero = entry.getValue();
            Label value = values.get(nome);
            if (value == null) {
                value = new Label();
                value.setTextFill(coloreBatteri.get(nome));
                values.put(nome, value);
                valuesPanel.getChildren().add(value);
            }
            value.setText(nome + " " + numero);
            if (numero > 0) {
                specieVive++;
                vincitore = nome;
            }
        }

        if (specieVive == 0) {
            finishSimulation("Nessun batterio sopravvissuto");
        } else if (numeroSpecieIniziali > 1 && specieVive == 1) {
            finishSimulation("Vincitore: " + vincitore);
        }
    }

    private void finishSimulation(String result) {
        finished = true;
        pauseSimulation();
        status.setText(result);
    }

    private void inizializzaBatteri() throws IOException, URISyntaxException {
        List<Class<? extends Batterio>> tipiBatteri = recuperaTipiBatteri();
        for (Class<? extends Batterio> tipo : tipiBatteri) {
            List<Batterio> popolazioneIniziale = new ArrayList<>(INITIAL_BACTERIA_PER_TYPE);
            long tempoTotale = 0;
            long tempoMassimo = 0;
            try {
                Constructor<? extends Batterio> costruttore = tipo.getConstructor();
                for (int i = 0; i < INITIAL_BACTERIA_PER_TYPE; i++) {
                    Batterio prova = costruttore.newInstance();
                    long inizio = System.nanoTime();
                    prova.run();
                    long tempo = System.nanoTime() - inizio;
                    tempoTotale += tempo;
                    tempoMassimo = Math.max(tempoMassimo, tempo);
                }
                for (int i = 0; i < INITIAL_BACTERIA_PER_TYPE; i++) {
                    popolazioneIniziale.add(costruttore.newInstance());
                }
            } catch (ReflectiveOperationException e) {
                Throwable causa = e.getCause();
                System.err.println(tipo.getName() + " has been removed ("
                        + (causa == null ? e : causa) + ')');
                continue;
            }

            String nome = tipo.getSimpleName();
            if (numeroBatteri.containsKey(nome)) {
                throw new IOException("More than one bacteria class has the name " + nome);
            }
            batteri.addAll(popolazioneIniziale);
            numeroBatteri.put(nome, INITIAL_BACTERIA_PER_TYPE);
            coloreBatteri.put(nome, Terrain.colorForIndex(coloreBatteri.size()));

            long tempoMedio = tempoTotale / INITIAL_BACTERIA_PER_TYPE;
            String giudizio = tempoMedio < MAX_AVERAGE_RUN_TIME_NS ? "OK" : "KO";
            System.out.println(tempoMedio + " ns average, " + tempoMassimo
                    + " ns max (" + giudizio + ") - " + nome);
        }

        if (numeroBatteri.isEmpty()) {
            throw new IOException("No usable bacteria classes found in package children");
        }
        numeroSpecieIniziali = numeroBatteri.size();
    }

    private List<Class<? extends Batterio>> recuperaTipiBatteri() throws IOException, URISyntaxException {
        URL childrenResource = getClass().getClassLoader().getResource("children");
        if (childrenResource == null) {
            throw new IOException("Compiled package children was not found");
        }
        if (!"file".equals(childrenResource.getProtocol())) {
            throw new IOException("Bacteria classes must be available as compiled files");
        }

        Path childrenDirectory = Paths.get(childrenResource.toURI());
        List<Path> classFiles;
        try (Stream<Path> files = Files.list(childrenDirectory)) {
            classFiles = files
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".class"))
                    .filter(path -> !path.getFileName().toString().contains("$"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .collect(Collectors.toList());
        }

        List<Class<? extends Batterio>> tipiBatteri = new ArrayList<>();
        for (Path classFile : classFiles) {
            String nomeClasse = classFile.getFileName().toString();
            nomeClasse = nomeClasse.substring(0, nomeClasse.length() - ".class".length());
            Class<?> candidata;
            try {
                candidata = Class.forName("children." + nomeClasse);
            } catch (ClassNotFoundException e) {
                throw new IOException("Unable to load children." + nomeClasse, e);
            }
            if (!Batterio.class.isAssignableFrom(candidata) || Modifier.isAbstract(candidata.getModifiers())) {
                System.out.println("Ignoring " + candidata.getName() + ": it is not a concrete Batterio");
                continue;
            }

            Class<? extends Batterio> tipoBatterio = candidata.asSubclass(Batterio.class);
            try {
                tipoBatterio.getConstructor();
            } catch (NoSuchMethodException e) {
                System.out.println("Ignoring " + candidata.getName() + ": it has no public no-argument constructor");
                continue;
            }
            tipiBatteri.add(tipoBatterio);
        }
        return tipiBatteri;
    }

    @Override
    public void stop() {
        if (timerUpdateSimulation != null) {
            timerUpdateSimulation.stop();
            timerUpdateFood.stop();
            timerUpdateResult.stop();
        }
    }

    /**
     * Restituisce il numero iniziale di batteri per ogni tipo.
     */
    public static int getNumeroBatteriIniziali() {
        return INITIAL_BACTERIA_PER_TYPE;
    }

}
