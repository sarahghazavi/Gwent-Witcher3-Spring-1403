package client.model;

import client.view.RegisterView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.ArrayList;
import java.util.Objects;

public class SimulatedCard {
    public static final int WIDTH = 22;
    public static final int HEIGHT = 35;
    private static final ArrayList<SimulatedCard> allCards = new ArrayList<>();
    private String name;
    private int id;
    private final ImageView card;
    private SimulatedDropArea dropArea;

    public SimulatedCard(String name, int id) {
        this.name = name;
        this.id = id;
        card = new ImageView(new Image(Objects.requireNonNull
                (RegisterView.class.getResource("/Cards/Game/" + name.toLowerCase().
                        replaceAll("[ :]", "") + ".jpg")).toExternalForm()));
        allCards.add(this);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ImageView getCard() {
        return card;
    }

    public SimulatedDropArea getDropArea() {
        return dropArea;
    }

    public void setDropArea(SimulatedDropArea dropArea) {
        this.dropArea = dropArea;
    }

    public static SimulatedCard getCardByID(int id) {
        for (SimulatedCard card : allCards)
            if (card.getId() == id)
                return card;
        return null;
    }

    public static void deleteCard(SimulatedCard card) {
        allCards.remove(card);
    }

    public static void reset() {
        allCards.clear();
    }
}