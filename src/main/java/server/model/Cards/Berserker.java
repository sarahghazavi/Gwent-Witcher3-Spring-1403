package server.model.Cards;

import server.model.Player;

public class Berserker extends Card {
    private boolean isBear = false;

    public Berserker(String name, Player player) {
        super(name, player);
    }

    @Override
    public void executeAction() {
    }

    @Override
    public int getPower() {
        return isBear ? 8 : power;
    }

    public void transformToBear() {
        isBear = true;
    }
}