package client.model;

import client.view.CardNode;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import java.util.Arrays;

public class DropArea extends Region {
    private final double minX, maxX, minY, maxY;
    private final int index;
    private final boolean[] place = new boolean[12];

    public DropArea(double minX, double minY, double maxX, double maxY, int index) {
        setLayoutX(minX);
        setLayoutY(minY);
        setPrefWidth(maxX - minX);
        setPrefHeight(maxY - minY);
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
        this.index = index;
        this.setBackground(new Background(new BackgroundFill(
                Color.DARKBLUE,
                CornerRadii.EMPTY,
                new javafx.geometry.Insets(10, 20, 10, 20) // JavaFX Insets class
        )));
    }

    public int getIndex() {
        return index;
    }

    public double getTargetX(double WIDTH) {
        for (int i = 0; i < place.length; i++) {
            if (!place[i]) {
                place[i] = true;
                return i * WIDTH + minX + 7.5;
            }
        }
        return (place.length - 1) * WIDTH + minX + 7.5;
    }

    public void deleteCard(CardNode card, double WIDTH) {
        place[(int) ((card.getLayoutX() - minX - 7.5) / WIDTH)] = false;
    }

    public boolean intersect(double x, double y) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY;
    }

    public double getTargetY(double height) {
        return (minY + maxY) / 2 - height / 2;
    }

    public int cardsNumber() {
        int number = 0;
        for (int i = 0; i < 12; i++)
            if (place[i])
                number++;
        return number;
    }

    public void reset() {
        Arrays.fill(place, false);
    }
}