package main;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;

/**
 * Rappresenta il terreno e separa l'avanzamento della simulazione dal disegno.
 */
public class Terrain extends Canvas {

    private static final Color[] COLORS = {
        Color.RED,
        Color.BLUE,
        Color.rgb(85, 104, 50),
        Color.BLACK,
        Color.MAGENTA,
        Color.rgb(255, 117, 20),
        Color.CYAN,
        Color.GREEN,
        Color.YELLOW,
        Color.DARKGRAY,
        Color.GRAY,
        Color.LIGHTGRAY
    };

    private final Color sfondo;
    private final LinkedList<Batterio> batteri;
    private final Map<String, Integer> numeroBatteri;
    private final Map<String, Color> coloreBatteri;

    public Terrain(
            LinkedList<Batterio> batteri,
            Color sfondo,
            Map<String, Integer> numeroBatteri,
            Map<String, Color> coloreBatteri
    ) {
        super(Food.getWidth(), Food.getHeight());
        this.batteri = batteri;
        this.sfondo = sfondo;
        this.numeroBatteri = numeroBatteri;
        this.coloreBatteri = coloreBatteri;
    }

    static Color colorForIndex(int index) {
        if (index < COLORS.length) {
            return COLORS[index];
        }
        return Color.hsb((index * 137.508) % 360, 0.85, 0.8);
    }

    public void advanceSimulation() {
        LinkedList<Batterio> babies = new LinkedList<>();
        for (Iterator<Batterio> i = batteri.iterator(); i.hasNext();) {
            Batterio batterio = i.next();
            batterio.run();
            String bacteriaType = batterio.getClass().getSimpleName();
            if (batterio.isDead()) {
                changePopulation(bacteriaType, -1);
                i.remove();
            } else if (batterio.isReadyForCloning()) {
                try {
                    Batterio clone = batterio.clone();
                    if (clone == null) {
                        throw new IllegalStateException(bacteriaType + " returned a null clone");
                    }
                    clone.x = batterio.x;
                    clone.y = batterio.y;
                    String cloneType = clone.getClass().getSimpleName();
                    ensureSpecies(cloneType);
                    babies.add(clone);
                    changePopulation(cloneType, 1);
                } catch (CloneNotSupportedException e) {
                    System.err.println(e + " (" + bacteriaType + " during cloning)");
                }
            }
        }
        batteri.addAll(babies);
    }

    private void ensureSpecies(String bacteriaType) {
        if (!numeroBatteri.containsKey(bacteriaType)) {
            numeroBatteri.put(bacteriaType, 0);
        }
        if (!coloreBatteri.containsKey(bacteriaType)) {
            coloreBatteri.put(bacteriaType, colorForIndex(coloreBatteri.size()));
        }
    }

    private void changePopulation(String bacteriaType, int change) {
        ensureSpecies(bacteriaType);
        int population = numeroBatteri.get(bacteriaType) + change;
        if (population < 0) {
            throw new IllegalStateException("Negative population for " + bacteriaType);
        }
        numeroBatteri.put(bacteriaType, population);
    }

    public void render() {
        GraphicsContext graphics = getGraphicsContext2D();
        graphics.setFill(sfondo);
        graphics.fillRect(0, 0, getWidth(), getHeight());

        for (Batterio batterio : batteri) {
            String bacteriaType = batterio.getClass().getSimpleName();
            Color color = coloreBatteri.get(bacteriaType);
            if (color == null) {
                throw new IllegalStateException("No color registered for " + bacteriaType);
            }
            graphics.setFill(color);
            graphics.fillRect(batterio.getX(), batterio.getY(), 3, 3);
        }

        graphics.setFill(Color.GREEN);
        for (int x = 0; x < Food.getWidth(); x++) {
            for (int y = 0; y < Food.getHeight(); y++) {
                if (Food.isFood(x, y)) {
                    graphics.fillRect(x, y, 2, 2);
                }
            }
        }
    }
}
