package client.model;

import java.util.Arrays;

public class SimulatedDropArea {
    public static final SimulatedDropArea rangedPlaceEnemy = new SimulatedDropArea(182, 42, 396, 155, 1);
    public static final SimulatedDropArea siegePlaceEnemy = new SimulatedDropArea(182, 1, 396, 74, 2);
    public static final SimulatedDropArea closeCombatPlaceEnemy = new SimulatedDropArea(182, 81, 396, 233, 0);
    public static final SimulatedDropArea closeCornerEnemy = new SimulatedDropArea(150, 81, 180, 116, 3);
    public static final SimulatedDropArea rangedCornerEnemy = new SimulatedDropArea(150, 42, 180, 77, 4);
    public static final SimulatedDropArea siegeCornerEnemy = new SimulatedDropArea(150, 2, 180, 37, 5);
    public static final SimulatedDropArea rangedPlacePlayer = new SimulatedDropArea(182, 165, 396, 200, 1);
    public static final SimulatedDropArea siegePlacePlayer = new SimulatedDropArea(182, 205, 396, 240, 2);
    public static final SimulatedDropArea closeCombatPlacePlayer = new SimulatedDropArea(182, 125, 396, 160, 0);
    public static final SimulatedDropArea closeCornerPlayer = new SimulatedDropArea(150, 125, 180, 160, 3);
    public static final SimulatedDropArea rangedCornerPlayer = new SimulatedDropArea(150, 165, 180, 200, 4);
    public static final SimulatedDropArea siegeCornerPlayer = new SimulatedDropArea(150, 205, 180, 240, 5);
    public static final SimulatedDropArea weatherPlace = new SimulatedDropArea(35, 130, 108, 170, 6);

    private double minX, maxX, minY, maxY;
    private final int index;
    private final Integer[] place = new Integer[12];

    public SimulatedDropArea(double minX, double minY, double maxX, double maxY, int index) {
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
        this.index = index;
        reset(this);
    }

    public double getTargetX(double WIDTH, int id) {
        for (int i = 0; i < place.length; i++) {
            if (place[i] == -1) {
                place[i] = id;
                return i * WIDTH + minX + 7.5;
            }
        }
        return (place.length - 1) * WIDTH + minX + 7.5;
    }

    public double getTargetY() {
        return minY;
    }

    public void deleteCard(int id) {
        for (int i = 0; i < 12; i++)
            if (place[i] == id)
                place[i] = -1;
    }

    public void resizeArea(double mode) {
        minX *= mode;
        maxX *= mode;
        minY *= mode;
        maxY *= mode;
    }

    public static void reset(SimulatedDropArea area) {
        Arrays.fill(area.place, -1);
    }
}
